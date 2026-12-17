package com.example.famous_camera;

import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;

import java.util.EnumSet;

public class HomeActivity extends AppCompatActivity implements ExplorationMapView.Listener {
    private ExplorationMapView map;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setBackgroundDrawable(new ColorDrawable(0xFF0B1727));
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(0xFF0B1727);
            getWindow().setNavigationBarColor(0xFF0B1727);
        }
        setContentView(R.layout.activity_home);
        map = new ExplorationMapView(this, this);
        FrameLayout mapContainer = findViewById(R.id.home_map);
        mapContainer.addView(map, new FrameLayout.LayoutParams(-1, -1));
        findViewById(R.id.home_menu).setOnClickListener(this::openMenu);
    }

    @Override protected void onResume() {
        super.onResume();
        EnumSet<ExpeditionRegion> unlocked = EnumSet.noneOf(ExpeditionRegion.class);
        for (ExpeditionRegion region : ExpeditionRegion.values()) {
            if (MonsterRepository.count(this, region.speciesId) > 0) unlocked.add(region);
        }
        map.setUnlocked(unlocked);
        TextView hint = findViewById(R.id.home_map_hint);
        hint.setText(unlocked.isEmpty() ? R.string.expedition_start_hint : R.string.expedition_unlocked_hint);
    }

    @Override public void explore() {
        startActivity(CaptureActivity.expeditionIntent(this));
    }

    @Override public void openMission(ExpeditionRegion region) {
        if (MonsterRepository.count(this, region.speciesId) > 0) {
            startActivity(RescueMissionActivity.expeditionIntent(this, region));
        } else {
            explore();
        }
    }

    private void openMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, R.string.expedition_collection, 0, R.string.expedition_collection);
        menu.getMenu().add(0, R.string.expedition_all_missions, 1, R.string.expedition_all_missions);
        menu.getMenu().add(0, R.string.expedition_diagnostics, 2, R.string.expedition_diagnostics);
        menu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.string.expedition_collection) startActivity(new Intent(this, CollectionActivity.class));
            else if (id == R.string.expedition_all_missions) startActivity(new Intent(this, MissionActivity.class));
            else if (id == R.string.expedition_diagnostics) startActivity(new Intent(this, BoardDiagnosticsActivity.class));
            else return false;
            return true;
        });
        menu.show();
    }
}
