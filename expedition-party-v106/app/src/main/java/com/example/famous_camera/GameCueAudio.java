package com.example.famous_camera;

import android.content.Context;
import android.media.AudioManager;
import android.media.SoundPool;
import android.util.SparseArray;
import android.util.SparseIntArray;

/** Short speaker cues, including timings the SM9 piezo driver cannot produce. Main thread only. */
final class GameCueAudio implements AutoCloseable {
    static final int MISS = R.raw.capture_miss;
    static final int SUCCESS = R.raw.capture_success;
    static final int LEVEL_UP = R.raw.mission_level_up;
    private final SoundPool pool;
    private final SparseIntArray sounds = new SparseIntArray();
    private final SparseIntArray states = new SparseIntArray();
    private final SparseArray<Runnable> pending = new SparseArray<>();

    @SuppressWarnings("deprecation")
    GameCueAudio(Context context) {
        pool = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);
        pool.setOnLoadCompleteListener((source, id, status) -> {
            states.put(id, status == 0 ? 1 : -1);
            Runnable callback = pending.get(id);
            if (callback != null) {
                pending.remove(id);
                start(id, callback);
            }
        });
        for (int cue : new int[]{MISS, SUCCESS, LEVEL_UP}) sounds.put(cue, pool.load(context, cue, 1));
    }

    void play(int cue, Runnable fallback) {
        int id = sounds.get(cue);
        if (id == 0) fallback.run();
        else if (states.get(id) == 0) pending.put(id, fallback);
        else start(id, fallback);
    }

    private void start(int id, Runnable fallback) {
        if (states.get(id) < 0 || pool.play(id, 1f, 1f, 1, 0, 1f) == 0) fallback.run();
    }

    @Override public void close() {
        pending.clear();
        pool.setOnLoadCompleteListener(null);
        pool.release();
    }
}
