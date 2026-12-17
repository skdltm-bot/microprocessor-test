package com.example.famous_camera;
import java.util.Locale;
/** Immutable snapshot; LCD text is always exactly 16 ASCII characters. */
public final class RescueBoardState {
    public final int seconds,motorStep,ledMask,event;
    public final String line1,line2,sound;
    public RescueBoardState(RescueEngine g){
        seconds=(int)Math.ceil(g.seconds);motorStep=Math.round(g.motorAngle()/7.5f);ledMask=g.ledMask();
        int target=g.kind==MissionDefinition.Kind.BRIDGE?g.node+1:g.target+1;
        line1=lcd(g.kind==MissionDefinition.Kind.FLAME_SIGNALS
                ? "SIGNALS "+g.stage+"/"+RescueEngine.SIGNAL_COUNT
                : String.format(Locale.US,"T%d R%03d P%03d",target,(int)g.resource,g.power));
        String status;
        switch(g.phase){
            case WON:status="RESCUE SUCCESS";break;case LOST:status="RESCUE FAILED";break;
            case PAUSED:status="PAUSED";break;case READY:status="SELECT / READY";break;
            default:
                if(g.kind==MissionDefinition.Kind.FLAME_SIGNALS)status=new String[]{"PRESS LEFT","PRESS UP","PRESS RIGHT"}[g.signalLane()];
                else if(g.kind==MissionDefinition.Kind.FIRE_FIGHT)status="SPRAY "+(g.firing?"ON":"OFF")+" A"+g.aim;
                else if(g.kind==MissionDefinition.Kind.BRIDGE)status=String.format(Locale.US,"N%d A%+03d L%03d",g.node+1,g.aim,g.power);
                else status=g.kind.name();
        }
        line2=lcd(status);sound=g.sound;event=g.event;
    }
    public RescueBoardState(int seconds,int angle,int mask,String first,String second){
        this.seconds=seconds;motorStep=Math.round(Math.max(-60,Math.min(60,angle))/7.5f);ledMask=mask&255;line1=lcd(first);line2=lcd(second);sound="";event=0;
    }
    public static String lcd(String value){StringBuilder b=new StringBuilder();if(value!=null)for(int i=0;i<value.length()&&b.length()<16;i++){char c=value.charAt(i);b.append(c>=32&&c<=126?c:'?');}while(b.length()<16)b.append(' ');return b.toString();}
}
