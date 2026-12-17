#include <jni.h>
#include <fcntl.h>
#include <unistd.h>
#include <sys/ioctl.h>
#include <sys/wait.h>
#include <signal.h>
#include <errno.h>
#include <stdint.h>
#include <string.h>
#include <stdio.h>
#include <time.h>

static int bsp_step_fd=-1, motor_phase=0;

/* Same four-byte wave sequence and 20 ms dwell as the motor lab whose
 * physical rotation was confirmed on 2026-12-17. Both capture and rescue
 * call this path under BoardHardware.MOTOR_LOCK. Return -errno on failure.
 * A successful write is not position feedback. */
static int motor_coils(int fd,const unsigned char coils[4]){
    ssize_t rc;do{rc=write(fd,coils,4);}while(rc<0 && errno==EINTR);
    return rc<0?-errno:(rc==0 || rc==4?0:-EIO);
}
static int motor_wave(int fd,int steps){
    int result=0;
    for(int i=0;i<(steps>0?steps:-steps);i++){
        motor_phase=(motor_phase+(steps>0?1:3))%4;
        unsigned char coils[4]={0,0,0,0};coils[motor_phase]=1;
        result=motor_coils(fd,coils);if(result<0)break;
        usleep(20000);
    }
    const unsigned char off[4]={0,0,0,0};
    int stopped=motor_coils(fd,off);
    return result<0?result:stopped;
}

/* BSP read() copies 100 bytes but returns 0 on success. A normal cat/FileInputStream
 * treats this as EOF. Isolate the blocking read in a tiny child using only syscalls;
 * the parent can cancel it without installing process-wide signal handlers. */
JNIEXPORT jlong JNICALL Java_com_example_famous_1camera_RescueBoardInputs_startKeys
  (JNIEnv *env,jclass type){
    int p[2];if(pipe(p)<0)return 0;
    pid_t pid=fork();
    if(pid<0){close(p[0]);close(p[1]);return 0;}
    if(pid==0){
        for(int fd=0;fd<1024;fd++)if(fd!=p[1])close(fd);
        int fd=open("/dev/sm9s5422_interrupt",O_RDONLY);
        if(fd<0)_exit(1);
        for(;;){
            char data[128]={0};
            ssize_t result=read(fd,data,100);
            if(result<0){if(errno==EINTR)continue;_exit(2);}
            unsigned char code=0;
            if(!strncmp(data,"Up",2))code=1;
            else if(!strncmp(data,"Down",4))code=2;
            else if(!strncmp(data,"Left",4))code=3;
            else if(!strncmp(data,"Right",5))code=4;
            else if(!strncmp(data,"Center",6))code=5;
            if(code){if(write(p[1],&code,1)!=1)_exit(0);}
            else usleep(20000);
        }
    }
    close(p[1]);return ((jlong)pid<<32)|(uint32_t)p[0];
}
JNIEXPORT jint JNICALL Java_com_example_famous_1camera_RescueBoardInputs_nextKey
  (JNIEnv *env,jclass type,jlong handle){
    unsigned char code;int fd=(int)(uint32_t)handle;ssize_t result;
    do{result=read(fd,&code,1);}while(result<0 && errno==EINTR);
    return result==1?code:-1;
}
JNIEXPORT void JNICALL Java_com_example_famous_1camera_RescueBoardInputs_stopKeys
  (JNIEnv *env,jclass type,jlong handle){
    if(!handle)return;
    pid_t pid=(pid_t)(handle>>32);kill(pid,SIGKILL);
    while(waitpid(pid,0,0)<0 && errno==EINTR){}
    close((int)(uint32_t)handle);
}

