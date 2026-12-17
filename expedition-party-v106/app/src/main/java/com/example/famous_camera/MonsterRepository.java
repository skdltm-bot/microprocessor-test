package com.example.famous_camera;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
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
        int total = 0;
        for (MonsterCatalog.Species species : MonsterCatalog.Species.values()) total += count(context, species.id);
        return total;
    }

    public static synchronized int discoveredCount(Context context) {
        int total = 0;
        for (MonsterCatalog.Species species : MonsterCatalog.Species.values()) {
            if (count(context, species.id) > 0) total++;
        }
        return total;
    }

    /** Ordinals keep old count-only inventories usable and do not change when more are caught. */
    static final class Member {
        final MonsterCatalog.Species species;
        final int number, xp;

        Member(MonsterCatalog.Species species, int number, int xp) {
            this.species = species;
            this.number = number;
            this.xp = xp;
        }

        String name() { return species.name + " #" + number; }
        String progress() { return "Lv. " + MonsterProgress.level(xp) + " · 경험치 "
                + MonsterProgress.xpInLevel(xp) + " / " + MonsterProgress.LEVEL_XP; }
    }

    private static String xpKey(String species, int number) { return "xp_" + species + "_" + number; }

    static synchronized Member member(Context context, String species, int number) {
        if (number < 1 || number > count(context, species)) return null;
        return new Member(MonsterCatalog.species(species), number, prefs(context).getInt(xpKey(species, number), 0));
    }

    static synchronized MonsterCatalog.Species representative(Context context, String type) {
        for (MonsterCatalog.Species species : MonsterCatalog.Species.values()) {
            if (species.type.equals(type) && count(context, species.id) > 0) return species;
        }
        return null;
    }

    static synchronized List<Member> party(Context context, String type) {
        List<Member> members = new ArrayList<>();
        for (MonsterCatalog.Species species : MonsterCatalog.Species.values()) {
            if (!species.type.equals(type)) continue;
            int count = count(context, species.id);
            for (int number = 1; number <= count; number++) members.add(member(context, species.id, number));
        }
        return Collections.unmodifiableList(members);
    }

    /** Persist progress and the run receipt in the same preference transaction. */
    static synchronized MonsterProgress.Reward awardMission(Context context, Member selected, String runId) {
        SharedPreferences store = prefs(context);
        String xp = xpKey(selected.species.id, selected.number);
        String receipt = "credited_" + runId;
        if (store.contains(receipt)) return new MonsterProgress.Reward(store.getInt(receipt, 0), false);
        int before = store.getInt(xp, 0);
        store.edit().putInt(xp, MonsterProgress.afterWin(before)).putInt(receipt, before).apply();
        return new MonsterProgress.Reward(before, true);
    }
}
