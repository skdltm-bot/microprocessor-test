package com.example.famous_camera;

/** The SM9 BSP plays each note for roughly 500 ms. The app controls only the gap. */
public final class BoardSoundPattern {
    static final String CAPTURE_MISS = "CAPTURE_MISS";
    private BoardSoundPattern() {}

    public static int[] notes(String event) {
        switch (event) {
            case "SUCCESS": return new int[]{0, 4, 7, 4};
            case "LEVEL_UP": return new int[]{0, 4, 7, 4, 9, 12, 16, 19};
            case CAPTURE_MISS: return new int[]{4, 4, 4, 4};
            case "FAIL": return new int[]{4, 4, 4};
            case "TARGET": return new int[]{7};
            default: return new int[]{0, 0};
        }
    }

    static int gapAfter(String event, int noteIndex) {
        switch (event) {
            case "SUCCESS": return 0;
            case "LEVEL_UP": return noteIndex == 3 ? 120 : 0;
            case CAPTURE_MISS:
            case "FAIL": return 40;
            default: return 70;
        }
    }
}