/* Protocols taken from the supplied LED, segment and Week13 motor lesson sources. */
JNIEXPORT jint JNICALL Java_com_example_famous_1camera_RescueBoardController_openDevice
  (JNIEnv *env, jclass type, jint device) {
    const char *paths[]={"/dev/sm9s5422_led","/dev/sm9s5422_segment","/dev/sm9s5422_motor"};
    if(device<0 || device>2)return -1;
    int fd=open(paths[device],device==2?O_RDWR:O_WRONLY);
    if(device==2 && fd<0){
        fd=open("/dev/sm9s5422_step",O_WRONLY);
        bsp_step_fd=fd;motor_phase=0;
    }
    return fd;
}
JNIEXPORT jint JNICALL Java_com_example_famous_1camera_RescueBoardController_writeDevice
  (JNIEnv *env, jclass type, jint fd, jbyteArray data) {
    if(fd<0 || !data)return -1;
    jsize n=(*env)->GetArrayLength(env,data);
    jbyte *bytes=(*env)->GetByteArrayElements(env,data,0);
    if(!bytes)return -1;
    int result=(int)write(fd,bytes,n);
    (*env)->ReleaseByteArrayElements(env,data,bytes,JNI_ABORT);
    /* The board's original LED and step drivers return 0 after a successful write. */
    return result==n || result==0?0:-1;
}
JNIEXPORT jint JNICALL Java_com_example_famous_1camera_RescueBoardController_moveMotor
  (JNIEnv *env, jclass type, jint fd, jint steps) {
    if(fd<0 || steps < -16 || steps >16)return -1;
    if(!steps)return 0;
    if(fd==bsp_step_fd){
        int rc=motor_wave(fd,steps);
        if(rc<0){errno=-rc;return -1;}return 0;
    }
    if(ioctl(fd,7,20)<0)return -1;
    return ioctl(fd,steps>0?5:6,steps>0?steps:-steps);
}
JNIEXPORT void JNICALL Java_com_example_famous_1camera_RescueBoardController_closeDevice
  (JNIEnv *env, jclass type, jint fd, jboolean motor) {
    if(fd>=0){
        if(motor){
            if(fd==bsp_step_fd){unsigned char off[4]={0,0,0,0};write(fd,off,4);bsp_step_fd=-1;}
            else ioctl(fd,0,0);
        }
        close(fd);
    }
}

/* FND-only API: retain actual write return and errno for diagnostics. */
JNIEXPORT jint JNICALL Java_com_example_famous_1camera_RescueSegment_openSegment(JNIEnv *env,jclass type){
    int fd=open("/dev/sm9s5422_segment",O_WRONLY);
    return fd<0?-errno:fd;
}
JNIEXPORT jint JNICALL Java_com_example_famous_1camera_RescueSegment_writeSegment(JNIEnv *env,jclass type,jint fd,jbyteArray digits){
    if(fd<0 || !digits || (*env)->GetArrayLength(env,digits)!=6)return -EINVAL;
    jbyte raw[6];(*env)->GetByteArrayRegion(env,digits,0,6,raw);
    for(int i=0;i<6;i++)if(raw[i]<0 || raw[i]>9)return -EINVAL;
    ssize_t rc;do{rc=write(fd,raw,6);}while(rc<0 && errno==EINTR);
    return rc<0?-errno:(jint)rc;
}
JNIEXPORT void JNICALL Java_com_example_famous_1camera_RescueSegment_closeSegment(JNIEnv *env,jclass type,jint fd){if(fd>=0)close(fd);}

/* v12 physical LCD/piezo APIs. Protocol evidence: HARDWARE_PROTOCOLS.md.
 * TextLCD BSP exposes scalar ioctls, not write(32-byte string).
 * Piezo BSP copies write count into one int: always pass EXACTLY 4 bytes. */
