package com.example.famous_camera;
import org.junit.Test;
import static org.junit.Assert.*;
public class BoardRescueV12Test {
    private RescueEngine game(String id){RescueEngine g=new RescueEngine(MissionDefinition.fromId(id));g.start();return g;}
    @Test public void aimedFireMissionsUseSameDirectionAndMotor(){
        for(String id:new String[]{MissionDefinition.FIRE_WATER,MissionDefinition.FIRE_FOREST}){
            RescueEngine g=game(id);g.key("LT");assertEquals(-5,g.aim);assertEquals(-5,g.motorAngle());
            g.key("RT");assertEquals(0,g.aim);
        }
    }
    @Test public void bridgeNeedsDirectionAndLength(){
        RescueEngine g=game("fire_forest");g.setPower(35);g.key("CE");assertEquals(0,g.node);assertEquals(92,g.resource,.001);
        g.tick(.5);for(int i=0;i<8;i++)g.key("RT");g.key("CE");assertEquals(1,g.node);
    }
    @Test public void ceTogglesAndSelectingAnotherTargetStopsOutput(){
        RescueEngine g=game(MissionDefinition.FIRE_WATER);
        g.key("CE");assertTrue(g.firing);g.key("CE");assertFalse(g.firing);
        g.key("CE");g.key("DN");assertFalse(g.firing);assertEquals(1,g.target);
    }
    @Test public void motorAndLcdSnapshotsAreBounded(){
        for(String region:new String[]{"fire","water","forest"})for(String id:MissionDefinition.idsForRegion(region)){
            RescueEngine g=game(id);g.aim=60;RescueBoardState s=new RescueBoardState(g);assertTrue(Math.abs(s.motorStep)<=8);assertEquals(16,s.line1.length());assertEquals(16,s.line2.length());
            for(char c:s.line1.toCharArray())assertTrue(c>=32&&c<=126);
        }
        assertEquals("????????????????",RescueBoardState.lcd("가나다라마바사아자차카타파하가나"));
    }
    @Test public void piezoNotesNeverIndexOutsideInspectedTable(){
        for(String event:new String[]{"TARGET","WARN","SUCCESS","FAIL",BoardSoundPattern.CAPTURE_MISS}){int[] notes=BoardSoundPattern.notes(event);assertTrue(notes.length<=4);for(int note:notes)assertTrue(note>=0&&note<24);}
    }
    @Test public void captureSuccessAndMissHaveDistinctPiezoPatterns(){
        assertArrayEquals(new int[]{0,4,7,4},BoardSoundPattern.notes("SUCCESS"));
        assertArrayEquals(new int[]{4,4,4,4},BoardSoundPattern.notes(BoardSoundPattern.CAPTURE_MISS));
        assertArrayEquals(new int[]{4,4,4},BoardSoundPattern.notes("FAIL"));
        assertEquals(0, BoardSoundPattern.gapAfter("SUCCESS", 0));
        assertEquals(120, BoardSoundPattern.gapAfter("LEVEL_UP", 3));
    }
    @Test public void resourceWarningsBlinkAndOccurOnce(){
        RescueEngine g=game("fire_water");g.resource=19;g.tick(.05);int event=g.event;assertEquals("WARN",g.sound);int before=g.ledMask();g.tick(.25);assertNotEquals(before,g.ledMask());assertEquals(event,g.event);
    }
    @Test public void calibrationWorksInBothDirectionsAndClamps(){
        assertEquals(0,RescueInputCalibration.percent(300,300,3000));assertEquals(100,RescueInputCalibration.percent(3000,300,3000));
        assertEquals(0,RescueInputCalibration.percent(3000,3000,300));assertEquals(100,RescueInputCalibration.percent(300,3000,300));
        assertEquals(100,RescueInputCalibration.percent(4095,300,3000));assertEquals(0,RescueInputCalibration.percent(0,300,3000));
    }
}
