package com.example.famous_camera;

import android.os.Bundle;
import android.content.Intent;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MissionActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_missions);
        ShellNavigation.header(this,"구조 지도","지도에서 강 · 화산 · 숲 중 구조할 지역을 누르세요.");
        ShellNavigation.bind(this,findViewById(R.id.mode_navigation),R.id.nav_mission);
        ((android.widget.FrameLayout)findViewById(R.id.rescue_map_container))
                .addView(new RescueRegionMapView(this,this::chooseRegion));
    }
    private void chooseRegion(String region) {
        String[] ids=MissionDefinition.idsForRegion(region);
        String[] labels=new String[3];
        for(int i=0;i<3;i++){
            MissionDefinition m=MissionDefinition.fromId(ids[i]);
            labels[i]=m.title+"\n"+MonsterCatalog.name(m.speciesId)+" · 보유 "
                    +MonsterRepository.count(this,m.speciesId)+"마리";
        }
        new AlertDialog.Builder(this).setTitle(MissionDefinition.regionName(region)+" · 구조 미션 선택")
                .setItems(labels,(dialog,index)->startActivity(new Intent(this,RescueMissionActivity.class)
                        .putExtra("mission_id",ids[index])))
                .setNegativeButton("지도 보기",null)
                .setNeutralButton("장치 점검",(dialog,which)->startActivity(new Intent(this,BoardDiagnosticsActivity.class))).show();
    }
}

