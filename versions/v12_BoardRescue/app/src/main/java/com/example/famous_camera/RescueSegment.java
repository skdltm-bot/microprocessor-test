package com.example.famous_camera;

import android.os.SystemClock;
import android.util.Log;

/** Dedicated six-digit scan. Numeric bytes 0..9, not ASCII or packed integer. */
public final class RescueSegment implements AutoCloseable {
    private static final Object DEVICE_LOCK=new Object();
    private static final boolean LOADED;
    static {boolean ok;try{System.loadLibrary("rescue_board");ok=true;}catch(UnsatisfiedLinkError e){ok=false;}LOADED=ok;}
    private static native int openSegment();
    private static native int writeSegment(int fd,byte[] digits);
    private static native void closeSegment(int fd);
    private volatile boolean closed;
    private volatile int number;
    private volatile String status="FND 연결 확인 중";
    private final Thread worker;
    public RescueSegment(int initial){setNumber(initial);worker=new Thread(this::scan,"RescueFND");worker.setDaemon(true);worker.start();}
    public void setNumber(int n){number=Math.max(0,Math.min(999999,n));}
    public String status(){return status;}
    private void scan(){
        synchronized(DEVICE_LOCK){
            if(closed)return;
            if(!LOADED){status="FND JNI 로딩 실패";return;}
            int fd=openSegment();
            if(fd<0){status="FND open errno="+(-fd);Log.e("RescueFND",status);return;}
            byte[] digits=new byte[6];int previous=-1, scans=0;long report=0;
            try{
                while(!closed){
                    int n=number;
                    if(n!=previous){int v=n;for(int i=5;i>=0;i--){digits[i]=(byte)(v%10);v/=10;}previous=n;}
                    long start=SystemClock.elapsedRealtime();int rc=writeSegment(fd,digits);long took=SystemClock.elapsedRealtime()-start;
                    if(rc!=0 && rc!=6){status=rc<0?"FND write errno="+(-rc):"FND short write="+rc;Log.e("RescueFND",status);break;}
                    scans++;
                    long now=SystemClock.elapsedRealtime();
                    if(now-report>=1000){report=now;status="FND write="+rc+" · "+took+"ms · scan="+scans;Log.i("RescueFND",status);}
                    // BSP scans six digits (~12 ms) inside write; do not add the old 20 ms gap.
                    // On a nonblocking driver, cap calls at ~100 Hz to avoid busy looping.
                    SystemClock.sleep(took>=8?1:Math.max(1,10-took));
                }
            }finally{closeSegment(fd);}
        }
    }
    @Override public void close(){closed=true;worker.interrupt();}
}
