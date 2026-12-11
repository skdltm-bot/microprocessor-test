package com.example.famous_camera;

/** Species IDs are stable and independent of camera colours and map regions. */
public final class MonsterCatalog {
    public static final String WATER = "001";
    public static final String FIRE = "002";
    public static final String FOREST = "003";
    private MonsterCatalog() {}

    public static String name(String speciesId) {
        if (WATER.equals(speciesId)) return "수뎅이";
        if (FIRE.equals(speciesId)) return "파이리";
        if (FOREST.equals(speciesId)) return "이상해씨";
        throw new IllegalArgumentException("Unknown species ID: " + speciesId);
    }
}

