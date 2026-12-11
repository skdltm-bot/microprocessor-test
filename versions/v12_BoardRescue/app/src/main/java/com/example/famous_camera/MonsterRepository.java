package com.example.famous_camera;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

/** Shared persistent inventory for capture, collection and rescue screens. */
public final class MonsterRepository {
    private static final String STORE = "monster_inventory_v1";
    private MonsterRepository() {}
    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }

    public static synchronized int count(Context context, String speciesId) {
        MonsterCatalog.name(speciesId);
        return prefs(context).getInt("count_" + speciesId, 0);
    }

    /**
     * Call once when capture SUCCESS is final.
     * Keep the same encounterId throughout one encounter; do not use a frame ID.
     * Returns false if the encounter has already been recorded.
     */
    public static synchronized boolean recordCapture(Context context, String encounterId,
                                                     String speciesId) {
        MonsterCatalog.name(speciesId);
        if (encounterId == null || encounterId.trim().isEmpty())
            throw new IllegalArgumentException("A stable encounter ID is required");
        SharedPreferences store = prefs(context);
        Set<String> handled = new HashSet<>(store.getStringSet("captured_encounters",
                new HashSet<String>()));
        if (!handled.add(encounterId)) return false;
        store.edit().putInt("count_" + speciesId, count(context, speciesId) + 1)
                .putStringSet("captured_encounters", handled).apply();
        return true;
    }

    public static synchronized int totalCount(Context context) {
        return count(context, MonsterCatalog.WATER) + count(context, MonsterCatalog.FIRE)
                + count(context, MonsterCatalog.FOREST);
    }

    public static synchronized int discoveredCount(Context context) {
        return (count(context, MonsterCatalog.WATER) > 0 ? 1 : 0)
                + (count(context, MonsterCatalog.FIRE) > 0 ? 1 : 0)
                + (count(context, MonsterCatalog.FOREST) > 0 ? 1 : 0);
    }
}

