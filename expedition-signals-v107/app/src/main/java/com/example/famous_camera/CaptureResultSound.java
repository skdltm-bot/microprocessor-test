package com.example.famous_camera;

import android.os.SystemClock;
import android.util.Log;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** Capture cues use the same physical SM9 piezo as the rescue missions. */
final class CaptureResultSound implements AutoCloseable {
    private static final String TAG = "CaptureResultSound";
    private static final Executor PIEZO = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "CapturePiezo");
        thread.setDaemon(true);
        return thread;
    });

    private volatile boolean closed;

    void play(boolean caught) {
        String cue = caught ? "SUCCESS" : BoardSoundPattern.CAPTURE_MISS;
        PIEZO.execute(() -> {
            synchronized (BoardHardware.PIEZO_LOCK) {
                if (!closed) writeNotes(cue);
            }
        });
    }

    private void writeNotes(String cue) {
        if (!BoardHardware.LOADED) {
            Log.w(TAG, "SM9 piezo JNI unavailable");
            return;
        }
        int fd = BoardHardware.openDevice(BoardHardware.PIEZO);
        if (fd < 0) {
            Log.w(TAG, BoardHardware.result("SM9 piezo open", fd));
            return;
        }
        try {
            int[] notes = BoardSoundPattern.notes(cue);
            for (int i = 0; i < notes.length; i++) {
                int result = BoardHardware.playNote(fd, notes[i]);
                if (result < 0) {
                    Log.w(TAG, BoardHardware.result("SM9 piezo " + cue + " write", result));
                    return;
                }
                if (i + 1 < notes.length) SystemClock.sleep(BoardSoundPattern.gapAfter(cue, i));
            }
            Log.d(TAG, "SM9 piezo completed " + cue);
        } finally {
            BoardHardware.closeDevice(fd, false);
        }
    }

    @Override public void close() { closed = true; }
}
