package com.example.famous_camera;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_home);
        ShellNavigation.header(this, "몬스터 탐험", "탐험하고, 구조하고, 함께 성장해요.");
        findViewById(R.id.shell_home).setVisibility(android.view.View.GONE);
        findViewById(R.id.open_capture).setOnClickListener(v ->
                startActivity(new Intent(this, CaptureActivity.class)));
        findViewById(R.id.open_mission).setOnClickListener(v ->
                startActivity(new Intent(this, MissionActivity.class)));
        findViewById(R.id.open_collection).setOnClickListener(v ->
                startActivity(new Intent(this, CollectionActivity.class)));
        findViewById(R.id.open_diagnostics).setOnClickListener(v ->
                startActivity(new Intent(this, BoardDiagnosticsActivity.class)));
    }

    @Override protected void onResume() {
        super.onResume();
        ((TextView)findViewById(R.id.home_inventory)).setText(
                "발견한 몬스터 " + MonsterRepository.discoveredCount(this)
                + " / 3종   ·   보유 " + MonsterRepository.totalCount(this) + "마리");
    }
}

