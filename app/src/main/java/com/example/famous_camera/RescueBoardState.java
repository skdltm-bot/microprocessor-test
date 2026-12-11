package com.example.famous_camera;
import java.util.Locale;
/** Hardware output snapshot; no Android dependency. */
public final class RescueBoardState {
    public final int seconds,motorStep,ledMask,event;
    public final String line1,line2,sound;
    public RescueBoardState(RescueEngine g){
        seconds=(int)Math.ceil(g.seconds);motorStep=Math.round(g.motorAngle()/7.5f);ledMask=g.ledMask();
        line1=String.format(Locale.US,"T%02d R%03d P%03d",seconds,(int)g.resource,g.power);
        line2=g.phase==RescueEngine.Phase.WON?"RESCUE SUCCESS":g.phase==RescueEngine.Phase.LOST?"RESCUE FAILED":g.phase==RescueEngine.Phase.PAUSED?"PAUSED":g.kind.name().length()>16?g.kind.name().substring(0,16):g.kind.name();
        sound=g.sound;event=g.event;
    }
}