JNIEXPORT jint JNICALL Java_com_example_famous_1camera_BoardHardware_openDevice(JNIEnv *env,jclass type,jint device){
    int fd;
    if(device==3)fd=open("/dev/sm9s5422_textlcd",O_WRONLY);
    else if(device==4)fd=open("/dev/sm9s5422_piezo",O_WRONLY);
    else if(device==0 || device==2){errno=0;fd=Java_com_example_famous_1camera_RescueBoardController_openDevice(env,type,device);}
    else return -EINVAL;
    return fd<0?-(errno?errno:EIO):fd;
}
JNIEXPORT jstring JNICALL Java_com_example_famous_1camera_BoardHardware_devicePath(JNIEnv *env,jclass type,jint fd){
    char link[64],path[256];snprintf(link,sizeof(link),"/proc/self/fd/%d",fd);
    ssize_t n=readlink(link,path,sizeof(path)-1);if(n<0)return (*env)->NewStringUTF(env,"unknown device");
    path[n]=0;return (*env)->NewStringUTF(env,path);
}
JNIEXPORT jstring JNICALL Java_com_example_famous_1camera_BoardHardware_errorText(JNIEnv *env,jclass type,jint result){
    return (*env)->NewStringUTF(env,strerror(result<0?-result:result));
}
JNIEXPORT jint JNICALL Java_com_example_famous_1camera_BoardHardware_writeLed(JNIEnv *env,jclass type,jint fd,jint mask){
    if(fd<0)return -EBADF;unsigned char bytes[8];for(int i=0;i<8;i++)bytes[i]=(mask>>i)&1;
    ssize_t rc=write(fd,bytes,8);return rc<0?-errno:rc==0 || rc==8?0:-EIO;
}
JNIEXPORT jint JNICALL Java_com_example_famous_1camera_BoardHardware_moveMotor(JNIEnv *env,jclass type,jint fd,jint steps){
    if(fd<0)return -EBADF;if(steps < -16 || steps >16)return -EINVAL;errno=0;
    int rc=Java_com_example_famous_1camera_RescueBoardController_moveMotor(env,type,fd,steps);
    return rc<0?-(errno?errno:EIO):0;
}
JNIEXPORT jint JNICALL Java_com_example_famous_1camera_BoardHardware_turnMotor(JNIEnv *env,jclass type,jint fd,jint steps){
    if(fd<0)return -EBADF;
    if(steps!=48 && steps!=-48)return -EINVAL;
    if(fd==bsp_step_fd)return motor_wave(fd,steps);
    if(ioctl(fd,7,20)<0)return -errno;
    return ioctl(fd,steps>0?5:6,48)<0?-errno:0;
}
static int lcd_ioctl(int fd,unsigned long command,unsigned long arg){
    int rc;do{rc=ioctl(fd,command,arg);}while(rc<0 && errno==EINTR);
    return rc<0?-errno:0;
}
static int lcd_line(JNIEnv *env,int fd,jstring text,unsigned long address){
    int rc=lcd_ioctl(fd,address,0);if(rc<0)return rc;
    const char *s=text?(*env)->GetStringUTFChars(env,text,0):NULL;
    if(text && !s)return -ENOMEM;
    size_t n=s?strlen(s):0;
    for(int i=0;i<16;i++){
        unsigned char ch=i<(int)n?(unsigned char)s[i]:' ';
        if(ch<32 || ch>126)ch='?';
        rc=lcd_ioctl(fd,0x563d,ch);if(rc<0)break;
    }
    if(s)(*env)->ReleaseStringUTFChars(env,text,s);return rc;
}
JNIEXPORT jint JNICALL Java_com_example_famous_1camera_BoardHardware_writeLcd(JNIEnv *env,jclass type,jint fd,jstring first,jstring second,jboolean init){
    if(fd<0)return -EBADF;int rc;
    if(init){const unsigned long cmds[]={0x5631,0x5632,0x5638,0x563a};
        for(int i=0;i<4;i++){rc=lcd_ioctl(fd,cmds[i],0);if(rc<0)return rc;usleep(2000);}}
    rc=lcd_line(env,fd,first,0x563b);return rc<0?rc:lcd_line(env,fd,second,0x563c);
}
JNIEXPORT jint JNICALL Java_com_example_famous_1camera_BoardHardware_playNote(JNIEnv *env,jclass type,jint fd,jint note){
    if(fd<0)return -EBADF;if(note<0 || note>=24)return -EINVAL;
    int32_t value=note;ssize_t rc;do{rc=write(fd,&value,sizeof(value));}while(rc<0 && errno==EINTR);
    return rc<0?-errno:rc==0 || rc==sizeof(value)?0:-EIO;
}
/* The FPGA driver's one-byte write updates the tone register immediately.
 * The stock sm9s5422_piezo note interface has a fixed hold time. */
static int fpga_piezo_tone(int fd, uint8_t tone) {
    ssize_t count;
    do { count = write(fd, &tone, 1); } while (count < 0 && errno == EINTR);
    return count == 1 ? 0 : count < 0 ? -errno : -EIO;
}

static void capture_piezo_delay(long milliseconds) {
    struct timespec remaining = { 0, milliseconds * 1000000L };
    while (nanosleep(&remaining, &remaining) < 0 && errno == EINTR) {}
}

JNIEXPORT jint JNICALL Java_com_example_famous_1camera_BoardHardware_playCaptureMissPiezo
  (JNIEnv *env, jclass type) {
    int fd = open("/dev/fpga_piezo", O_WRONLY | O_CLOEXEC);
    if (fd < 0) return -errno;

    int result = 0;
    for (int i = 0; i < 3; i++) {
        result = fpga_piezo_tone(fd, 4);
        if (result < 0) break;
        capture_piezo_delay(90);
        result = fpga_piezo_tone(fd, 0);
        if (result < 0) break;
        if (i < 2) capture_piezo_delay(240);
    }
    if (result < 0) fpga_piezo_tone(fd, 0);
    close(fd);
    return result;
}

JNIEXPORT void JNICALL Java_com_example_famous_1camera_BoardHardware_closeDevice(JNIEnv *env,jclass type,jint fd,jboolean motor){
    Java_com_example_famous_1camera_RescueBoardController_closeDevice(env,type,fd,motor);
}
