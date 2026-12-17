package com.example.famous_camera;

import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;

public class CaptureActivity extends MainActivity implements MonsterView.CaptureListener {
    private static final String EXTRA_EXPEDITION = "from_expedition_map";
    private static final String STATE_NEXT = "capture_next_visible";

    private MonsterView monster;
    private CaptureBoardFeedback feedback;
    private View navigation;
    private View nextBar;
    private boolean expedition;
    private boolean nextAvailable;

    static Intent expeditionIntent(Context context) {
        return new Intent(context, CaptureActivity.class).putExtra(EXTRA_EXPEDITION, true);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        expedition = getIntent().getBooleanExtra(EXTRA_EXPEDITION, false);
        nextAvailable = state != null && state.getBoolean(STATE_NEXT);

        FrameLayout content = findViewById(android.R.id.content);
        monster = findViewById(R.id.monster_view);
        View overlay = getLayoutInflater().inflate(R.layout.capture_overlay, content, false);
        content.addView(overlay);
        View actions = overlay.findViewById(R.id.capture_actions);
        actions.addOnLayoutChangeListener((view, left, top, right, bottom,
                oldLeft, oldTop, oldRight, oldBottom) -> monster.setBottomOverlayHeight(bottom - top));
        navigation = overlay.findViewById(R.id.mode_navigation);
        ShellNavigation.bindField(this, navigation, R.id.nav_capture);
        nextBar = overlay.findViewById(R.id.capture_next_bar);
        View next = overlay.findViewById(R.id.capture_next);
        next.setSelected(true);
        next.setOnClickListener(view -> ShellNavigationStart.home(this));
        View map = overlay.findViewById(R.id.capture_map);
        map.setVisibility(expedition ? View.VISIBLE : View.GONE);
        map.setOnClickListener(view -> ShellNavigationStart.home(this));
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        updateActions();
    }

    private void updateActions() {
        nextBar.setVisibility(nextAvailable ? View.VISIBLE : View.GONE);
        navigation.setVisibility(expedition || nextAvailable ? View.GONE : View.VISIBLE);
    }

    @Override protected void onResume() {
        super.onResume();
        feedback = new CaptureBoardFeedback(this);
        monster.setCaptureListener(this);
    }

    @Override protected void onPause() {
        monster.setCaptureListener(null);
        if (feedback != null) {
            feedback.close();
            feedback = null;
        }
        super.onPause();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putBoolean(STATE_NEXT, nextAvailable);
        super.onSaveInstanceState(state);
    }

    @Override public void onCapturePhase(MonsterView.CapturePhase phase, String speciesId) {
        if (feedback != null) feedback.onCapturePhase(phase, speciesId);
    }

    @Override public void onThrowResult(boolean caught) {
        if (feedback != null) feedback.onThrowResult(caught);
        if (caught && !nextAvailable) {
            nextAvailable = true;
            updateActions();
        }
    }
}
