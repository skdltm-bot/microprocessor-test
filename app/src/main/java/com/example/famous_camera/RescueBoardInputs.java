package com.example.famous_camera;

import android.os.SystemClock;
import android.util.Log;
import java.io.*;

/** A cancellable reader for the board's press-only interrupt driver plus ADC4. */
public final class RescueBoardInputs implements AutoCloseable {
    public interface Listener {
        void key(String name);
        void power(int percent);
        void connected(boolean buttons,boolean adc);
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
    private static final String ADC="/sys/devices/12d10000.adc/iio:device0/in_voltage4_raw";
    public RescueBoardInputs(Listener listener){this.listener=listener;}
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
            buttonsReady=true;notifyStatus();
            String[] names={"","Up","Down","Left","Right","Center"};
            int last=0;long lastTime=0;
            while(!closed){
                int code=nextKey(handle);if(code<0)break;
                long now=SystemClock.elapsedRealtime();
                if(code>0 && code<names.length && !closed && (code!=last || now-lastTime>160)){
                    listener.key(names[code]);last=code;lastTime=now;
                }
            }
        }catch(IOException e){Log.w("RescueInput","Button reader",e);}
        finally{
            buttonsReady=false;notifyStatus();stopReader();
        }
    }
    private void stopReader(){
        synchronized(lock){if(reader!=0){stopKeys(reader);reader=0;}}
    }
    private void readPower(){
        while(!closed){
            try(BufferedReader in=new BufferedReader(new FileReader(ADC))){
                int raw=Integer.parseInt(in.readLine().trim());
                int value=RescueInputCalibration.percent(raw,38,1956);
                if(!closed)listener.power(value);
                if(!adcReady){adcReady=true;notifyStatus();}
            }catch(IOException|NumberFormatException e){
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
