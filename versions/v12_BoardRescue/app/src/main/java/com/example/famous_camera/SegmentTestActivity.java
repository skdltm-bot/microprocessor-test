package com.example.famous_camera;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.*;
import android.view.WindowManager;
import androidx.appcompat.app.AppCompatActivity;

/** Isolated FND test: no LED, motor, camera or input driver opened by this Activity. */
public final class SegmentTestActivity extends AppCompatActivity {
    private RescueSegment segment;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private TextView info;
    private int value=123456;
    private final Runnable refresh=new Runnable(){public void run(){if(segment==null)return;info.setText("기대 숫자: "+String.format(java.util.Locale.US,"%06d",value)+"\n"+segment.status()+"\n실물 표시를 확인하세요. write 성공만으로 점등이 보장되지는 않습니다.");ui.postDelayed(this,250);}};
    @Override protected void onCreate(Bundle saved){super.onCreate(saved);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(20,20,20,20);
        info=new TextView(this);info.setTextSize(20);box.addView(info);
        for(int n:new int[]{123456,888888,60}){Button b=new Button(this);b.setText(String.format(java.util.Locale.US,"%06d 출력",n));b.setOnClickListener(v->{value=n;if(segment!=null)segment.setNumber(n);});box.addView(b);}
        Button back=new Button(this);back.setText("지도 돌아가기");back.setOnClickListener(v->finish());box.addView(back);setContentView(box);
    }
    @Override protected void onResume(){super.onResume();segment=new RescueSegment(value);ui.post(refresh);}
    @Override protected void onPause(){ui.removeCallbacksAndMessages(null);if(segment!=null){segment.close();segment=null;}super.onPause();}
}
