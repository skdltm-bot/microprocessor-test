package com.example.famous_camera;

import java.io.*;
import java.util.*;

/** Runs with plain javac/java (no Android dependencies), or through JUnit. */
public final class RescueMissionVerification {
    private static void check(boolean c,String m){if(!c)throw new AssertionError(m);}
    private static RescueEngine game(String id){RescueEngine g=new RescueEngine(MissionDefinition.fromId(id));g.start();return g;}
    private static void waitFor(RescueEngine g,double sec){int n=(int)Math.ceil(sec/.05);for(int i=0;i<n;i++)g.tick(.05);}
    private static void press(RescueEngine g,String k){g.key(k);waitFor(g,.2);}
    private static void aim(RescueEngine g,int angle){for(int i=0;i<30 && Math.abs(g.aim-angle)>2;i++)press(g,g.aim<angle?"RT":"LT");}
    private static void solve(RescueEngine g){switch(g.kind){
        case FIRE_FIGHT:for(int i=0;i<3;i++){aim(g,g.angles[g.target]);g.setPower(g.strengths[g.target]);press(g,"CE");waitFor(g,4.2);if(i<2)press(g,"DN");}break;
        case ROCK_HEAT:for(int i=0;i<3;i++){while(g.heat>0)g.tick(.05);aim(g,g.angles[g.target]);g.setPower(g.strengths[g.target]);press(g,"CE");waitFor(g,4.2);if(i<2)press(g,"DN");}break;
        case BRIDGE:press(g,"DN");aim(g,g.bridgeAngle());g.setPower(60);press(g,"CE");waitFor(g,.2);press(g,"DN");aim(g,g.bridgeAngle());g.setPower(70);press(g,"CE");waitFor(g,.2);aim(g,g.bridgeAngle());g.setPower(45);press(g,"CE");break;
        case WATER_LEVEL:for(int i=0;i<1100&&g.phase==RescueEngine.Phase.RUNNING;i++){if(i%4==0)g.setPower((int)RescueEngine.clamp((g.incoming()+(g.level-50)*.65)/.17,0,100));g.tick(.05);}break;
        case ICE_MAZE:g.setPower(55);press(g,"RT");press(g,"RT");press(g,"CE");press(g,"RT");press(g,"RT");press(g,"RT");press(g,"DN");press(g,"CE");press(g,"DN");press(g,"DN");press(g,"DN");break;
        case RIVER_RESCUE:for(int i=0;i<3;i++){g.setPower(g.riverRange(g.target));int guard=0;while(!g.aimed()&&guard++<350)g.tick(.05);press(g,"CE");waitFor(g,.5);}break;
        case WILDFIRE:g.setPower(60);press(g,"UP");press(g,"UP");for(int i=0;i<6;i++){press(g,"CE");waitFor(g,.1);if(i<5)press(g,"DN");}waitFor(g,19);break;
        case HEAT_CONTROL:g.setPower(65);press(g,"CE");waitFor(g,20);break;
        case FOREST_SEARCH:for(int i=0;i<4;i++)press(g,"RT");press(g,"CE");for(int i=0;i<3;i++)press(g,"DN");press(g,"CE");press(g,"LT");press(g,"LT");press(g,"UP");press(g,"LT");press(g,"LT");press(g,"CE");break;
    }}
    public static void allWinsAndFailures(){Set<MissionDefinition.Kind> kinds=new HashSet<>();
        for(String region:new String[]{"fire","water","forest"})for(String id:MissionDefinition.idsForRegion(region)){
            RescueEngine g=game(id);check(kinds.add(g.kind),"Duplicate rule type "+id);solve(g);
            check(g.phase==RescueEngine.Phase.WON,id+" cannot win: "+g.phase+" "+g.message+" / "+g.objective()+" res="+g.resource);
            check(g.resource>0,id+" spent all resources");check(g.ledMask()==255,id+" victory LED");check(!g.firing,id+" victory firing");
            double remaining=g.seconds;g.key("CE");g.tick(1);check(g.seconds==remaining,id+" terminal mutates");
            RescueEngine fail=game(id);if(fail.kind==MissionDefinition.Kind.WATER_LEVEL)fail.key("CE");waitFor(fail,fail.seconds+1);check(fail.phase==RescueEngine.Phase.LOST,id+" idle never loses");
            System.out.printf(Locale.US,"PASS %-15s win %.2fs, remaining resource %.1f, idle failure %.2fs%n",id,g.elapsed,g.resource,fail.elapsed);
        }check(kinds.size()==9,"Expected 9 distinct rule sets");}
    public static void edgeCases() throws Exception {
        RescueEngine f=game("fire_water");double old=f.work[0];for(int i=0;i<100;i++){f.key("CE");f.key("CE");}check(f.work[0]==old,"CE spam progresses fire");f.key("CE");waitFor(f,1);check(f.work[0]==old&&f.resource<100,"missed aim must consume water without progress");
        RescueEngine r=game("fire_fire");r.setPower(100);r.key("CE");waitFor(r,5);check(r.work[0]==100&&r.overheated&&!r.firing,"missed aim must consume energy and overheat");r.key("CE");check(!r.firing,"overheat must lock CE");waitFor(r,2.1);check(!r.overheated,"must cool down");
        RescueEngine b=game("fire_forest");b.setPower(0);b.key("CE");check(b.node==0&&b.resource==92,"wrong bridge length should not connect");waitFor(b,.5);b.setPower(35);aim(b,b.bridgeAngle());b.key("CE");check(b.node==1&&b.links[0],"bridge edge");
        RescueEngine w=game("water_water");w.setPower(0);waitFor(w,8);check(w.phase==RescueEngine.Phase.LOST,"flood limit");
        RescueEngine ice=game("water_fire");press(ice,"UP");check(ice.y==1,"walked through wall");press(ice,"RT");press(ice,"RT");ice.setPower(100);press(ice,"CE");check(ice.tiles[10]=='I',"overpowered melt");
        RescueEngine river=game("water_forest");river.setPower(100);river.key("CE");check(river.completed()==0&&river.resource<100,"wrong river length");
        RescueEngine wild=game("forest_water");wild.setPower(50);press(wild,"CE");double before=wild.resource;waitFor(wild,.4);press(wild,"CE");check(wild.resource==before,"duplicate wet cell charge");
        RescueEngine hot=game("forest_fire");hot.setPower(100);hot.key("CE");waitFor(hot,12);check(hot.phase==RescueEngine.Phase.LOST&&hot.risk>=100,"heat hazard failure");
        RescueEngine forest=game("forest_forest");int led=forest.ledMask();forest.key("CE");check(forest.rescuedCount()==0,"false rescue");press(forest,"DN");check(forest.ledMask()>led,"LED proximity must increase");
        for(String region:new String[]{"fire","water","forest"})for(String id:MissionDefinition.idsForRegion(region)){
            RescueEngine g=game(id);g.key("CE");waitFor(g,1);g.pause();double seconds=g.seconds;g.key("CE");g.tick(7);check(seconds==g.seconds&&!g.firing,"pause time/firing "+id);
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();new ObjectOutputStream(bytes).writeObject(g);RescueEngine restored=(RescueEngine)new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray())).readObject();
            check(restored.kind==g.kind&&restored.phase==g.phase&&Arrays.equals(restored.tiles,g.tiles)&&Arrays.equals(restored.work,g.work),"serialization "+id);restored.resume();restored.tick(.2);check(restored.seconds<seconds,"resume "+id);
            RescueEngine stall=game(id);stall.tick(1000);check(stall.phase==RescueEngine.Phase.LOST,"long stall countdown "+id);
        }
        System.out.println("PASS 9 rule-specific edge cases, pause/resume, serialization, long stalls");
    }
    public static void randomInputs(){Random rng=new Random(20261211);String[] keys={"UP","DN","LT","RT","CE"};int cases=0;
        for(String region:new String[]{"fire","water","forest"})for(String id:MissionDefinition.idsForRegion(region))for(int trial=0;trial<40;trial++){
            RescueEngine g=game(id);for(int i=0;i<450&&g.phase==RescueEngine.Phase.RUNNING;i++){
                g.setPower(rng.nextInt(161)-30);g.key(keys[rng.nextInt(5)]);g.tick(.01+rng.nextDouble()*.45);
                RescueBoardState s=new RescueBoardState(g);check(s.seconds>=0&&s.seconds<=65&&s.ledMask>=0&&s.ledMask<=255&&Math.abs(s.motorStep)<=8,"output bounds "+id);
                check(g.power>=0&&g.power<=100&&g.resource>=0&&g.resource<=100&&g.x>=0&&g.x<7&&g.y>=0&&g.y<6,"state bounds "+id);
                check(s.line1.length()<=16&&s.line2.length()<=16,"LCD text bounds "+id);g.objective();g.instrument();
            }cases++;
        }System.out.println("PASS "+cases+" randomized physical-button/ADC sequences and output bounds");
    }
    public static void main(String[] args)throws Exception{allWinsAndFailures();edgeCases();randomInputs();}
}
