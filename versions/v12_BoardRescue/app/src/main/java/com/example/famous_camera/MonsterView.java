package com.example.famous_camera;
import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import android.os.SystemClock;
public class MonsterView extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Bitmap[] monsters=new Bitmap[3];
    private final RectF hit=new RectF();
    private boolean running, catching;
    private int bottomOverlayHeight;
    public void setBottomOverlayHeight(int height){bottomOverlayHeight=Math.max(0,height);invalidate();}
    private int pressedId=-1;
    private float downX,downY;
    private final RectF touchBounds=new RectF();
    private int caughtId=-1, captureId, captureSpecies;
    private long captureStart, successUntil;
    private float ballX,ballY,ballRadius;
    private final RectF captureRect=new RectF();
    private SceneTracker tracker;
    private String captureKey;
    private String ratiosText="";
    public void setTracker(SceneTracker value){tracker=value;caughtId=-1;}
    public void setRunning(boolean value){running=value;if(!value){catching=false;hit.setEmpty();}else{lastDraw=0;invalidate();}}
    private static final String[] NAMES={"Oshawott","Charmander","Bulbasaur"};
    private static final String[] KEYS={"oshawott","charmander","bulbasaur"};
    private int region=-1;
    private float blue,red,green;
    private final Bitmap map;
    private final RectF mapRect=new RectF(), roiRect=new RectF();
    private static final String[] REGIONS={"물 지역","불 지역","숲 지역"};
    private static final float[][] MAP_POINTS={{.19f,.48f},{.76f,.31f},{.76f,.70f}};
    public void setRegion(int value,float b,float r,float g){region=value;blue=b;red=r;green=g;ratiosText="Blue "+Math.round(b*100)+"% | Red "+Math.round(r*100)+"% | Green "+Math.round(g*100)+"%";invalidate();}
    private int species,id=-1; private boolean found,initialized;
    private float x,y,w,h,tx,ty,tw,th,opacity,turn;
    private long lastDraw,lastSeen;
    private final RectF rect=new RectF();
    private String debug="Waiting for camera frames";
    public void setIdentity(int nextId,int value){if(id!=nextId || species!=value){id=nextId;species=value;initialized=false;opacity=0;turn=0;} }
    public void setDebug(String value){debug=value;invalidate();}
    public MonsterView(Context context,AttributeSet attrs){super(context,attrs);
        BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=2;
        map=BitmapFactory.decodeResource(getResources(),R.drawable.world_map,opts);
        for(int i=0;i<3;i++){
            int res=new int[]{R.drawable.oshawott_v2,R.drawable.charmander_v2,R.drawable.bulbasaur_v2}[i];
            monsters[i]=BitmapFactory.decodeResource(getResources(),res);
        }
        setClickable(true);
    }
    public void updateMarker(boolean visible,float nx,float ny,float nw,float nh){
        if(visible && id!=caughtId){tx=nx;ty=ny;tw=nw;th=nh;
            if(!initialized || !found){x=tx;y=ty;w=tw;h=th;initialized=true;}
            lastSeen=SystemClock.uptimeMillis();found=true;
        }else {found=false;initialized=false;}
        invalidate();
    }
    @Override protected void onDraw(Canvas c){super.onDraw(c);
        long now=SystemClock.uptimeMillis();float dt=lastDraw==0?16:Math.min(50,now-lastDraw);lastDraw=now;
        float a=1f-(float)Math.exp(-dt/20f);
        x+=(tx-x)*a;y+=(ty-y)*a;
        float sizeA=1f-(float)Math.exp(-dt/12f);
        w+=(tw-w)*sizeA;h+=(th-h)*sizeA;
        boolean recent=initialized && found && now-lastSeen<500;
        opacity=recent?1:0;
        hit.setEmpty();
        if(initialized && opacity>.01f && !catching){
            float px=x*getWidth(),py=y*getHeight();float size=Math.min(Math.min(getWidth(),getHeight())*1.35f,(float)Math.sqrt(Math.max(0,w*getWidth()*h*getHeight()))*2.4f);
            float bob=(float)Math.sin(now%2300/2300.0*2*Math.PI)*size*.018f;
            paint.setColor(Color.BLACK);paint.setAlpha((int)(75*opacity));rect.set(px-size*.25f,py-size*.045f,px+size*.25f,py+size*.045f);c.drawOval(rect,paint);
            
            // Stable full-opacity front sprite; no overlapping silhouettes.
            // All views have identical projection bounds, keeping feet anchored.
            rect.set(px-size*.65f,py-size*1.15f+bob,px+size*.65f,py+size*.15f+bob);
            paint.setColor(Color.WHITE);paint.setAlpha(255);c.drawBitmap(monsters[species],null,rect,paint);hit.set(rect);
        }
        // Original map artwork; the location indicator is drawn separately.
        float mapW=Math.min(getWidth()*.78f,getHeight()*.24f*map.getWidth()/map.getHeight());
        float mapH=mapW*map.getHeight()/map.getWidth();
        float left=(getWidth()-mapW)/2f, top=12f;
        mapRect.set(left,top,left+mapW,top+mapH);
        paint.setColor(Color.WHITE);paint.setAlpha(255);c.drawBitmap(map,null,mapRect,paint);
        if(region>=0){float dx=left+mapW*MAP_POINTS[region][0],dy=top+mapH*MAP_POINTS[region][1];
            float radius=Math.max(7,mapW*.022f);
            paint.setColor(Color.BLACK);c.drawCircle(dx,dy,radius+3,paint);
            paint.setColor(Color.WHITE);c.drawCircle(dx,dy,radius+1,paint);
            paint.setColor(0xFFFF00D4);c.drawCircle(dx,dy,radius-1,paint);
        }
        paint.setTextAlign(Paint.Align.LEFT);
        float inset=(1f-RegionClassifier.ROI)/2f;
        roiRect.set(getWidth()*inset,getHeight()*inset,getWidth()*(1-inset),getHeight()*(1-inset));
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2);paint.setColor(region<0?0xAAFFFFFF:0xAA80FFBE);c.drawRect(roiRect,paint);paint.setStyle(Paint.Style.FILL);
        float hudBottom=getHeight()-bottomOverlayHeight;
        paint.setColor(0xCC000000);c.drawRect(8,hudBottom-100,getWidth()-8,hudBottom-8,paint);
        paint.setColor(Color.WHITE);paint.setTextSize(20);c.drawText(debug,16,hudBottom-70,paint);
        c.drawText(ratiosText,16,hudBottom-44,paint);
        c.drawText(now<successUntil?"Capture successful!":catching?"Capturing...":recent?NAMES[species]+" - Tap to capture":"Explore the surroundings",16,hudBottom-20,paint);
        if(catching) drawCapture(c,now);
        if(running && (recent || catching || now<successUntil)) postInvalidateOnAnimation();
    }
    @Override public boolean onTouchEvent(android.view.MotionEvent e){
        if(e.getAction()==android.view.MotionEvent.ACTION_DOWN){
            pressedId=-1;
            if(!running || catching || !found || hit.isEmpty() || mapRect.contains(e.getX(),e.getY()))return false;
            touchBounds.set(hit);float pad=12*getResources().getDisplayMetrics().density;touchBounds.inset(-pad,-pad);
            if(!touchBounds.contains(e.getX(),e.getY()))return false;
            pressedId=id;downX=e.getX();downY=e.getY();return true;
        }
        if(e.getAction()==android.view.MotionEvent.ACTION_UP){
            if(running && !catching && found && !hit.isEmpty() && pressedId==id && touchBounds.contains(e.getX(),e.getY()) && tracker!=null){
                performClick(); captureId=id; captureSpecies=species; captureKey=tracker.encounterKey(id);
                captureRect.set(hit); ballX=hit.centerX();ballY=hit.centerY();ballRadius=Math.max(12,Math.min(28,hit.width()*.16f));
                captureStart=SystemClock.uptimeMillis(); catching=true;invalidate();
            }
            pressedId=-1;return true;
        }
        if(e.getAction()==android.view.MotionEvent.ACTION_CANCEL)pressedId=-1;
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
    private void drawCapture(Canvas c,long now){
        long t=now-captureStart;
        float flight=Math.min(1,t/350f), shrink=Math.max(0,Math.min(1,(t-350)/260f));
        float px=getWidth()*.5f+(ballX-getWidth()*.5f)*flight;
        float launchY=Math.min(getHeight()*.88f,getHeight()-bottomOverlayHeight-ballRadius-8);
        float py=launchY+(ballY-launchY)*flight-(float)Math.sin(Math.PI*flight)*getHeight()*.12f;
        if(t<610){
            float k=1-shrink;
            rect.set(ballX-captureRect.width()*k/2,ballY-captureRect.height()*k/2,ballX+captureRect.width()*k/2,ballY+captureRect.height()*k/2);
            paint.setColor(Color.WHITE);paint.setAlpha(255);c.drawBitmap(monsters[captureSpecies],null,rect,paint);
        }
        if(t>=610)px+=(float)Math.sin((t-610)/55.0)*ballRadius*.13f;
        paint.setColor(Color.WHITE);c.drawCircle(px,py,ballRadius,paint);
        rect.set(px-ballRadius,py-ballRadius,px+ballRadius,py+ballRadius);
        paint.setColor(0xFFE94343);c.drawArc(rect,180,180,true,paint);
        paint.setColor(0xFF222222);paint.setStrokeWidth(3);c.drawLine(px-ballRadius,py,px+ballRadius,py,paint);c.drawCircle(px,py,ballRadius*.28f,paint);
        paint.setColor(Color.WHITE);c.drawCircle(px,py,ballRadius*.18f,paint);
        if(t>=1050){
            String[] ids={MonsterCatalog.WATER,MonsterCatalog.FIRE,MonsterCatalog.FOREST};
            MonsterRepository.recordCapture(getContext(),captureKey,ids[captureSpecies]);
            caughtId=captureId;if(tracker!=null)tracker.markCaptured(captureId);
            if(id==captureId){found=false;initialized=false;} catching=false; successUntil=now+1600;invalidate();
        }
    }
}
