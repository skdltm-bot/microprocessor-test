package com.example.famous_camera;
/** BSP output protocols. A negative result is -errno. */
public final class BoardHardware {
    public static final int LED=0,MOTOR=2,LCD=3,PIEZO=4;
    static final int STEPS_PER_TURN = 48;
    static final Object LED_LOCK=new Object(),MOTOR_LOCK=new Object(),LCD_LOCK=new Object(),PIEZO_LOCK=new Object();
    public static final boolean LOADED;
    static{boolean ok;try{System.loadLibrary("rescue_board");ok=true;}catch(UnsatisfiedLinkError e){ok=false;}LOADED=ok;}
    private BoardHardware(){}
    static native int openDevice(int device);
    static native String devicePath(int fd);
    static native String errorText(int result);
    static native int writeLed(int fd,int mask);
    static native int moveMotor(int fd,int steps);
    static native int turnMotor(int fd,int steps);
    static native int writeLcd(int fd,String first,String second,boolean initialize);
    static native int playNote(int fd,int note);
    static native int playCaptureMissPiezo();
    static native void closeDevice(int fd,boolean motor);
    static String result(String label,int rc){return label+" errno="+(-rc)+" "+errorText(rc);}
}
