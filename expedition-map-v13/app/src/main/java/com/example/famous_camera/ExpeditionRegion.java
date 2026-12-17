package com.example.famous_camera;

import java.util.Set;

/** The same normalized outlines drive the visible regions and their touch areas. */
enum ExpeditionRegion {
    WATER("water_water", MonsterCatalog.WATER, 0.18f, 0.46f, 0xFF369DF2, new float[] {
            0.05f, 0.02f, 0.21f, 0.026f, 0.235f, 0.14f, 0.29f, 0.20f,
            0.35f, 0.215f, 0.39f, 0.27f, 0.38f, 0.36f, 0.31f, 0.43f,
            0.235f, 0.475f, 0.25f, 0.52f, 0.33f, 0.565f, 0.35f, 0.64f,
            0.295f, 0.70f, 0.305f, 0.735f, 0.45f, 0.77f, 0.49f, 0.735f,
            0.42f, 0.67f, 0.428f, 0.62f, 0.515f, 0.56f, 0.53f, 0.51f,
            0.58f, 0.475f, 0.635f, 0.455f, 0.636f, 0.48f, 0.57f, 0.518f,
            0.555f, 0.59f, 0.51f, 0.645f, 0.539f, 0.734f, 0.55f, 0.805f,
            0.51f, 0.884f, 0.404f, 0.943f, 0.32f, 0.996f, 0.09f, 0.981f,
            0.015f, 0.91f, 0.01f, 0.11f
    }),
    FIRE("fire_fire", MonsterCatalog.FIRE, 0.76f, 0.31f, 0xFFF46B4C, new float[] {
            0.418f, 0.23f, 0.51f, 0.122f, 0.585f, 0.037f, 0.661f, 0.057f,
            0.688f, 0.104f, 0.738f, 0.018f, 0.952f, 0.01f, 0.996f, 0.166f,
            0.991f, 0.35f, 0.965f, 0.433f, 0.891f, 0.437f, 0.84f, 0.421f,
            0.798f, 0.412f, 0.737f, 0.445f, 0.677f, 0.449f, 0.621f, 0.453f,
            0.566f, 0.472f, 0.529f, 0.446f, 0.496f, 0.416f, 0.475f, 0.363f,
            0.425f, 0.324f
    }),
    FOREST("forest_forest", MonsterCatalog.FOREST, 0.76f, 0.70f, 0xFF86C451, new float[] {
            0.545f, 0.617f, 0.584f, 0.531f, 0.647f, 0.5f, 0.681f, 0.455f,
            0.738f, 0.466f, 0.796f, 0.426f, 0.842f, 0.429f, 0.9f, 0.448f,
            0.982f, 0.443f, 0.999f, 0.601f, 0.976f, 0.87f, 0.953f, 0.953f,
            0.826f, 0.942f, 0.75f, 0.984f, 0.598f, 0.983f, 0.459f, 0.942f,
            0.517f, 0.9f, 0.566f, 0.792f, 0.554f, 0.721f, 0.522f, 0.67f
    });

    final String missionId;
    final String speciesId;
    final float pinX;
    final float pinY;
    final int accent;
    final float[] outline;

    ExpeditionRegion(String missionId, String speciesId, float pinX, float pinY,
                     int accent, float[] outline) {
        this.missionId = missionId;
        this.speciesId = speciesId;
        this.pinX = pinX;
        this.pinY = pinY;
        this.accent = accent;
        this.outline = outline;
    }

    static ExpeditionRegion unlockedAt(float x, float y, Set<ExpeditionRegion> unlocked) {
        for (ExpeditionRegion region : unlocked) {
            if (region.contains(x, y)) return region;
        }
        return null;
    }

    private boolean contains(float x, float y) {
        boolean inside = false;
        for (int i = 0, previous = outline.length - 2; i < outline.length; previous = i, i += 2) {
            float currentY = outline[i + 1];
            float previousY = outline[previous + 1];
            if ((currentY > y) != (previousY > y)) {
                float crossingX = outline[i] + (outline[previous] - outline[i])
                        * (y - currentY) / (previousY - currentY);
                if (x < crossingX) inside = !inside;
            }
        }
        return inside;
    }
}
