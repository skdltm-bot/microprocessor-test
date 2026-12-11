package com.example.famous_camera;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

public class CaptureActivity extends MainActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout content = findViewById(android.R.id.content);
        final MonsterView monster = findViewById(R.id.monster_view);
        final View navigation = getLayoutInflater().inflate(R.layout.navigation_modes, content, false);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        content.addView(navigation, params);
        navigation.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob) {
                monster.setBottomOverlayHeight(b-t);
            }
        });
        if(getSupportActionBar()!=null)getSupportActionBar().hide();
        ShellNavigation.bind(this,navigation,R.id.nav_capture);
    }
}
