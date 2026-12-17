package com.example.famous_camera;

import android.content.Context;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** Plays the FPGA piezo cue, with the same three pulses available via Android media. */
final class CaptureMissSound implements AutoCloseable {
    private static final String TAG = "CaptureMissSound";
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

    // API 19 support. Called from the main thread.
    @SuppressWarnings("deprecation")
    CaptureMissSound(Context context) {
        this.context = context.getApplicationContext();
        pool = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);
        pool.setOnLoadCompleteListener(this::onLoaded);
        sampleId = pool.load(context, R.raw.capture_miss, 1);
        if (sampleId == 0) Log.w(TAG, "Could not load capture miss audio");
    }

    private void onLoaded(SoundPool source, int soundId, int status) {
        if (closed || soundId != sampleId) return;
        loaded = status == 0;
        if (!loaded) Log.w(TAG, "Could not load capture miss audio: " + status);
        if (pending && loaded) playMedia();
        pending = false;
    }

    void play() {
        if (BoardInputSettings.captureMissOnSpeaker(context)) playMedia();
        else playPiezo();
    }

    void playPiezo() {
        if (closed) return;
        PIEZO.execute(() -> {
            if (closed) return;
            if (BoardHardware.LOADED) {
                int result = BoardHardware.playCaptureMissPiezo();
                if (result == 0) return;
                Log.w(TAG, BoardHardware.result("FPGA piezo", result));
            }
            main.post(this::playMedia);
        });
    }

    void playMedia() {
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
