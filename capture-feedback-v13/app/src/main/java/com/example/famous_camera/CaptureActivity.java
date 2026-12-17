package com.example.famous_camera;

import android.media.AudioManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

public class CaptureActivity extends MainActivity {
    private MonsterView monster;
    private CaptureBoardFeedback feedback;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        FrameLayout content = findViewById(android.R.id.content);
        monster = findViewById(R.id.monster_view);
        View navigation = getLayoutInflater().inflate(R.layout.field_navigation, content, false);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        content.addView(navigation, params);
        navigation.addOnLayoutChangeListener((view, left, top, right, bottom,
                oldLeft, oldTop, oldRight, oldBottom) -> monster.setBottomOverlayHeight(bottom - top));
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        ShellNavigation.bindField(this, navigation, R.id.nav_capture);
    }

    @Override protected void onResume() {
        super.onResume();
        feedback = new CaptureBoardFeedback(this);
        monster.setCaptureListener(feedback);
    }

    @Override protected void onPause() {
        monster.setCaptureListener(null);
        if (feedback != null) {
            feedback.close();
            feedback = null;
        }
        super.onPause();
    }
}
