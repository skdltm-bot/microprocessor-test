package com.example.famous_camera;
import android.os.SystemClock;
import android.util.Log;
/** Independent workers: blocking LCD ioctls/piezo notes never run on UI, input or FND. */
public final class RescueBoardController implements AutoCloseable {
    private volatile RescueBoardState state;
    private volatile boolean closed;
    private volatile String ledStatus="LED 확인 중",motorStatus="모터 확인 중",lcdStatus="Text LCD 확인 중",piezoStatus="부저 확인 중";
    private final RescueSegment segment=new RescueSegment(60);
    private final Thread[] workers=new Thread[4];
    private final Object soundLock=new Object();
    private String pendingSound;
    private int lastEvent;
    private long lastWarning;
    private final java.util.concurrent.atomic.AtomicInteger motorTest=new java.util.concurrent.atomic.AtomicInteger();
    public void testMotorTurn(int direction){if(!closed)motorTest.set(direction<0?-BoardHardware.STEPS_PER_TURN:BoardHardware.STEPS_PER_TURN);}
    public RescueBoardController(){
        workers[0]=worker("RescueBoardOutput",this::ledLoop);workers[1]=worker("RescueMotor",this::motorLoop);
        workers[2]=worker("RescueTextLCD",this::lcdLoop);workers[3]=worker("RescuePiezo",this::piezoLoop);
    }
    private Thread worker(String name,Runnable task){Thread t=new Thread(task,name);t.setDaemon(true);t.start();return t;}
    private void sleep(long ms){try{Thread.sleep(ms);}catch(InterruptedException ignored){}}
    private int open(int device){return BoardHardware.LOADED?BoardHardware.openDevice(device):-38;}
    private String opened(int fd){return BoardHardware.devicePath(fd)+" · 열기 성공 (실물 확인 필요)";}
    private String failed(String label,int code){String s=BoardHardware.LOADED?BoardHardware.result(label,code):label+" JNI 로딩 실패";Log.w("RescueBoard",s);return s;}
    public void update(RescueBoardState next){update(next,true);}
    public void update(RescueBoardState next,boolean playSound){
        state=next;segment.setNumber(next.seconds);
        if(next.event!=lastEvent){lastEvent=next.event;if(playSound&&!next.sound.isEmpty())testSound(next.sound);}
    }
    public void testSound(String sound){long now=SystemClock.elapsedRealtime();synchronized(soundLock){
        if(closed)return;if("WARN".equals(sound)&&now-lastWarning<2500)return;if("WARN".equals(sound))lastWarning=now;
        if("SUCCESS".equals(pendingSound)||"FAIL".equals(pendingSound)||"LEVEL_UP".equals(pendingSound))return;pendingSound=sound;
    }}
    public String segmentStatus(){return segment.status();}
    public String status(){return ledStatus+"\n"+motorStatus+"\n"+lcdStatus+"\n"+piezoStatus;}
    private void ledLoop(){synchronized(BoardHardware.LED_LOCK){int fd=-1,previous=-1;try{while(!closed){
        if(fd<0){fd=open(BoardHardware.LED);ledStatus=fd<0?failed("LED open",fd):opened(fd);if(fd<0){sleep(2000);continue;}previous=-1;}
        RescueBoardState s=state;if(s!=null&&s.ledMask!=previous){int rc=BoardHardware.writeLed(fd,s.ledMask);
            if(rc<0){ledStatus=failed("LED write",rc);BoardHardware.closeDevice(fd,false);fd=-1;}
            else{previous=s.ledMask;ledStatus=BoardHardware.devicePath(fd)+" · write OK mask="+s.ledMask;}}
        sleep(50);
    }}finally{if(fd>=0){BoardHardware.writeLed(fd,0);BoardHardware.closeDevice(fd,false);}}}}
    private void motorLoop(){synchronized(BoardHardware.MOTOR_LOCK){int fd=-1,position=0;try{while(!closed){
        if(fd<0){fd=open(BoardHardware.MOTOR);motorStatus=fd<0?failed("모터 open",fd):opened(fd);if(fd<0){sleep(2000);continue;}position=0;}
        int testSteps=motorTest.getAndSet(0);
        if(testSteps!=0){
            motorStatus=BoardHardware.devicePath(fd)+" · "+testSteps+"스텝 테스트 중";
            int rc=BoardHardware.turnMotor(fd,testSteps);
            if(rc<0){motorStatus=failed("모터 48스텝 테스트",rc);BoardHardware.closeDevice(fd,true);fd=-1;}
            else motorStatus=BoardHardware.devicePath(fd)+" · "+testSteps+"스텝 명령 완료 (실제 회전은 눈으로 확인)";
            continue;
        }
        RescueBoardState s=state;if(s!=null&&s.motorStep!=position){int delta=Math.max(-16,Math.min(16,s.motorStep-position));int rc=BoardHardware.moveMotor(fd,delta);
            if(rc<0){motorStatus=failed("모터 move",rc);BoardHardware.closeDevice(fd,true);fd=-1;}
            else{position+=delta;motorStatus=BoardHardware.devicePath(fd)+" · 명령 위치 "+position+" step (실제 각도 미측정)";}}
        sleep(40);
    }}finally{if(fd>=0){if(position!=0)BoardHardware.moveMotor(fd,-position);BoardHardware.closeDevice(fd,true);}}}}
    private void lcdLoop(){synchronized(BoardHardware.LCD_LOCK){int fd=-1;String previous="";boolean initialize=true;try{while(!closed){
        if(fd<0){fd=open(BoardHardware.LCD);lcdStatus=fd<0?failed("Text LCD open",fd):opened(fd);if(fd<0){sleep(2000);continue;}initialize=true;previous="";}
        RescueBoardState s=state;if(s!=null){String value=s.line1+"\n"+s.line2;if(!value.equals(previous)){int rc=BoardHardware.writeLcd(fd,s.line1,s.line2,initialize);
            if(rc<0){lcdStatus=failed("Text LCD ioctl",rc);BoardHardware.closeDevice(fd,false);fd=-1;}
            else{previous=value;initialize=false;lcdStatus=BoardHardware.devicePath(fd)+" · ioctl OK (실물 확인 필요)";}}}
        sleep(250);
    }}finally{if(fd>=0)BoardHardware.closeDevice(fd,false);}}}
    private void piezoLoop(){synchronized(BoardHardware.PIEZO_LOCK){int fd=-1;try{while(!closed){
        if(fd<0){fd=open(BoardHardware.PIEZO);piezoStatus=fd<0?failed("부저 open",fd):opened(fd);if(fd<0){sleep(2000);continue;}}
        String sound;synchronized(soundLock){sound=pendingSound;pendingSound=null;}if(sound==null){sleep(50);continue;}
        for(int note:BoardSoundPattern.notes(sound)){if(closed)break;int rc=BoardHardware.playNote(fd,note);
            if(rc<0){piezoStatus=failed("부저 write",rc);BoardHardware.closeDevice(fd,false);fd=-1;break;}
            piezoStatus="/dev/sm9s5422_piezo · "+sound+" note="+note+" write OK";sleep(70);}
    }}finally{if(fd>=0)BoardHardware.closeDevice(fd,false);}}}
    @Override public void close(){closed=true;synchronized(soundLock){pendingSound=null;}segment.close();for(Thread t:workers)if(t!=null)t.interrupt();}
}
