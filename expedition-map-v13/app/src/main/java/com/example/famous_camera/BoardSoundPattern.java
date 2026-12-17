package com.example.famous_camera;
/** Inspected BSP: 24 period-table entries (0..23), fixed ~500ms per note. */
public final class BoardSoundPattern {
    static final String CAPTURE_MISS = "CAPTURE_MISS";
    private BoardSoundPattern(){}
    public static int[] notes(String event){
        if("SUCCESS".equals(event))return new int[]{0,4,7};
        if(CAPTURE_MISS.equals(event))return new int[]{4,4,4};
        if("FAIL".equals(event))return new int[]{7,0};
        if("TARGET".equals(event))return new int[]{7};
        return new int[]{0,0};
    }
}
