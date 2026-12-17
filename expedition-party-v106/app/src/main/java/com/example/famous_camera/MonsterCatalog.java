package com.example.famous_camera;

/** Stable species IDs and their expedition attributes. */
public final class MonsterCatalog {
    public static final String WATER = "001";
    public static final String FIRE = "002";
    public static final String FOREST = "003";

    enum Species {
        OSHAWOTT(WATER, "수뎅이", "물", R.drawable.oshawott_v2,
                "물의 힘으로 수문을 조절하고 침수를 막아요."),
        CHARMANDER(FIRE, "파이리", "불", R.drawable.charmander_v2,
                "불의 힘으로 화력을 조절해 길을 막은 암석을 녹여요."),
        BULBASAUR(FOREST, "이상해씨", "풀", R.drawable.bulbasaur_v2,
                "풀의 힘으로 숲을 탐색하고 길 잃은 몬스터를 구조해요.");

        final String id, name, type, description;
        final int sprite;

        Species(String id, String name, String type, int sprite, String description) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.sprite = sprite;
            this.description = description;
        }
    }

    private MonsterCatalog() {}

    static Species species(String id) {
        for (Species species : Species.values()) if (species.id.equals(id)) return species;
        throw new IllegalArgumentException("Unknown species ID: " + id);
    }

    public static String name(String id) { return species(id).name; }
}
