package com.example.famous_camera;

import android.media.AudioManager;
import android.os.*;
import android.view.WindowManager;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;
import java.util.*;

/** Explicit hardware tests, separate from gameplay. Never awards monsters or mission progress. */
public final class BoardDiagnosticsActivity extends AppCompatActivity {
    private final Handler ui=new Handler(Looper.getMainLooper());
    private RescueBoardController board;
    private RescueBoardInputs inputs;
    private CaptureMissSound captureMissSound;
    private LinearLayout box;
    private TextView status;
    private int generation,raw,power,keyCount,angle,mask,number=123456,leftRaw;
    private boolean seen,leftCaptured,chase;
    private String lastKey="없음",first="BOARD TEST V12",second="LCD 2 LINE TEST",calibration="";
    private long keyAt;
    @Override protected void onCreate(Bundle saved){
        super.onCreate(saved);setVolumeControlStream(AudioManager.STREAM_MUSIC);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        ScrollView scroll=new ScrollView(this);box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(16,12,16,12);scroll.addView(box);setContentView(scroll);
        label("실제 보드 장치 점검 · 모터 20ms 수정판",22);
        label("게임과 분리된 점검 화면입니다. 쓰기 성공과 실물 반응을 함께 확인하세요. CE는 눌림 이벤트만 제공하므로 게임의 지속 기술은 ON/OFF 토글입니다.",14);
        status=label("연결 확인 중",13);status.setTypeface(android.graphics.Typeface.MONOSPACE);
        button("LED 순서 점등 / 중지",()->{chase=!chase;mask=chase?1:0;publish();});
        for(int n:new int[]{123456,888888,60})button("FND "+String.format(Locale.US,"%06d",n),()->{number=n;publish();});
        button("모터 왼쪽 약 30°",()->{angle=-30;publish();});
        button("모터 시작 위치로",()->{angle=0;publish();});
        button("모터 오른쪽 약 30°",()->{angle=30;publish();});
        button("모터 정방향 48스텝",()->{if(board!=null)board.testMotorTurn(1);});
        button("모터 역방향 48스텝",()->{if(board!=null)board.testMotorTurn(-1);});
        label("모터는 점검 시작 위치 기준 상대 회전입니다. 위치 센서가 없어 실제 각도는 실물로 확인해야 합니다.",12);
        button("Text LCD 두 줄 출력",()->{first="BOARD TEST V12";second="LCD 2 LINE TEST";publish();});
        button("물리 부저: 완료음",()->{if(board!=null)board.testSound("TARGET");});
        button("물리 부저: 경고음",()->{if(board!=null)board.testSound("WARN");});
        button("물리 부저: 성공음",()->{if(board!=null)board.testSound("SUCCESS");});
        button("포획 실패음: FPGA 부저 3회",()->{if(captureMissSound!=null)captureMissSound.playPiezo();});
        button("포획 실패음: 미디어 소리 3회",()->{if(captureMissSound!=null)captureMissSound.playMedia();});
        CheckBox captureSpeaker=new CheckBox(this);
        captureSpeaker.setText("게임에서 포획 실패음에 미디어 소리 사용");
        captureSpeaker.setChecked(BoardInputSettings.captureMissOnSpeaker(this));
        captureSpeaker.setOnCheckedChangeListener((v,checked)->BoardInputSettings.captureMissOnSpeaker(this,checked));
        box.addView(captureSpeaker);
        label("가변저항 채널과 양 끝 값 보정",18);
        TreeSet<String> paths=new TreeSet<>();paths.add(BoardInputSettings.adc(this));paths.add(BoardInputSettings.DEFAULT_ADC);
        File parent=new File(BoardInputSettings.DEFAULT_ADC).getParentFile();File[] files=parent.listFiles();
        if(files!=null)for(File f:files)if(f.getName().matches("in_voltage[0-9]+_raw"))paths.add(f.getAbsolutePath());
        List<String> channels=new ArrayList<>(paths);Spinner spinner=new Spinner(this);
        spinner.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,channels));
        spinner.setSelection(channels.indexOf(BoardInputSettings.adc(this)));box.addView(spinner);
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?> p){}
            public void onItemSelected(android.widget.AdapterView<?> p,android.view.View v,int i,long id){
                if(!channels.get(i).equals(BoardInputSettings.adc(BoardDiagnosticsActivity.this))){
                    BoardInputSettings.channel(BoardDiagnosticsActivity.this,channels.get(i));leftCaptured=false;seen=false;startInputs();
                }
            }
        });
        button("손잡이 왼쪽 끝 값 기록",()->{if(!seen){toast("ADC 값을 먼저 읽어야 합니다.");return;}leftRaw=raw;leftCaptured=true;calibration="왼쪽 "+leftRaw+" 기록됨. 오른쪽 끝으로 돌린 뒤 저장하세요.";});
        button("손잡이 오른쪽 끝 기록 + 저장",()->{
            if(!seen||!leftCaptured){toast("왼쪽 끝부터 기록하세요.");return;}
            if(!BoardInputSettings.calibrate(this,leftRaw,raw)){toast("양 끝 차이가 너무 작습니다. 채널과 손잡이를 확인하세요.");return;}
            calibration="보정 저장: "+leftRaw+" → "+raw;leftCaptured=false;toast("보정 저장 완료");
        });
        button("돌아가기",this::finish);
    }
    private TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setPadding(0,6,0,6);box.addView(t);return t;}
    private void button(String s,Runnable action){Button b=new Button(this);b.setText(s);b.setOnClickListener(v->action.run());box.addView(b);}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private void publish(){if(board!=null)board.update(new RescueBoardState(number,angle,mask,first,second));}
    private void startInputs(){
        int epoch=++generation;if(inputs!=null)inputs.close();
        if(board==null)return;
        inputs=new RescueBoardInputs(this,new RescueBoardInputs.Listener(){
            public void key(String key){ui.post(()->{if(epoch!=generation)return;lastKey=key;keyCount++;keyAt=SystemClock.elapsedRealtime();});}
            public void power(int value){ui.post(()->{if(epoch==generation)power=value;});}
            public void sample(int value,int percent){ui.post(()->{if(epoch==generation){raw=value;power=percent;seen=true;}});}
            public void connected(boolean keys,boolean adc){}
        });inputs.start();
    }
    private final Runnable refresh=new Runnable(){public void run(){
        if(board==null)return;if(chase){mask=mask>=128?1:mask<<1;publish();}
        status.setText(board.status()+"\n"+board.segmentStatus()+"\n"
            +(inputs==null?"":inputs.detail())+"\n마지막 버튼: "+lastKey+" · "+keyCount+"회"
            +(keyAt==0?"":" · "+((SystemClock.elapsedRealtime()-keyAt)/1000)+"초 전")
            +"\nADC raw="+(seen?raw:"읽기 대기")+" / "+power+"%"
            +"\n저장 보정 "+BoardInputSettings.left(BoardDiagnosticsActivity.this)+" → "+BoardInputSettings.right(BoardDiagnosticsActivity.this)
            +"\n"+calibration);ui.postDelayed(this,400);
    }};
    @Override protected void onResume(){super.onResume();captureMissSound=new CaptureMissSound(this);board=new RescueBoardController();publish();startInputs();ui.post(refresh);}
    @Override protected void onPause(){++generation;ui.removeCallbacksAndMessages(null);if(captureMissSound!=null){captureMissSound.close();captureMissSound=null;}if(inputs!=null){inputs.close();inputs=null;}if(board!=null){board.close();board=null;}super.onPause();}
}
