package com.example.famous_camera;

import android.content.Context;
import android.util.Log;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** Uses the same stock BSP and device locks as the rescue missions. */
final class CaptureBoardFeedback implements MonsterView.CaptureListener, AutoCloseable {
    private static final String TAG = "CaptureBoard";
    private static final int[] MISS_SHAKE = {2, -4, 4, -4, 2};
    private static final Executor MOTOR = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "CaptureMotor");
        thread.setDaemon(true);
        return thread;
    });

    private final Object displayUpdate = new Object();
    private volatile boolean closed;
    private final CaptureResultSound resultSound;
    private String line1 = "LOOK AROUND";
    private String line2 = "FIND A MONSTER";
    private boolean dirty = true;
    private final Thread lcdWorker = new Thread(this::writeDisplay, "CaptureLcd");

    CaptureBoardFeedback(Context context) {
        resultSound = new CaptureResultSound(context);
        lcdWorker.setDaemon(true);
        lcdWorker.start();
    }

    @Override public void onCapturePhase(MonsterView.CapturePhase phase, String speciesId) {
        String first;
        String second = lcdSpeciesName(speciesId);
        switch (phase) {
            case READY: first = "MONSTER FOUND"; break;
            case THROWING: first = "CAPSULE IN AIR"; break;
            case CAUGHT: first = "CAPTURE SUCCESS"; break;
            case MISSED:
                first = "CAPTURE MISSED";
                second = "THROW AGAIN";
                break;
            default:
                first = "LOOK AROUND";
                second = "FIND A MONSTER";
                break;
        }
        synchronized (displayUpdate) {
            if (first.equals(line1) && second.equals(line2)) return;
            line1 = first;
            line2 = second;
            dirty = true;
            displayUpdate.notifyAll();
        }
    }

    private static String lcdSpeciesName(String speciesId) {
        switch (speciesId) {
            case MonsterCatalog.WATER: return "SUDAENGI";
            case MonsterCatalog.FIRE: return "PAIRI";
            case MonsterCatalog.FOREST: return "ISANGHAESSI";
            default: return "";
        }
    }

    @Override public void onThrowResult(boolean caught) {
        if (closed) return;
        resultSound.play(caught);
        MOTOR.execute(() -> moveResultMotor(caught));
    }

    private void writeDisplay() {
        if (!BoardHardware.LOADED) return;
        synchronized (BoardHardware.LCD_LOCK) {
            if (closed) return;
            int fd = BoardHardware.openDevice(BoardHardware.LCD);
            if (fd < 0) {
                Log.d(TAG, BoardHardware.result("LCD open", fd));
                return;
            }
            boolean initialize = true;
            try {
                while (!closed) {
                    String first, second;
                    synchronized (displayUpdate) {
                        while (!closed && !dirty) displayUpdate.wait();
                        if (closed) break;
                        first = line1;
                        second = line2;
                        dirty = false;
                    }
                    int result = BoardHardware.writeLcd(fd, first, second, initialize);
                    if (result < 0) {
                        Log.w(TAG, BoardHardware.result("LCD write", result));
                        break;
                    }
                    initialize = false;
                }
            } catch (InterruptedException expected) {
                Thread.currentThread().interrupt();
            } finally {
                if (closed && !initialize) BoardHardware.writeLcd(fd, "", "", false);
                BoardHardware.closeDevice(fd, false);
            }
        }
    }

    private void moveResultMotor(boolean caught) {
        if (!BoardHardware.LOADED) return;
        synchronized (BoardHardware.MOTOR_LOCK) {
            if (closed) return;
            int fd = BoardHardware.openDevice(BoardHardware.MOTOR);
            if (fd < 0) {
                Log.d(TAG, BoardHardware.result("motor open", fd));
                return;
            }
            try {
                if (caught) {
                    int result = BoardHardware.turnMotor(fd, BoardHardware.STEPS_PER_TURN);
                    if (result < 0) Log.w(TAG, BoardHardware.result("capture motor turn", result));
                    return;
                }
                // Complete the zero-net-step pattern even if the capture screen closes.
                for (int steps : MISS_SHAKE) {
                    int result = BoardHardware.moveMotor(fd, steps);
                    if (result < 0) {
                        Log.w(TAG, BoardHardware.result("capture motor shake", result));
                        return;
                    }
                }
            } finally {
                BoardHardware.closeDevice(fd, true);
            }
        }
    }

    @Override public void close() {
        closed = true;
        resultSound.close();
        synchronized (displayUpdate) {
            displayUpdate.notifyAll();
        }
    }
}
