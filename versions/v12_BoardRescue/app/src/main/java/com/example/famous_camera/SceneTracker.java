package com.example.famous_camera;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import java.util.Random;
import java.util.ArrayList;

/** Lightweight markerless 2D reference-patch tracker, using the NV21 luminance plane. */
public final class SceneTracker {
    private final HandlerThread thread = new HandlerThread("SceneTracker");
    private final Handler worker;
    private final HandlerThread regionThread = new HandlerThread("RegionClassifier");
    private final Handler regionWorker;
    private volatile boolean regionBusy;
    private long lastRegionOffer;
    private byte[] regionFrame;
    private static final class RegionResult {
        final int detected; final float water,fire,forest; final long at,ms;
        RegionResult(int d,float w,float f,float g,long at,long ms){detected=d;water=w;fire=f;forest=g;this.at=at;this.ms=ms;}
        float ratio(int i){return i==0?water:i==1?fire:forest;}
    }
    private volatile RegionResult latestRegion=new RegionResult(-1,0,0,0,0,0);
    private RegionResult regionSnapshot=latestRegion;
    private final java.util.concurrent.atomic.AtomicReference<Runnable> latestUi=new java.util.concurrent.atomic.AtomicReference<Runnable>();
    private final java.util.concurrent.atomic.AtomicBoolean uiQueued=new java.util.concurrent.atomic.AtomicBoolean();
    private final Runnable uiDrain=new Runnable(){public void run(){
        uiQueued.set(false);
        Runnable r=latestUi.getAndSet(null);
        if(!closed && r!=null)r.run();
    }};
    private final MonsterView view;
    private final Random random = new Random();
    private final RegionClassifier regions=new RegionClassifier();
    private int region=-1;
    // Captured anchors remain in the location database but are never rendered.
    private final java.util.Set<Integer> captured = java.util.Collections.newSetFromMap(
            new java.util.concurrent.ConcurrentHashMap<Integer, Boolean>());
    private final String session=java.util.UUID.randomUUID().toString();
    public void markCaptured(int id){captured.add(id);}
    public String encounterKey(int id){return session+":"+id;}
    private volatile boolean busy, closed;
    private long last, started = SystemClock.uptimeMillis();
    private final long delay = 2500 + random.nextInt(2500);
    private static final int N=12, COUNT=N*N;
    private float[] ref=new float[COUNT];
    private final float[] scratch=new float[COUNT];
    private final ArrayList<Anchor> anchors=new ArrayList<Anchor>();
    private static final class Anchor {
        final float[] patch, context, inner; final int id,species,base,innerBase;
        Anchor(float[] p,float[] c,float[] in,int ib,int i,int s,int b){patch=p;context=c;inner=in;innerBase=ib;id=i;species=s;base=b;}
    }
    private Anchor active;
    private int searchIndex, searched, pendingCount, pendingId=-1;
    private long lostAt, lastSpawn, firstMiss;
    private static final long LOSS_GRACE_MS=350;
    private long regionUncertainAt;
    private int nextId=1;
    private final float[] contextScratch=new float[COUNT];
    private boolean anchored, visible;
    private int gw,gh,base;
    private float cx,cy,scale=1,displayScale=1;
    private int scaleDirection, scaleVotes;
    private int misses;
    private byte[] gray, frameCopy;
    private long lastPublish, processingStart;
    private final int[][] offsets=new int[256][];
    private int offsetWidth;
    public SceneTracker(MonsterView view) {
        this.view=view; thread.start(); worker=new Handler(thread.getLooper());
        regionThread.start(); regionWorker=new Handler(regionThread.getLooper());
    }
    public void offer(byte[] data, final int w, final int h) {
        long now=SystemClock.uptimeMillis();
        if(closed||data==null||data.length<w*h*3/2)return;
        offerRegion(data,w,h,now);
        if(busy||now-last<33)return;
        busy=true;last=now;
        if(frameCopy==null || frameCopy.length!=w*h) frameCopy=new byte[w*h];
        final byte[] copy=frameCopy; System.arraycopy(data,0,copy,0,copy.length);
        if(!worker.post(new Runnable(){public void run(){
            try {process(copy,w,h);} catch(RuntimeException e){android.util.Log.e("MonsterAR","Scene tracking",e);publish(false,0,"Tracking error: "+e.getClass().getSimpleName());} finally {busy=false;}
        }}))busy=false;
    }
    // Independent worker; never queue old camera frames. Each worker owns its buffer.
    private void offerRegion(byte[] data,final int w,final int h,final long timestamp){
        if(regionBusy||timestamp-lastRegionOffer<90)return;
        regionBusy=true;lastRegionOffer=timestamp;
        int length=w*h*3/2;
        if(regionFrame==null||regionFrame.length!=length)regionFrame=new byte[length];
        final byte[] copy=regionFrame;
        System.arraycopy(data,0,copy,0,length);
        if(!regionWorker.post(new Runnable(){public void run(){
            long begin=SystemClock.uptimeMillis();
            try{
                if(closed)return;
                int result=regions.update(copy,w,h);
                latestRegion=new RegionResult(result,regions.ratios[0],regions.ratios[1],regions.ratios[2],timestamp,SystemClock.uptimeMillis()-begin);
            }catch(RuntimeException e){android.util.Log.e("MonsterAR","Region analysis",e);}
            finally{regionBusy=false;}
        }}))regionBusy=false;
    }
    private void process(byte[] data,int w,int h){
        processingStart=SystemClock.uptimeMillis();
        int step=Math.max(1,(w+159)/160), nw=w/step,nh=h/step;
        if(nw!=gw||nh!=gh){gw=nw;gh=nh;gray=new byte[gw*gh];anchored=false;visible=false;anchors.clear();active=null;pendingCount=0;pendingId=-1;searched=0;searchIndex=0;started=SystemClock.uptimeMillis();}
        for(int y=0;y<gh;y++)for(int x=0;x<gw;x++)gray[y*gw+x]=data[(y*step+step/2)*w+x*step+step/2];
        long now=SystemClock.uptimeMillis();
        regionSnapshot=latestRegion;
        int detected=now-regionSnapshot.at<=500?regionSnapshot.detected:-1;
        // A brief uncertain classification must not reset a valid anchor.
        if(detected<0 && region>=0 && visible){
            if(regionUncertainAt==0)regionUncertainAt=now;
            float own=regionSnapshot.ratio(region), other=0;
            for(int k=0;k<3;k++)if(k!=region)other=Math.max(other,regionSnapshot.ratio(k));
            if(now-regionUncertainAt<LOSS_GRACE_MS && own>=.06f && other<.20f)detected=region;
        }else regionUncertainAt=0;
        if(detected!=region){
            region=detected; visible=false; active=null; misses=0; firstMiss=0;
            pendingCount=0;pendingId=-1;searched=0;searchIndex=0;lostAt=now;
        }
        if(region<0){publish(false,0,"Checking region...");return;}
        // Only match anchors belonging to the currently confirmed biome.
        ArrayList<Anchor> eligible=new ArrayList<Anchor>();
        for(Anchor a:anchors)if(a.species==region)eligible.add(a);
        if(!visible && !eligible.isEmpty()) {
            active=eligible.get(searchIndex % eligible.size());
            ref=active.patch;base=active.base;
        }
        boolean newPlace=!eligible.isEmpty() && !visible && searched>=eligible.size()*2 && now-lostAt>=3500 && now-lastSpawn>=5500 && eligible.size()<8 && pendingCount==0;
        if(eligible.isEmpty() || newPlace){
            if(!anchored && SystemClock.uptimeMillis()-started<delay){publish(false,0,"Exploring... look around");return;}
            base=Math.max(14,Math.min(gw,gh)/4);
            float best=0;int bx=0,by=0;
            // Select a textured patch in the central part of the scene, not a color marker.
            for(int i=0;i<32;i++){
                int x=(int)(gw*(.39f+random.nextFloat()*.22f)),y=(int)(gh*(.39f+random.nextFloat()*.22f));
                float texture=sample(x,y,base,scratch);
                if(sample(x,y,Math.round(base*1.5f),contextScratch)<14)continue;
                if(texture>best){best=texture;bx=x;by=y;}
            }
            if(best<18){publish(false,0,"Exploring... aim at a textured object");return;}
            float[] patch=new float[COUNT], context=new float[COUNT];
            sample(bx,by,base,patch);sample(bx,by,Math.round(base*1.5f),context);
            int species=region;
            int innerBase=Math.max(N,Math.round(base*.65f));
            float[] inner=new float[COUNT];
            if(sample(bx,by,innerBase,inner)<14)inner=null;
            active=new Anchor(patch,context,inner,innerBase,nextId++,species,base);anchors.add(active);ref=patch;
            cx=bx;cy=by;scale=1;displayScale=1;scaleDirection=0;scaleVotes=0;anchored=true;visible=true;misses=0;lastSpawn=now;searched=0;pendingCount=0;pendingId=-1;
            publish(true,1,"Wild monster discovered!");return;
        }
        boolean global=!visible;
        Candidate winner=new Candidate((int)cx,(int)cy,scale);
        if(global){
            for(float z:new float[]{.55f,.75f,1f,1.25f,1.55f,1.9f,2.4f})
                scan(winner,z,gw/2,gh/2,Math.max(gw,gh),5,0);
        }else{
            // Fast local position search at current size and adjacent scales.
            int x=(int)cx,y=(int)cy;
            for(float z:new float[]{scale,scale*.85f,scale*1.18f})
                scan(winner,z,x,y,12,3,.008f);
            // Size search around the best position, not across the whole frame.
            int px=winner.x,py=winner.y;
            for(float z:new float[]{scale*.65f,scale*.75f,scale*.93f,scale*1.08f,scale*1.32f,scale*1.55f,scale*1.8f})
                scan(winner,z,px,py,5,2,.008f);
            if(winner.score<.82f){
                for(float z:new float[]{scale,scale*.75f,scale*1.35f,scale*1.8f})
                    scan(winner,z,x,y,Math.max(18,base),5,.008f);
            }
        }
        int px=winner.x,py=winner.y;float pz=winner.scale;
        for(float z:new float[]{pz*.94f,pz,pz*1.06f})
            scan(winner,z,px,py,2,1,global?0:.008f);
        float bestScale=winner.scale; int bx=winner.x,by=winner.y;
        float score=match(bx,by,Math.max(N,Math.round(base*bestScale)));
        if(!global){
            Candidate old=new Candidate(bx,by,scale);
            scan(old,scale,bx,by,2,1,0);
            if(old.score>=.80f && old.score>=score-.012f){bx=old.x;by=old.y;bestScale=scale;score=old.score;}
        }
        float best=score;
        float contextScore=-2;
        int contextSide=Math.round(base*bestScale*1.5f);
        boolean contextClipped=bx-contextSide/2<0||by-contextSide/2<0||bx-contextSide/2+contextSide>gw||by-contextSide/2+contextSide>gh;
        if(best>.80f && active!=null && sample(bx,by,contextSide,contextScratch)>0){
            contextScore=0;for(int i=0;i<COUNT;i++)contextScore+=contextScratch[i]*active.context[i];contextScore/=COUNT;
        }
        boolean accepted=best >= (global?.93f:.80f) && (contextScore >= (global?.83f:.60f) || (!global && contextClipped && best>=.90f));
        // Local-only fallback: a smaller reference survives zooming in when the
        // outer patch is clipped. Never use this to identify a new location.
        boolean colorSupports=region>=0 && regionSnapshot.ratio(region)>=.13f;
        if(!accepted && !global && active!=null && active.inner!=null && colorSupports){
            int originalBase=base; float[] originalRef=ref;
            base=active.innerBase; ref=active.inner;
            Candidate inner=new Candidate((int)cx,(int)cy,scale);
            for(float z:new float[]{scale,scale*.75f,scale*.9f,scale*1.12f,scale*1.35f,scale*1.65f,scale*1.9f})
                scan(inner,z,(int)cx,(int)cy,12,3,.012f);
            int ix=inner.x,iy=inner.y;float iz=inner.scale;
            for(float z:new float[]{iz*.94f,iz,iz*1.06f})scan(inner,z,ix,iy,2,1,.012f);
            float innerScore=match(inner.x,inner.y,Math.max(N,Math.round(base*inner.scale)));
            base=originalBase;ref=originalRef;
            int fullSide=Math.max(N,Math.round(base*inner.scale));
            float fullScore=match(inner.x,inner.y,fullSide);
            int outer=Math.round(fullSide*1.5f);
            boolean clipped=inner.x-outer/2<0||inner.y-outer/2<0||inner.x-outer/2+outer>gw||inner.y-outer/2+outer>gh;
            if(innerScore>=.94f && (fullScore>=.65f || (clipped && fullScore< -1f && inner.scale>=scale*.95f))){
                bx=inner.x;by=inner.y;bestScale=inner.scale;best=innerScore;accepted=true;
            }
        }
        if(accepted){
            cx=bx;cy=by;
            // Keep search scale responsive; stabilize only the rendered scale.
            scale=bestScale;
            if(global){displayScale=scale;}
            else if(Math.abs(scale/displayScale-1f)>.04f){
                // No multi-frame wait for size changes; small dead zone prevents jitter.
                displayScale=scale;
            }
            if(global){
                if(pendingId==active.id)pendingCount++;else{pendingId=active.id;pendingCount=1;}
                if(pendingCount<3){publish(false,best,"Verifying location...");return;}
            }
            visible=true;misses=0;firstMiss=0;searched=0;pendingCount=0;pendingId=-1;
            publish(true,best,"Tracking");
        }else{
            if(visible){
                if(misses++==0)firstMiss=now;
                // Hide immediately on a failed match, but keep the local search alive briefly.
                if(colorSupports && now-firstMiss<LOSS_GRACE_MS && misses<3){publish(true,best,"Holding last position");return;}
                lostAt=now;searchIndex=Math.max(0,eligible.indexOf(active));searched=0;firstMiss=0;
            }
            visible=false;misses++;pendingCount=0;pendingId=-1;searched++;searchIndex=(searchIndex+1)%eligible.size();
            publish(false,best,"Exploring new location...");
        }
    }
    // Normalize the sampled patch to reduce sensitivity to exposure changes.
    private float sample(int x,int y,int side,float[] out){
        int left=x-side/2,top=y-side/2;
        if(left<0||top<0||left+side>gw||top+side>gh)return 0;
        float sum=0,sq=0;int k=0;
        for(int j=0;j<N;j++)for(int i=0;i<N;i++){
            int xx=left+(2*i+1)*side/(2*N),yy=top+(2*j+1)*side/(2*N);
            float v=gray[yy*gw+xx]&255;out[k++]=v;sum+=v;sq+=v*v;
        }
        float mean=sum/COUNT,sd=(float)Math.sqrt(Math.max(0,sq/COUNT-mean*mean));
        if(sd<5)return 0;
        for(int i=0;i<COUNT;i++)out[i]=(out[i]-mean)/sd;
        return sd;
    }
    private static final class Candidate {
        int x,y;float scale,score=-2;
        Candidate(int x,int y,float scale){this.x=x;this.y=y;this.scale=scale;}
    }
    private void scan(Candidate out,float z,int cx,int cy,int radius,int stride,float penalty){
        if(z<.35f||z>4f)return;
        int side=Math.max(N,Math.round(base*z)),m=side/2;
        if(side>gw||side>gh)return;
        float cost=penalty==0?0:penalty*Math.abs((float)Math.log(z/scale));
        int x0=Math.max(m,cx-radius),x1=Math.min(gw-side+m,cx+radius);
        int y0=Math.max(m,cy-radius),y1=Math.min(gh-side+m,cy+radius);
        for(int y=y0;y<=y1;y+=stride)for(int x=x0;x<=x1;x+=stride){
            float q=match(x,y,side)-cost;
            if(q>out.score){out.score=q;out.x=x;out.y=y;out.scale=z;}
        }
    }
    private float match(int x,int y,int side){
        int left=x-side/2,top=y-side/2;
        if(left<0||top<0||left+side>gw||top+side>gh)return -2;
        if(offsetWidth!=gw){java.util.Arrays.fill(offsets,null);offsetWidth=gw;}
        int[] off=side<offsets.length?offsets[side]:null;
        if(off==null){off=new int[COUNT];int k=0;
            for(int j=0;j<N;j++)for(int i=0;i<N;i++)off[k++]=((2*j+1)*side/(2*N))*gw+(2*i+1)*side/(2*N);
            if(side<offsets.length)offsets[side]=off;
        }
        int sum=0,sq=0,origin=top*gw+left;float dot=0;
        for(int k=0;k<COUNT;k++){int v=gray[origin+off[k]]&255;sum+=v;sq+=v*v;dot+=ref[k]*v;}
        float variance=sq/(float)COUNT-(sum/(float)COUNT)*(sum/(float)COUNT);
        if(variance<64)return -2;
        return dot/(COUNT*(float)Math.sqrt(variance));
    }
    private void publish(final boolean found,final float score,final String message){
        final long now=SystemClock.uptimeMillis();
        final float fps=lastPublish==0?0:1000f/Math.max(1,now-lastPublish); lastPublish=now;
        final float shownScale=displayScale;
        final long elapsed=now-processingStart;
        final int currentRegion=region;
        final float water=regionSnapshot.water,fire=regionSnapshot.fire,forest=regionSnapshot.forest;
        final long regionMs=regionSnapshot.ms;
        final int species=active==null?0:active.species;
        final int id=active==null?0:active.id;
        final float x=1f-cx/Math.max(1,gw),y=1f-cy/Math.max(1,gh);
        // Same 180-degree display transform as the working red-marker version.
        final float width=base*displayScale/Math.max(1,gw)*.65f,height=base*displayScale/Math.max(1,gh)*.65f;
        latestUi.set(new Runnable(){public void run(){if(!closed){view.setRegion(currentRegion,water,fire,forest);if(found)view.setIdentity(id,species);view.setDebug(message+(found?" #"+id:"")+ (anchored?String.format(java.util.Locale.US," %.2f | %.1f FPS | x%.2f | T:%dms C:%dms",score,fps,shownScale,elapsed,regionMs):""));view.updateMarker(found && !captured.contains(id),x,y,width,height);}}});
        if(uiQueued.compareAndSet(false,true) && !view.post(uiDrain))uiQueued.set(false);
    }
    public void close(){closed=true;worker.removeCallbacksAndMessages(null);regionWorker.removeCallbacksAndMessages(null);latestUi.set(null);view.removeCallbacks(uiDrain);thread.quitSafely();regionThread.quitSafely();}
}
