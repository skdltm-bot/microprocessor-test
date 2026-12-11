#include <jni.h>
#include <fcntl.h>
#include <unistd.h>
#include <sys/ioctl.h>
#include <sys/wait.h>
#include <signal.h>
#include <errno.h>
#include <stdint.h>
#include <string.h>

static int bsp_step_fd=-1, motor_phase=0;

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
        for(int i=0;i<(steps>0?steps:-steps);i++){
            motor_phase=(motor_phase+(steps>0?1:3))%4;
            unsigned char coils[4]={0,0,0,0};coils[motor_phase]=1;
            if(write(fd,coils,4)<0)return -1;
            usleep(5000);
        }
        unsigned char off[4]={0,0,0,0};
        return write(fd,off,4)<0?-1:0;
    }
    if(ioctl(fd,7,5)<0)return -1;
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
