package com.example.famous_camera;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** Stock SM9 piezo for success and a short speaker cue for a miss. */
final class CaptureResultSound implements AutoCloseable {
    private static final String TAG = "CaptureResultSound";
    private static final Executor PIEZO = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "CapturePiezo");
        thread.setDaemon(true);
        return thread;
    });

    private final Handler main = new Handler(Looper.getMainLooper());
    private final GameCueAudio audio;
    private volatile boolean closed;

    CaptureResultSound(Context context) { audio = new GameCueAudio(context); }

    void play(boolean caught) {
        if (closed) return;
        if (caught) playOnBoard("SUCCESS", () -> audio.play(GameCueAudio.SUCCESS, () -> {}));
        else audio.play(GameCueAudio.MISS, () -> playOnBoard(BoardSoundPattern.CAPTURE_MISS, () -> {}));
    }

    private void playOnBoard(String cue, Runnable fallback) {
        PIEZO.execute(() -> {
            synchronized (BoardHardware.PIEZO_LOCK) {
                if (closed) return;
                if (writeNotes(cue)) return;
            }
            main.post(() -> { if (!closed) fallback.run(); });
        });
    }

    private boolean writeNotes(String cue) {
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

    @Override public void close() {
        closed = true;
        main.removeCallbacksAndMessages(null);
        audio.close();
    }
}
