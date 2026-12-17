package com.example.famous_camera;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Nine scenes in a fixed logical coordinate system.
 * Physical board controls execute skills; touch may select a fire-region target only. */
public final class RescueSceneView extends View {
    private final RescueEngine g;
    private Runnable selectionListener;
    public void setSelectionListener(Runnable listener){selectionListener=listener;}
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final RectF rect=new RectF();
    private final Path path=new Path();
    private final Typeface bold=Typeface.create("sans-serif-medium",Typeface.BOLD);
    private final Bitmap monster, terrain;
    private final RectF artwork = new RectF();
    private static final float W=480,H=400;
    private static final int INK=0xFF162633, WHITE=0xFFF5FFF9, GREEN=0xFF6BE0AC, GOLD=0xFFFFD18C, RED=0xFFFF725B, BLUE=0xFF60C6F0, DARK=0xE5152A42;
    public RescueSceneView(Context ctx,RescueEngine game,int res){super(ctx);g=game;
        monster=BitmapFactory.decodeResource(getResources(),res);
        terrain=BitmapFactory.decodeResource(getResources(),R.drawable.field_reserve);
        setContentDescription(g.definition().title+" 게임 화면. 보드 버튼으로 조작하세요.");}
    private void col(int c){p.setColor(c);p.setStyle(Paint.Style.FILL);p.setShader(null);}
    private void box(Canvas c,float x,float y,float w,float h,int color){col(color);c.drawRect(x,y,x+w,y+h,p);}
    private void round(Canvas c,float x,float y,float w,float h,float r,int color){col(color);rect.set(x,y,x+w,y+h);c.drawRoundRect(rect,r,r,p);}
    private void circ(Canvas c,float x,float y,float r,int color){col(color);c.drawCircle(x,y,r,p);}
    private void line(Canvas c,float x,float y,float xx,float yy,float width,int color){col(color);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y,xx,yy,p);p.setStrokeCap(Paint.Cap.BUTT);}
    private void text(Canvas c,String s,float x,float y,float size,int color){col(color);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(size);p.setTypeface(bold);c.drawText(s,x,y,p);}
    private void ring(Canvas c,float x,float y,float r,int color){col(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawCircle(x,y,r,p);p.setStyle(Paint.Style.FILL);}
    private void bar(Canvas c,float x,float y,float w,float h,double frac,int fill){round(c,x,y,w,h,5,0xFF273E46);float f=(float)RescueEngine.clamp(frac,0,1);if(f>0)round(c,x,y,w*f,h,5,fill);}
    private void sprite(Canvas c,float x,float y,float size){if(monster==null)return;col(WHITE);rect.set(x-size/2,y-size,x+size/2,y);c.drawBitmap(monster,null,rect,p);}
    private void triangle(Canvas c,float x,float y,float xx,float yy,float xxx,float yyy,int color){col(color);path.reset();path.moveTo(x,y);path.lineTo(xx,yy);path.lineTo(xxx,yyy);path.close();c.drawPath(path,p);}

    @Override public boolean onTouchEvent(android.view.MotionEvent event){
        boolean selectable=g.phase==RescueEngine.Phase.RUNNING&&(g.kind==MissionDefinition.Kind.FIRE_FIGHT||g.kind==MissionDefinition.Kind.BRIDGE);
        if(!selectable)return false;
        if(event.getAction()==android.view.MotionEvent.ACTION_DOWN)return true;
        if(event.getAction()!=android.view.MotionEvent.ACTION_UP)return true;
        float scale=Math.min(getWidth()/W,getHeight()/H);if(scale<=0)return false;
        float x=(event.getX()-(getWidth()-W*scale)/2)/scale,y=(event.getY()-(getHeight()-H*scale)/2)/scale;
        if(g.kind==MissionDefinition.Kind.BRIDGE){int candidate=0;for(int e=0;e<RescueEngine.EDGE_FROM.length;e++)if(RescueEngine.EDGE_FROM[e]==g.node){int to=RescueEngine.EDGE_TO[e];if(Math.hypot(x-NX[to],y-NY[to])<36){g.selectBridgeChoice(candidate);break;}candidate++;}}
        else if(y>=75&&y<=260){int target=Math.round((x-90)/150);if(target>=0&&target<3&&Math.abs(x-(90+150*target))<60)g.selectTarget(target);}
        performClick();if(selectionListener!=null)selectionListener.run();invalidate();return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w,h,oldW,oldH);
        if (terrain == null || w == 0 || h == 0) return;
        float scale = Math.max(w / (float) terrain.getWidth(), h / (float) terrain.getHeight());
        float width = terrain.getWidth() * scale, height = terrain.getHeight() * scale;
        artwork.set((w-width)/2,(h-height)/2,(w+width)/2,(h+height)/2);
    }

    @Override protected void onDraw(Canvas c){super.onDraw(c);
        c.drawColor(0xFF112238);
        if (terrain != null) {
            col(Color.WHITE);
            c.drawBitmap(terrain,null,artwork,p);
        }
        c.drawColor(0x45091221);
        float scale=Math.min(getWidth()/W,getHeight()/H);if(scale<=0)return;c.save();c.translate((getWidth()-W*scale)/2,(getHeight()-H*scale)/2);c.scale(scale,scale);c.clipRect(0,0,W,H);
        switch(g.kind){case FIRE_FIGHT:fire(c);break;case FLAME_SIGNALS:flameSignals(c);break;case BRIDGE:bridge(c);break;case WATER_LEVEL:water(c);break;case ICE_MAZE:grid(c,false);break;case RIVER_RESCUE:river(c);break;case WILDFIRE:grid(c,true);break;case HEAT_CONTROL:heat(c);break;case FOREST_SEARCH:grid(c,false);break;}
        if (g.phase == RescueEngine.Phase.WON || g.phase == RescueEngine.Phase.LOST) {
            boolean won = g.phase == RescueEngine.Phase.WON;
            int accent = won ? GREEN : RED;
            box(c,0,0,W,H,0x80101929);
            round(c,94,150,292,98,14,DARK);
            round(c,221,161,38,4,2,accent);
            text(c,won ? "구조 성공" : "미션 실패",240,201,24,accent);
            text(c,won ? "출동 몬스터가 경험치를 얻었어요" : "준비가 되면 다시 도전하세요",240,226,15,WHITE);
        }
        c.restore();
    }
    private void header(Canvas c,String title,String sub,int regionTint) {
        round(c,12,12,456,52,11,DARK);
        round(c,22,23,4,27,2,regionTint);
        if (g.phase == RescueEngine.Phase.READY) {
            text(c,sub,240,44,17,WHITE);
        } else {
            text(c,title,240,34,19,WHITE);
            text(c,sub,240,52,13,0xFFC6D9E6);
        }
    }
    private void flame(Canvas c,float x,float y,float r){
        circ(c,x,y+r*.20f,r*1.10f,0x2AFF8951);
        col(RED);
        path.reset();
        path.moveTo(x,y+r);
        path.cubicTo(x-r*1.15f,y+r,x-r*1.25f,y-r*.15f,x-r*.46f,y-r*.68f);
        path.cubicTo(x-r*.49f,y-r*.24f,x-r*.04f,y-r*.38f,x+r*.10f,y-r*1.35f);
        path.cubicTo(x+r*1.03f,y-r*.68f,x+r*1.25f,y+r*.31f,x+r*.54f,y+r*.81f);
        path.quadTo(x+r*.30f,y+r,x,y+r);
        path.close();
        c.drawPath(path,p);
        col(GOLD);
        path.reset();
        path.moveTo(x,y+r*.87f);
        path.cubicTo(x-r*.54f,y+r*.89f,x-r*.72f,y+r*.31f,x-r*.15f,y-r*.08f);
        path.quadTo(x-r*.04f,y+r*.30f,x+r*.30f,y-r*.32f);
        path.cubicTo(x+r*.80f,y+r*.33f,x+r*.57f,y+r*.81f,x,y+r*.87f);
        path.close();
        c.drawPath(path,p);
        circ(c,x+r*.67f,y-r*.88f,r*.08f,GOLD);
    }
    private void fire(Canvas c){header(c,"화재 진압","불 3곳 · 조준과 수압",GOLD);
        box(c,0,240,W,160,0x482A2129);
        for(int i=0;i<3;i++){float x=90+150*i,y=186;round(c,x-48,y-24,96,83,8,0xDB5F4C46);triangle(c,x-56,y-24,x,y-71,x+56,y-24,0xFFBE7F63);
            line(c,x-49,y-24,x+49,y-24,3,0xFFDDA489);
            round(c,x-31,y-7,15,15,2,0xFFA78171);
            round(c,x+16,y-7,15,15,2,0xFFA78171);
            round(c,x-10,y+17,20,43,3,0xFF342E39);
            circ(c,x+4,y+41,1.8f,GOLD);
            if(g.work[i]>0){float r=12+(float)g.work[i]*.23f;flame(c,x,y-20,r);}else text(c,"완료",x,y-12,17,GREEN);
            bar(c,x-43,y+65,86,8,g.work[i]/100,RED);text(c,(i+1)+" · "+g.strengths[i]+"%",x,y+90,13,WHITE);if(i==g.target)ring(c,x,y+6,57,GOLD);}
        float end=240+g.aim*3.75f;line(c,240,351,end,192,2,g.aimed()?0xFF8BFFC3:GOLD);if(g.firing){line(c,240,340,end,185,5+g.power*.12f,BLUE);line(c,240,340,end,185,2,0xFFD0F9FF);for(int k=0;k<5;k++){float f=(float)((g.elapsed*2+k*.2)%1);circ(c,240+(end-240)*f,340+(185-340)*f,4,0xFFCCF4FF);}}
        sprite(c,240,388,82);}

    private static final String[] SIGNAL_ARROWS = {"←", "↑", "→"};
    private static final String[] SIGNAL_LABELS = {"왼쪽", "가운데", "오른쪽"};

    private void flameSignals(Canvas c) {
        header(c, "불꽃 신호 맞추기", "불꽃이 켜진 방향 버튼을 눌러요", GOLD);
        for (int lane = 0; lane < SIGNAL_ARROWS.length; lane++) {
            float x = 88 + lane * 152;
            boolean active = g.signalLane() == lane;
            round(c, x - 61, 112, 122, 152, 13, active ? GOLD : DARK);
            round(c, x - 58, 115, 116, 146, 11, active ? 0xFF4C2830 : 0xFF162638);
            if (active) flame(c, x, 154, 22);
            text(c, SIGNAL_ARROWS[lane], x, 220, 38, active ? GOLD : 0xFF9EACB8);
            text(c, SIGNAL_LABELS[lane], x, 244, 15, WHITE);
        }
        for (int step = 0; step < RescueEngine.SIGNAL_COUNT; step++) {
            circ(c, 213 + step * 27, 290, 8, step < g.stage ? GREEN : 0xFF647485);
        }
        sprite(c, 240, 394, 91);
    }
    private static final float[] NX={65,180,180,310,310,420},NY={201,113,292,115,290,201};
    private void bridge(Canvas c){header(c,"대피로 연결","방향과 길이를 맞춰 대피소까지",GOLD);for(int i=0;i<5;i++)line(c,0,93+i*65,480,112+i*65,12,0x42694C40);
        for(int i=0;i<RescueEngine.EDGE_FROM.length;i++){int a=RescueEngine.EDGE_FROM[i],b=RescueEngine.EDGE_TO[i];int color=g.links[i]?0xFF5BC582:g.edge()==i?GOLD:0xFFB68E7E;line(c,NX[a],NY[a],NX[b],NY[b],g.links[i]?12:g.edge()==i?7:3,color);float mx=(NX[a]+NX[b])/2,my=(NY[a]+NY[b])/2;round(c,mx-15,my-12,30,22,4,DARK);text(c,""+RescueEngine.EDGE_LENGTH[i],mx,my+4,12,WHITE);}
        for(int i=0;i<NX.length;i++){circ(c,NX[i],NY[i],22,i==5?GREEN:0xFFEAC39B);text(c,i==5?"집":""+(i+1),NX[i],NY[i]+5,16,INK);if(i==g.node)ring(c,NX[i],NY[i],27,WHITE);}
        if(g.shotUntil>g.elapsed){float t=(float)RescueEngine.clamp(1-(g.shotUntil-g.elapsed)/.6,0,1);float px=NX[g.shotFrom]+(NX[g.shotTo]-NX[g.shotFrom])*t,py=NY[g.shotFrom]+(NY[g.shotTo]-NY[g.shotFrom])*t;circ(c,px,py-10,9,GOLD);line(c,NX[g.shotFrom],NY[g.shotFrom],px,py,6,GREEN);}
        float rayX=NX[g.node]+(float)Math.cos(Math.toRadians(g.aim))*60,rayY=NY[g.node]-(float)Math.sin(Math.toRadians(g.aim))*60;
        line(c,NX[g.node],NY[g.node],rayX,rayY,3,g.aimed()?GREEN:GOLD);
        sprite(c,NX[g.node],NY[g.node]-22,58);text(c,"출발",65,247,14,WHITE);text(c,"대피소",420,247,14,WHITE);bar(c,28,358,424,15,g.resource/100,GREEN);text(c,"남은 덩굴",240,389,13,WHITE);}
    private void water(Canvas c){header(c,"침수 수문 조절","수위 40~60% · 연속 12초",BLUE);round(c,30,93,245,232,12,DARK);box(c,48,111,209,196,0xFF8CA4AE);float by=307-196*(float)g.level/100;box(c,48,by,209,307-by,BLUE);box(c,48,189,209,39,0x3378F0A8);line(c,48,189,257,189,2,GREEN);line(c,48,228,257,228,2,GREEN);text(c,"60",66,183,12,WHITE);text(c,"40",66,244,12,WHITE);text(c,Math.round(g.level)+"%",153,276,29,WHITE);
        float gateHeight=g.gate?g.power*.9f:0;round(c,310,104,130,210,12,0xFF9BB2B2);box(c,333,136,84,130,DARK);box(c,333,136,84,130-gateHeight,0xFF637879);if(g.gate&&g.power>0)line(c,375,265,375,304,Math.max(2,g.power*.2f),BLUE);text(c,"GATE",375,125,14,INK);text(c,(g.gate?g.power:0)+"%",375,292,21,WHITE);bar(c,35,349,410,19,g.stable/12,GREEN);text(c,String.format(java.util.Locale.US,"안전 유지 %.1f / 12초",g.stable),240,389,16,WHITE);}
    private void river(Canvas c){header(c,"급류 구조","움직이는 대상 · 방향과 덩굴 길이",BLUE);box(c,0,80,W,254,0xA225668D);box(c,0,334,W,66,0xB5215349);
        for(int row=0;row<5;row++)for(int i=0;i<6;i++){float x=(float)((i*90+g.elapsed*34+row*35)%570)-45;line(c,x,99+row*51,x+35,99+row*51,3,0xFF8FCAD7);}
        for(int i=0;i<3;i++){float y=290-i*79,x=240+g.riverAngle(i)*3.9f;if(g.work[i]<=0){text(c,"구조 완료",57,y+5,13,WHITE);continue;}circ(c,x,y,23,WHITE);circ(c,x,y,17,0xFFF0BA6A);text(c,""+(i+1),x,y+6,18,INK);text(c,g.riverRange(i)+"%",x,y-32,13,WHITE);if(i==g.target)ring(c,x,y,31,GOLD);}
        float ey=290-g.target*79,ex=240+g.aim*3.9f;line(c,240,355,ex,ey,3,g.aimed()?0xFF83F6A2:GOLD);if(g.shotUntil>g.elapsed){float fraction=(float)RescueEngine.clamp((.6-(g.shotUntil-g.elapsed))/.18,0,1);float vx=240+g.shotAim*3.9f,vy=290-g.shotTarget*79;line(c,240,355,240+(vx-240)*fraction,355+(vy-355)*fraction,8,g.shotHit?GREEN:0xFFAD8655);circ(c,240+(vx-240)*fraction,355+(vy-355)*fraction,7,GOLD);}sprite(c,240,395,74);}
    private void grid(Canvas c,boolean wildfire){boolean search=g.kind==MissionDefinition.Kind.FOREST_SEARCH;
        header(c,wildfire?"산불 방화선":search?"안개 속 수색":"얼어붙은 수로",wildfire?"오른쪽 마을을 보호하세요":search?"LED 힌트 · 안개 속 3마리 구조":"방향 버튼 · CE로 앞 얼음 제거",wildfire?GOLD:search?GREEN:BLUE);
        float cell=48,x0=72,y0=78;
        for(int j=0;j<RescueEngine.HEIGHT;j++)for(int i=0;i<RescueEngine.WIDTH;i++){int n=j*RescueEngine.WIDTH+i;float x=x0+i*cell,y=y0+j*cell;char t=g.tiles[n];
            int color=t=='#'?search?0xFF244E42:0xFF557C8F:t=='I'?0xFF86D4F0:t=='F'?0xFFB64534:t=='W'?0xFF478DBB:t=='E'?GREEN:wildfire?0xFF75A764:search?0xFFA2BE83:0xFFF0FAFF;
            if(wildfire&&i==6&&t!='F')color=0xFFE9CE83;
            if(search&&!g.seen[n]){round(c,x+1,y+1,cell-2,cell-2,4,0xFF294B42);continue;}
            round(c,x+1,y+1,cell-2,cell-2,5,color);
            if(t=='F')flame(c,x+24,y+24,12);else if(t=='I'){line(c,x+9,y+10,x+37,y+36,2,WHITE);line(c,x+31,y+8,x+18,y+25,2,WHITE);}else if(t=='E')text(c,"EXIT",x+24,y+29,12,WHITE);else if(t=='W')text(c,"~",x+24,y+30,25,WHITE);else if(wildfire&&i==6){box(c,x+13,y+22,22,17,0xFFB57B57);triangle(c,x+8,y+23,x+24,y+9,x+40,y+23,0xFF996248);}else if(wildfire){circ(c,x+24,y+19,12,0xFF3E8050);box(c,x+21,y+26,6,11,0xFF866E42);}
            if(search)for(int k=0;k<3;k++)if(g.hidden[k]==n&&!g.rescued[k]){circ(c,x+24,y+24,12,GOLD);text(c,"!",x+24,y+29,16,INK);}
        }
        float cx=x0+g.x*cell+24,cy=y0+g.y*cell+24;ring(c,cx,cy,22,GOLD);sprite(c,cx,cy+19,39);if(!wildfire&&!search)line(c,cx,cy,cx+g.dx*26,cy+g.dy*26,3,RED);
        text(c,wildfire?"파랑 = 방화선   빨강 = 산불":search?"안개는 이동하면 걷힙니다":"하늘색 = 얼음   초록색 = 출구",240,387,14,WHITE);}
    private void heat(Canvas c){header(c,"쓰러진 나무 제거","온도 55~75 유지 · 과열 주의",GREEN);
        for(int i=0;i<3;i++){float x=85+i*155;round(c,x-51,88,102,97,9,0xCF474D44);if(g.work[i]>0){float w=(float)g.work[i]*.72f;round(c,x-w/2,117,w,32,12,0xFF946543);circ(c,x-w/2+6,133,13,0xFFD7AE75);}else text(c,"완료",x,139,17,GREEN);bar(c,x-38,163,76,7,1-g.work[i]/100,GREEN);if(g.target==i)ring(c,x,134,47,GOLD);}
        round(c,22,205,436,101,12,DARK);text(c,"작업 온도",122,229,13,WHITE);box(c,42,250,396,18,0xFF8AA6B4);box(c,42+396*.55f,250,396*.20f,18,GREEN);box(c,42+396*.8f,250,396*.2f,18,RED);float xx=42+396*(float)g.heat/100;triangle(c,xx-8,241,xx+8,241,xx,251,WHITE);line(c,xx,250,xx,272,3,WHITE);text(c,"온도 "+(int)g.heat+" / 55–75",240,290,15,WHITE);bar(c,22,330,436,15,g.risk/100,RED);text(c,"산불 위험 "+(int)g.risk+"%",240,365,16,WHITE);sprite(c,425,395,58);}
}
