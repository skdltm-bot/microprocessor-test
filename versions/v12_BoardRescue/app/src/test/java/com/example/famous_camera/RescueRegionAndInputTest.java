package com.example.famous_camera;

import org.junit.Test;
import static org.junit.Assert.*;

public class RescueRegionAndInputTest {
    @Test public void mapLandmarksSelectCorrectRegions(){
        assertEquals("water",RescueRegionHitTest.region(.19f,.48f));
        assertEquals("fire",RescueRegionHitTest.region(.76f,.31f));
        assertEquals("forest",RescueRegionHitTest.region(.76f,.70f));
        assertNull(RescueRegionHitTest.region(.5f,.5f));
        assertNull(RescueRegionHitTest.region(-.1f,.5f));
    }
    @Test public void knobCalibrationClampsAndInterpolates(){
        assertEquals(0,RescueInputCalibration.percent(38,38,1956));
        assertEquals(100,RescueInputCalibration.percent(1956,38,1956));
        assertEquals(50,RescueInputCalibration.percent(997,38,1956));
        assertEquals(0,RescueInputCalibration.percent(0,38,1956));
        assertEquals(100,RescueInputCalibration.percent(4095,38,1956));
    }
}
