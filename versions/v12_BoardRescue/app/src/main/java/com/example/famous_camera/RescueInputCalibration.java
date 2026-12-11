package com.example.famous_camera;

public final class RescueInputCalibration {
    private RescueInputCalibration(){}
    public static int percent(int raw,int left,int right){
        if(right==left)throw new IllegalArgumentException("Calibration endpoints must differ");
        return Math.max(0,Math.min(100,Math.round((raw-left)*100f/(right-left))));
    }
}
