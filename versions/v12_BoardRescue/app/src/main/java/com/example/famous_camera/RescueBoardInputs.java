package com.example.famous_camera;

import android.os.SystemClock;
import android.util.Log;
import java.io.*;
import android.content.Context;

/** A cancellable reader for the board's press-only interrupt driver plus ADC4. */
public final class RescueBoardInputs implements AutoCloseable {
    public interface Listener {
        void key(String name);
        void power(int percent);
        void connected(boolean buttons,boolean adc);
        default void sample(int raw,int percent){}
    }
    private final Listener listener;
    private volatile boolean closed,buttonsReady,adcReady;
    private final Object lock=new Object();
    private long reader;
    private static native long startKeys();
    private static native int nextKey(long handle);
    private static native void stopKeys(long handle);
    private static final boolean LOADED;
    static { boolean ok;try{System.loadLibrary("rescue_board");ok=true;}
        catch(UnsatisfiedLinkError e){ok=false;}LOADED=ok;}
    private Thread adcThread;
    private final Context context;
    private volatile String detail="입력 연결 확인 중";
    private volatile String buttonDetail="버튼 입력 연결 확인 중";
    public RescueBoardInputs(Context context,Listener listener){this.context=context.getApplicationContext();this.listener=listener;}
    public String detail(){return buttonDetail+"\n"+detail;}
    public void start(){
        Thread keys=new Thread(this::readButtons,"RescueButtons");keys.setDaemon(true);keys.start();
        adcThread=new Thread(this::readPower,"RescueADC");adcThread.setDaemon(true);adcThread.start();
    }
    private void notifyStatus(){if(!closed)listener.connected(buttonsReady,adcReady);}
    private void readButtons(){
        try {
            if(!LOADED || !new File("/dev/sm9s5422_interrupt").canRead())
                throw new IOException("Button device is not readable");
            final long handle;
            synchronized(lock){
                if(closed)return;
                handle=startKeys();reader=handle;
            }
            if(handle==0)throw new IOException("Native input reader failed");
            buttonsReady=true;buttonDetail="/dev/sm9s5422_interrupt · 수신 대기";notifyStatus();
            String[] names={"","Up","Down","Left","Right","Center"};
            int last=0;long lastTime=0;
            while(!closed){
                int code=nextKey(handle);if(code<0){buttonDetail="버튼 입력 스트림 종료 · 드라이버/권한 확인";break;}
                long now=SystemClock.elapsedRealtime();
                if(code>0 && code<names.length && !closed && (code!=last || now-lastTime>160)){
                    buttonDetail="버튼 수신: "+names[code];Log.i("RescueInput",buttonDetail);
                    listener.key(names[code]);last=code;lastTime=now;
                }
            }
        }catch(IOException e){buttonDetail="버튼 읽기 실패: "+e.getMessage();Log.w("RescueInput","Button reader",e);}
        finally{
            buttonsReady=false;notifyStatus();stopReader();
        }
    }
    private void stopReader(){
        synchronized(lock){if(reader!=0){stopKeys(reader);reader=0;}}
    }
    private void readPower(){
        while(!closed){
            try(BufferedReader in=new BufferedReader(new FileReader(BoardInputSettings.adc(context)))){
                int raw=Integer.parseInt(in.readLine().trim());
                int value=RescueInputCalibration.percent(raw,BoardInputSettings.left(context),BoardInputSettings.right(context));
                detail=BoardInputSettings.adc(context)+" raw="+raw+" / "+value+"%";
                if(!closed){listener.sample(raw,value);listener.power(value);}
                if(!adcReady){adcReady=true;notifyStatus();}
            }catch(IOException|IllegalArgumentException e){
                detail="ADC 읽기 실패: "+e.getMessage();
                if(adcReady){adcReady=false;notifyStatus();}
                Log.w("RescueInput","ADC4 read failed",e);
            }
            try{Thread.sleep(120);}catch(InterruptedException e){break;}
        }
    }
    @Override public void close(){
        closed=true;
        stopReader();
        if(adcThread!=null)adcThread.interrupt();
    }
}
