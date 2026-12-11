package com.example.famous_camera;

import java.io.Serializable;
import java.util.Arrays;
import com.example.famous_camera.MissionDefinition.Kind;

/** Deterministic, Android-free mission state machine. All input and ticks are serialized on UI thread. */
public final class RescueEngine implements Serializable {
    private static final long serialVersionUID=3L;
    public enum Phase { READY,RUNNING,PAUSED,WON,LOST }
    public final String missionId;
    public final Kind kind;
    public Phase phase=Phase.READY;
    public double seconds,elapsed,resource=100,heat,stable,level=68,risk,spreadClock;
    public int power=50,target,aim,event,x,y,dx=1,dy=0,node,choice,stage;
    public double shotUntil; public int shotTarget,shotAim; public boolean shotHit;
    public boolean firing,gate=true,overheated;
    private boolean lowResourceWarned;
    public double warningUntil;
    public int shotFrom,shotTo;
    public String message="도감에서 출동 몬스터를 선택하세요.",sound="";
    public final double[] work={100,100,100};
    public final int[] angles={-40,0,40},strengths={40,60,80};
    public static final int[] EDGE_FROM={0,0,1,2,2,3,4},EDGE_TO={1,2,3,3,4,5,5},EDGE_LENGTH={35,60,45,35,70,90,45};
    public static final int[] EDGE_ANGLES={40,-40,0,55,0,-40,40};
    public final boolean[] links=new boolean[7];
    public static final int WIDTH=7,HEIGHT=6;
    public final char[] tiles=new char[WIDTH*HEIGHT];
    public final boolean[] seen=new boolean[WIDTH*HEIGHT];
    public final boolean[] rescued=new boolean[3];
    public final int[] hidden={1*WIDTH+5,3*WIDTH+1,4*WIDTH+5};
    private double cooldown;
    public RescueEngine(MissionDefinition m){
        missionId=m.id;kind=m.kind;seconds=m.seconds;
        Arrays.fill(tiles,'.');
        if(kind==Kind.FIRE_FIGHT){work[0]=65;work[1]=78;work[2]=92;}
        if(kind==Kind.ICE_MAZE) load(new String[]{"#######","#S.I..#","#.#.#I#","#I..#.#","#.##.E#","#######"});
        if(kind==Kind.FOREST_SEARCH){load(new String[]{"#######","#S....#","#.#.#.#","#...#.#","#.#...#","#######"});reveal();}
        if(kind==Kind.WILDFIRE){x=3;y=2;for(int row=1;row<=3;row++)tiles[row*WIDTH]='F';}
    }
    private void load(String[] rows){for(int j=0;j<HEIGHT;j++)for(int i=0;i<WIDTH;i++){char c=rows[j].charAt(i);tiles[j*WIDTH+i]=c;if(c=='S'){x=i;y=j;}}}
    public MissionDefinition definition(){return MissionDefinition.fromId(missionId);}
    public void start(){if(phase!=Phase.READY)return;phase=Phase.RUNNING;message=definition().description;}
    public void pause(){firing=false;shotUntil=0;if(phase==Phase.RUNNING)phase=Phase.PAUSED;}
    public void resume(){if(phase==Phase.PAUSED)phase=Phase.RUNNING;}
    public void setPower(int p){power=Math.max(0,Math.min(100,p));}
    public static double clamp(double v,double a,double b){return Math.max(a,Math.min(b,v));}
    private void emit(String s){sound=s;event++;}
    private void win(String s){phase=Phase.WON;firing=false;message=s;emit("SUCCESS");}
    private void lose(String s){phase=Phase.LOST;firing=false;message=s;emit("FAIL");}
    private void warn(String s){message=s;warningUntil=elapsed+1.2;emit("WARN");}
    private void spend(double cost){resource=Math.max(0,resource-cost);}
    private void checkResource(){if(phase==Phase.RUNNING&&resource<=0)lose("자원이 부족해 구조에 실패했어요.");}
    public int completed(){int n=0;for(double d:work)if(d<=0)n++;return n;}
    public int edge(){int n=0;for(int i=0;i<EDGE_FROM.length;i++)if(EDGE_FROM[i]==node){if(n++==choice)return i;}return -1;}
    public int choices(){int n=0;for(int from:EDGE_FROM)if(from==node)n++;return n;}
    public int riverAngle(int i){return (int)Math.round(43*Math.sin(elapsed*(.72+i*.11)+i*2.1));}
    public int riverRange(int i){return 35+i*23;}
    public double incoming(){return 8.5+3*Math.sin(elapsed*.38);}
    public boolean safeLevel(){return level>=40&&level<=60;}
    public int searchDistance(){int best=99;for(int i=0;i<3;i++)if(!rescued[i])best=Math.min(best,Math.abs(x-hidden[i]%WIDTH)+Math.abs(y-hidden[i]/WIDTH));return best;}
    public int rescuedCount(){int n=0;for(boolean b:rescued)if(b)n++;return n;}
    public int wetCount(){int n=0;for(char c:tiles)if(c=='W')n++;return n;}
    public int burningCount(){int n=0;for(char c:tiles)if(c=='F')n++;return n;}
    public int bridgeAngle(){int e=edge();return e<0?0:EDGE_ANGLES[e];}
    public boolean aimed(){return Math.abs(aim-(kind==Kind.BRIDGE?bridgeAngle():kind==Kind.RIVER_RESCUE?riverAngle(target):angles[target]))<= (kind==Kind.RIVER_RESCUE?12:7);}
    public void selectTarget(int index){if(phase!=Phase.RUNNING||index<0||index>2||work[index]<=0)return;target=index;firing=false;}
    public void selectBridgeChoice(int index){if(phase==Phase.RUNNING&&index>=0&&index<choices())choice=index;}
    public void key(String key){
        if(phase!=Phase.RUNNING)return;
        if("CE".equals(key)){action();return;}
        int h="LT".equals(key)?-1:"RT".equals(key)?1:0;
        int v="UP".equals(key)?-1:"DN".equals(key)?1:0;
        if(h==0&&v==0)return;
        switch(kind){
            case FIRE_FIGHT:case ROCK_HEAT:case RIVER_RESCUE:
                if(v!=0){for(int i=0;i<3;i++){target=(target+v+3)%3;if(work[target]>0)break;}firing=false;}
                else aim=(int)clamp(aim+h*5,-60,60);break;
            case BRIDGE:if(v!=0){int n=choices();if(n>0)choice=(choice+v+n)%n;}else aim=(int)clamp(aim+h*5,-60,60);break;
            case ICE_MAZE:case FOREST_SEARCH:case WILDFIRE:move(h,v);break;
            default:break;
        }
    }
    private void move(int h,int v){dx=h;dy=v;int nx=x+h,ny=y+v;if(nx<0||nx>=WIDTH||ny<0||ny>=HEIGHT)return;
        char t=tiles[ny*WIDTH+nx];
        if(t=='#'||t=='I'){message=t=='I'?"앞이 얼음으로 막혔어요. CE로 녹이세요.":"벽으로 막혀 있어요.";return;}
        x=nx;y=ny;if(kind==Kind.FOREST_SEARCH)reveal();
        if(kind==Kind.ICE_MAZE&&t=='E')win("수로가 출구까지 연결됐어요!");
    }
    private void reveal(){for(int j=Math.max(0,y-1);j<=Math.min(HEIGHT-1,y+1);j++)for(int i=Math.max(0,x-1);i<=Math.min(WIDTH-1,x+1);i++)seen[j*WIDTH+i]=true;}
    private void action(){
        switch(kind){
            case FIRE_FIGHT: if(work[target]>0)firing=!firing;break;
            case ROCK_HEAT:if(overheated){warn("과열 냉각 중! 온도 40 이하에서 다시 실행하세요.");}else if(work[target]>0)firing=!firing;break;
            case BRIDGE: bridgeShot();break;
            case WATER_LEVEL:gate=!gate;message=gate?"수문 열림":"수문 닫힘";break;
            case ICE_MAZE:melt();break;
            case RIVER_RESCUE:riverShot();break;
            case WILDFIRE:wet();break;
            case HEAT_CONTROL:firing=!firing;break;
            case FOREST_SEARCH:search();break;
        }
        checkResource();
    }
    private void bridgeShot(){if(cooldown>0)return;cooldown=.35;int e=edge();if(e<0)return;
        if(!aimed()){spend(8);warn("덩굴 방향이 맞지 않아요. LT/RT로 조준하세요.");return;}
        if(Math.abs(power-EDGE_LENGTH[e])>10){spend(8);warn("덩굴 길이가 맞지 않아요.");return;}
        shotFrom=node;shotTo=EDGE_TO[e];shotUntil=elapsed+.6;
        spend(EDGE_LENGTH[e]*.38);links[e]=true;node=EDGE_TO[e];choice=0;emit("TARGET");message="다리 연결 완료! 다음 지점을 선택하세요.";if(node==5)win("주민들이 대피소에 도착했어요!");
    }
    private void melt(){if(cooldown>0)return;int nx=x+dx,ny=y+dy;if(nx<0||nx>=WIDTH||ny<0||ny>=HEIGHT||tiles[ny*WIDTH+nx]!='I'){message="바라보는 방향에 얼음이 없어요.";return;}
        cooldown=.35;if(power<30||power>85){spend(4);warn("화력 30~85%에서 얼음을 녹일 수 있어요.");return;}
        spend(10);tiles[ny*WIDTH+nx]='.';stage++;message="얼음 제거! 열린 길로 이동하세요.";emit("TARGET");
    }
    private void riverShot(){if(cooldown>0||work[target]<=0)return;cooldown=.6;boolean good=aimed()&&Math.abs(power-riverRange(target))<=12;shotTarget=target;shotAim=aim;shotHit=good;shotUntil=elapsed+.6;spend(good?18:10);
        if(good){work[target]=0;message="구조 성공!";emit("TARGET");if(completed()==3)win("급류 속 몬스터 3마리 구조 완료!");else for(int i=0;i<3;i++)if(work[i]>0){target=i;break;}}
        else warn("방향과 사거리를 맞춰 다시 발사하세요.");
    }
    private void wet(){if(cooldown>0)return;int i=y*WIDTH+x;if(x==WIDTH-1||tiles[i]=='W'){message="마을 또는 이미 적신 칸입니다.";return;}
        cooldown=.25;if(power<30||power>90){spend(4);warn("수압 30~90%로 맞춰주세요.");return;}
        spend(tiles[i]=='F'?22:14);tiles[i]='W';message="방화선 설치!";emit("TARGET");
    }
    private void search(){for(int i=0;i<3;i++)if(!rescued[i]&&hidden[i]==y*WIDTH+x){rescued[i]=true;message="몬스터 발견!";emit("TARGET");if(rescuedCount()==3)win("길 잃은 몬스터 3마리 구조 완료!");return;}message="이 칸에는 구조 대상이 없어요.";}
    public void tick(double dt){if(phase!=Phase.RUNNING||dt<=0||Double.isNaN(dt)||Double.isInfinite(dt))return;
        // Small substeps keep simulation stable even when the board briefly stalls.
        double remaining=Math.min(dt,2);while(remaining>1e-7&&phase==Phase.RUNNING){double d=Math.min(.05,remaining);remaining-=d;step(d);}
        // A very long stall still consumes the real countdown, without huge physics catch-up.
        if(phase==Phase.RUNNING&&dt>2){seconds=Math.max(0,seconds-(dt-2));if(seconds<=0)lose("제한 시간이 끝났어요.");}
    }
    private void step(double dt){elapsed+=dt;seconds=Math.max(0,seconds-dt);cooldown=Math.max(0,cooldown-dt);
        switch(kind){
            case FIRE_FIGHT:fireTick(dt);break;
            case ROCK_HEAT:rockTick(dt);break;
            case WATER_LEVEL:waterTick(dt);break;
            case WILDFIRE:wildfireTick(dt);break;
            case HEAT_CONTROL:heatTick(dt);break;
            default:break;
        }
        if(phase==Phase.RUNNING&&resource<=20&&!lowResourceWarned){lowResourceWarned=true;warn("남은 자원이 20% 이하입니다!");}
        if(phase==Phase.RUNNING&&seconds<=1e-6)lose("제한 시간이 끝났어요.");checkResource();
    }
    private void rockTick(double dt){
        if(!firing){heat=Math.max(0,heat-24*dt);if(overheated&&heat<=40){overheated=false;message="냉각 완료. CE로 다시 방사하세요.";}return;}
        spend((1.2+power*.045)*dt);heat=Math.min(100,heat+(8+power*.16)*dt);
        if(heat>=85){overheated=true;firing=false;warn("과열! 방사 중지. 온도 40 이하까지 냉각하세요.");return;}
        if(aimed())work[target]=Math.max(0,work[target]-(Math.abs(power-strengths[target])<=14?26:6)*dt);
        message=!aimed()?"조준이 빗나갔어요. 에너지를 낭비하고 있어요.":"암석 가열 중 · 화력과 온도를 확인하세요.";
        if(work[target]<=0){firing=false;emit("TARGET");message="암석 제거 완료! 다음 대상을 선택하세요.";if(completed()==3)win("암석 3개 제거 완료!");}
    }
    private void fireTick(double dt){
        for(int i=0;i<3;i++)if(work[i]>0&&!(firing&&target==i))work[i]=Math.min(100,work[i]+1.8*dt);
        if(!firing||work[target]<=0)return;spend((1.2+power*.045)*dt);
        double rate=aimed()?(Math.abs(power-strengths[target])<=14?26:Math.max(1,6+power*.06)):0;
        work[target]=Math.max(0,work[target]-rate*dt);
        if(work[target]<=0){firing=false;emit("TARGET");message="진압 완료! 다음 화재를 선택하세요.";if(completed()==3)win("화재 3곳 진압 완료!");}
        else message=!aimed()?"조준을 맞추세요.":"분사 중 · 적정 수압을 유지하세요.";
    }
    private void waterTick(double dt){level=clamp(level+(incoming()-(gate?power*.17:0))*dt,0,100);
        stable=safeLevel()?stable+dt:0;message=safeLevel()?"안전 수위 유지 중":"수위를 40~60%로 맞추세요.";
        if(stable>=12)win("안전 수위를 12초 연속 유지했어요!");else if(level>=99||level<=1)lose("수위가 위험 한계를 넘었어요.");
    }
    private void wildfireTick(double dt){spreadClock+=dt;if(spreadClock>=2.6){spreadClock-=2.6;char[] old=tiles.clone();for(int j=0;j<HEIGHT;j++)for(int i=0;i<WIDTH;i++)if(old[j*WIDTH+i]=='F'){
        if(i>0)ignite(old,i-1,j);if(i+1<WIDTH)ignite(old,i+1,j);if(j>0)ignite(old,i,j-1);if(j+1<HEIGHT)ignite(old,i,j+1);}
        for(int j=0;j<HEIGHT;j++)if(tiles[j*WIDTH+WIDTH-1]=='F'){lose("산불이 마을까지 번졌어요.");return;}}
        if(elapsed>=18)win("18초 동안 마을을 안전하게 지켰어요!");
    }
    private void ignite(char[] old,int x,int y){int i=y*WIDTH+x;if(old[i]=='.')tiles[i]='F';}
    private void heatTick(double dt){
        double targetHeat=firing?power:0;heat+=(targetHeat-heat)*Math.min(1,dt*.9);
        if(firing)spend((.7+power*.022)*dt);
        if(heat>80)risk=Math.min(100,risk+(heat-80)*.9*dt);else risk=Math.max(0,risk-5*dt);
        if(risk>=100){lose("주변 숲에 불이 번졌어요!");return;}
        if(heat>=55&&heat<=75&&firing){work[target]=Math.max(0,work[target]-23*dt);if(work[target]<=0){emit("TARGET");if(completed()==3){win("나무 3개 제거, 통로 확보!");return;}target++;}}
        message=heat>80?"위험! 화력을 낮추세요.":heat>=55&&heat<=75?"적정 온도 · 나무 제거 중":"온도 55~75를 유지하세요.";
    }
    public int motorAngle(){if(phase!=Phase.RUNNING)return 0;if(kind==Kind.FIRE_FIGHT||kind==Kind.ROCK_HEAT||kind==Kind.RIVER_RESCUE||kind==Kind.BRIDGE)return aim;return 0;}
    public int ledMask(){if(phase==Phase.WON)return 255;if(phase==Phase.LOST)return 0;if(phase!=Phase.RUNNING)return 0;
        if("fire".equals(definition().region)){
            if(resource<=20||overheated||warningUntil>elapsed)return ((int)(elapsed*5)%2==0)?255:0;
            boolean ready=aimed()&&(kind!=Kind.BRIDGE||edge()>=0&&Math.abs(power-EDGE_LENGTH[edge()])<=10);
            return (ready?128:0)|(firing?64:0)|((1<<Math.min(6,(int)Math.ceil(resource*6/100)))-1);
        }
        switch(kind){case FOREST_SEARCH:return (1<<Math.max(1,8-Math.min(7,searchDistance())))-1;
            case WATER_LEVEL:return safeLevel()?255:(level>60?0xF0:0x0F);
            case BRIDGE:return edge()>=0&&Math.abs(power-EDGE_LENGTH[edge()])<=10?255:0;
            case HEAT_CONTROL:return heat>80?(((int)(elapsed*5)%2==0)?255:0):heat>=55&&heat<=75?255:0;
            case WILDFIRE:return (1<<Math.min(8,wetCount()))-1;
            case FIRE_FIGHT:case RIVER_RESCUE:return (aimed()?1:0)|(((1<<completed())-1)<<1);
            default:return (1<<Math.min(8,stage))-1;}
    }
    public String objective(){switch(kind){
        case FIRE_FIGHT:return "진압 "+completed()+"/3 · 불 "+(target+1)+" · 조준 "+aim+"° / "+angles[target]+"°";
        case ROCK_HEAT:return "제거 "+completed()+"/3 · 암석 "+(target+1)+" · 조준 "+aim+"° / "+angles[target]+"°";
        case BRIDGE:return "현재 지점 "+(node+1)+"/6 · "+(edge()<0?"대피소 도착":"다음 지점 "+(EDGE_TO[edge()]+1))+" · 조준 "+aim+"° / "+bridgeAngle()+"°";
        case WATER_LEVEL:return String.format(java.util.Locale.US,"수위 %.0f%% · 안전 %.1f/12초",level,stable);
        case ICE_MAZE:return "얼음 제거 "+stage+"개 · 출구까지 이동";
        case RIVER_RESCUE:return "구조 "+completed()+"/3 · 대상 "+(target+1)+" · 조준 "+aim+"° / "+riverAngle(target)+"°";
        case WILDFIRE:return String.format(java.util.Locale.US,"방화선 %d칸 · 마을 방어 %.1f/18초",wetCount(),Math.min(18,elapsed));
        case HEAT_CONTROL:return "제거 "+completed()+"/3 · 온도 "+(int)heat+" / 55~75 · 위험 "+(int)risk+"%";
        default:return "구조 "+rescuedCount()+"/3 · LED로 가까운 대상 찾기";}}
    public String instrument(){switch(kind){case FIRE_FIGHT:return "수압 "+power+"% / 권장 "+strengths[target]+"% · "+(firing?"분사 중":"대기");case ROCK_HEAT:return "화력 "+power+"% / 권장 "+strengths[target]+"% · 온도 "+(int)heat+"/85 · "+(overheated?"냉각 중":firing?"방사 중":"대기");case BRIDGE:return "덩굴 "+power+"% / 필요 "+(edge()<0?0:EDGE_LENGTH[edge()])+"% (±10)";case WATER_LEVEL:return "유입 "+String.format(java.util.Locale.US,"%.1f",incoming())+" · 수문 "+(gate?power:0)+"%";case ICE_MAZE:return "화력 "+power+"% · CE로 앞 얼음 제거";case RIVER_RESCUE:return "사거리 "+power+"% / 목표 "+riverRange(target)+"%";case WILDFIRE:return "수압 "+power+"% · CE로 선택 칸 적시기";case HEAT_CONTROL:return "화력 "+power+"% · "+(firing?"가열 중":"냉각 중");default:return "방향 버튼으로 이동 · CE로 현재 칸 구조";}}
}
