package com.example.famous_camera;

/** Landmarks are normalized to the existing hand-drawn map artwork. */
public final class RescueRegionHitTest {
    private RescueRegionHitTest(){}
    public static String region(float x,float y){
        if(x<0 || x>1 || y<0 || y>1)return null;
        if(x<.41f || (y>.78f && x<.54f))return "water";
        if(x>.54f && y<.45f)return "fire";
        if(x>.56f && y>.46f)return "forest";
        return null; // Roads between regions do not launch a mission by accident.
    }
}
