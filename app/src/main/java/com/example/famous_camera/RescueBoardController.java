package com.example.famous_camera;

import android.os.Handler;
import android.os.HandlerThread;


/** Verified lesson-driver outputs. Unverified input/LCD/buzzer protocols are not guessed. */
public final class RescueBoardController implements AutoCloseable {
    private static final boolean LOADED;
    static {
        boolean ok;
        try { System.loadLibrary("rescue_board"); ok=true; }
        catch(UnsatisfiedLinkError e) { ok=false; }
        LOADED=ok;
    }
    private static native int openDevice(int device);
    private static native int writeDevice(int fd, byte[] bytes);
    private static native int moveMotor(int fd, int steps);
    private static native void closeDevice(int fd, boolean motor);
    private final HandlerThread outputThread=new HandlerThread("RescueBoardOutput");
    private final HandlerThread motorThread=new HandlerThread("RescueMotor");
    private final Handler output, motor;
    private volatile RescueBoardState state;
    private volatile boolean closed;
    private volatile String status="보드 출력 연결 확인 중";
    private volatile String motorStatus="모터 확인 중";
    private int led=-1, motorFd=-1, position;
    private final RescueSegment segment=new RescueSegment(60);
    public RescueBoardController() {
        outputThread.start(); motorThread.start();
        output=new Handler(outputThread.getLooper()); motor=new Handler(motorThread.getLooper());
        output.post(() -> {
            if(LOADED) { led=openDevice(0); }
            status="LED "+(led>=0?"연결":"미연결");
            output.post(refresh);
        });
        motor.post(() -> {
            if(LOADED)motorFd=openDevice(2);
            motorStatus="모터 "+(motorFd>=0?"연결":"미연결");
            motor.post(rotate);
        });
    }
    public void update(RescueBoardState next) { state=next; segment.setNumber(next.seconds); }
    public String segmentStatus(){return segment.status();}
    public String status() { return status+" · "+motorStatus; }
    private final Runnable refresh=new Runnable() {
        public void run() {
            if(closed)return;
            RescueBoardState s=state;
            if(s!=null) {
                if(led>=0) {
                    byte[] bytes=new byte[8];
                    for(int i=0;i<8;i++)bytes[i]=(byte)((s.ledMask>>i)&1);
                    if(writeDevice(led,bytes)<0) {closeDevice(led,false);led=-1;
                        status="LED 쓰기 실패 · 장치 권한/드라이버 확인";}
                }
            }
            output.postDelayed(this,20);
        }
    };
    private final Runnable rotate=new Runnable() {
        public void run() {
            if(closed)return;
            RescueBoardState s=state;
            if(s!=null && motorFd>=0 && s.motorStep!=position) {
                int delta=s.motorStep-position;
                if(moveMotor(motorFd,delta)>=0)position=s.motorStep;
                else {closeDevice(motorFd,true);motorFd=-1; motorStatus="모터 제어 실패";}
            }
            motor.postDelayed(this,50);
        }
    };
    @Override public void close() {
        closed=true; segment.close();
        output.removeCallbacksAndMessages(null); motor.removeCallbacksAndMessages(null);
        output.post(() -> {
            if(led>=0){writeDevice(led,new byte[8]);closeDevice(led,false);}
            outputThread.quitSafely();
        });
        motor.post(() -> {
            if(motorFd>=0){
                // Return to the session's starting direction, then de-energize the coils.
                if(position!=0)moveMotor(motorFd,-position);
                closeDevice(motorFd,true);
            }
            motorThread.quitSafely();
        });
    }
}
