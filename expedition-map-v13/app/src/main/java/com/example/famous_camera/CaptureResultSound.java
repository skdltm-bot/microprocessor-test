package com.example.famous_camera;

import android.content.Context;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** Plays capture results on the stock SM9 piezo, with an optional speaker cue for misses. */
final class CaptureResultSound implements AutoCloseable {
    private static final String TAG = "CaptureResultSound";
    private static final Executor PIEZO = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "CapturePiezo");
        thread.setDaemon(true);
        return thread;
    });

    private final Context context;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final SoundPool pool;
    private final int sampleId;
    private boolean pending;
    private boolean loaded;
    private volatile boolean closed;

    // The board uses Android API 19. Construct and close on the main thread.
    @SuppressWarnings("deprecation")
    CaptureResultSound(Context context) {
        this.context = context.getApplicationContext();
        pool = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);
        pool.setOnLoadCompleteListener(this::onLoaded);
        sampleId = pool.load(context, R.raw.capture_miss, 1);
        if (sampleId == 0) Log.w(TAG, "Could not load capture miss audio");
    }

    void play(boolean caught) {
        if (closed) return;
        boolean speakerEnabled = !caught && BoardInputSettings.captureMissOnSpeaker(context);
        if (speakerEnabled) playMissOnSpeaker();
        PIEZO.execute(() -> {
            String cue = caught ? "SUCCESS" : BoardSoundPattern.CAPTURE_MISS;
            boolean played;
            synchronized (BoardHardware.PIEZO_LOCK) {
                if (closed) return;
                played = playOnBoard(cue);
            }
            if (!played && !caught && !speakerEnabled) main.post(this::playMissOnSpeaker);
        });
    }

    private boolean playOnBoard(String cue) {
        if (!BoardHardware.LOADED) {
            Log.w(TAG, "SM9 piezo JNI unavailable");
            return false;
        }

        int fd = BoardHardware.openDevice(BoardHardware.PIEZO);
        if (fd < 0) {
            Log.w(TAG, BoardHardware.result("SM9 piezo open", fd));
            return false;
        }
        try {
            for (int note : BoardSoundPattern.notes(cue)) {
                int result = BoardHardware.playNote(fd, note);
                if (result < 0) {
                    Log.w(TAG, BoardHardware.result("SM9 piezo " + cue + " write", result));
                    return false;
                }
                SystemClock.sleep(70);
            }
            Log.d(TAG, "SM9 piezo completed " + cue);
            return true;
        } finally {
            BoardHardware.closeDevice(fd, false);
        }
    }

    private void onLoaded(SoundPool source, int soundId, int status) {
        if (closed || soundId != sampleId) return;
        loaded = status == 0;
        if (!loaded) Log.w(TAG, "Could not load capture miss audio: " + status);
        if (pending && loaded) playMissOnSpeaker();
        pending = false;
    }

    void playMissOnSpeaker() {
        if (closed) return;
        if (loaded) {
            if (pool.play(sampleId, 1f, 1f, 1, 0, 1f) == 0) {
                Log.w(TAG, "Could not play capture miss audio");
            }
        } else if (sampleId != 0) {
            pending = true;
        }
    }

    @Override public void close() {
        closed = true;
        main.removeCallbacksAndMessages(null);
        pool.setOnLoadCompleteListener(null);
        pool.release();
    }
}
