package com.example.famous_camera;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.UUID;

public final class RescueMissionActivity extends AppCompatActivity {
    private final Handler ui = new Handler(Looper.getMainLooper());
    private MissionDefinition mission;
    private RescueEngine game;
    private MonsterRepository.Member member;
    private RescueSceneView scene;
    private RescueBoardController board;
    private RescueBoardInputs inputs;
    private String runId;
    private MonsterProgress.Reward reward;
    private boolean outcomeHandled, buttonsReady, adcReady;
    private int inputEpoch;
    private long lastTick, lastHud;

    static Intent intent(Context context, ExpeditionRegion region, MonsterRepository.Member member) {
        return new Intent(context, RescueMissionActivity.class)
                .putExtra("mission_id", region.missionId)
                .putExtra("species", member.species.id)
                .putExtra("individual", member.number);
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        String speciesId = getIntent().getStringExtra("species");
        try {
            mission = MissionDefinition.fromId(getIntent().getStringExtra("mission_id"));
            if (speciesId != null) member = MonsterRepository.member(this, speciesId,
                    getIntent().getIntExtra("individual", 0));
        } catch (IllegalArgumentException invalid) {
            finish();
            return;
        }
        if (member == null || !member.species.type.equals(MonsterCatalog.species(mission.speciesId).type)) {
            finish();
            return;
        }

        if (saved != null) {
            game = (RescueEngine) saved.getSerializable("game");
            runId = saved.getString("run");
            outcomeHandled = saved.getBoolean("outcome");
        }
        if (game == null || game.kind != mission.kind) {
            game = new RescueEngine(mission);
            runId = null;
            outcomeHandled = false;
        }
        if (runId == null) runId = UUID.randomUUID().toString();
        game.pause();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_rescue_mission);
        ShellNavigation.header(this, mission.title, member.name() + " · " + member.progress());
        text(R.id.mission_description).setText(mission.description);
        text(R.id.brief_controls).setText(mission.controls);
        text(R.id.brief_success).setText(mission.successCondition() + " · 제한 시간 " + mission.seconds + "초");

        scene = new RescueSceneView(this, game, member.species.sprite);
        scene.setSelectionListener(this::render);
        ((FrameLayout) findViewById(R.id.rescue_scene)).addView(scene);
        findViewById(R.id.mission_next).setOnClickListener(view -> finish());
        findViewById(R.id.start_mission).setOnClickListener(view -> {
            if (!controlsReady() || game.phase != RescueEngine.Phase.READY) return;
            game.start();
            lastTick = SystemClock.elapsedRealtime();
            render();
        });
        render();
    }

    private TextView text(int id) { return findViewById(id); }

    private boolean controlsReady() { return buttonsReady && (!mission.needsAdc || adcReady); }

    private final Runnable loop = new Runnable() {
        @Override public void run() {
            long now = SystemClock.elapsedRealtime();
            if (game.phase == RescueEngine.Phase.RUNNING) {
                int oldEvent = game.event;
                game.tick((now - lastTick) / 1000.0);
                scene.invalidate();
                if (now - lastHud >= 200 || game.event != oldEvent || game.phase != RescueEngine.Phase.RUNNING) {
                    render();
                } else if (board != null) {
                    board.update(new RescueBoardState(game));
                }
            }
            lastTick = now;
            ui.postDelayed(this, 50);
        }
    };

    private void render() {
        lastHud = SystemClock.elapsedRealtime();
        boolean ready = game.phase == RescueEngine.Phase.READY;
        boolean won = game.phase == RescueEngine.Phase.WON;
        boolean lost = game.phase == RescueEngine.Phase.LOST;
        if (won && reward == null) {
            reward = MonsterRepository.awardMission(this, member, runId);
            text(R.id.shell_subtitle).setText(member.name() + " · 미션 성공");
        }
        boolean leveledUp = won && reward.leveledUp();
        findViewById(R.id.rescue_setup).setVisibility(ready ? View.VISIBLE : View.GONE);
        findViewById(R.id.rescue_game).setVisibility(ready || leveledUp ? View.GONE : View.VISIBLE);
        findViewById(R.id.mission_level_up).setVisibility(leveledUp ? View.VISIBLE : View.GONE);
        findViewById(R.id.mission_next).setVisibility(won || lost ? View.VISIBLE : View.GONE);
        if (leveledUp) renderLevelUp();
        ((Button) findViewById(R.id.start_mission)).setEnabled(controlsReady());
        String inputStatus = !buttonsReady ? "보드 방향 버튼과 CE 버튼 연결 확인 중"
                : mission.needsAdc && !adcReady ? "초록 손잡이 연결 확인 중" : "";
        text(R.id.brief_status).setText(inputStatus);
        text(R.id.brief_status).setVisibility(inputStatus.isEmpty() ? View.GONE : View.VISIBLE);

        if (board != null) {
            board.update(new RescueBoardState(game), !won && !lost);
            if (!outcomeHandled && (won || lost)) {
                outcomeHandled = true;
                if (lost) board.playMissionResult("FAIL");
                else if (reward.firstAward) board.playMissionResult(leveledUp ? "LEVEL_UP" : "SUCCESS");
            }
        }

        text(R.id.target_text).setText(game.objective());
        text(R.id.power_value).setText(game.instrument());
        text(R.id.resource_text).setText("남은 시간 " + (int) Math.ceil(game.seconds) + "초"
                + (!mission.needsAdc || game.kind == MissionDefinition.Kind.WATER_LEVEL
                ? "" : " · 남은 " + mission.resourceLabel + " " + (int) game.resource + "%"));
        ProgressBar timer = findViewById(R.id.mission_timer);
        timer.setProgress((int) Math.ceil(100 * game.seconds / mission.seconds));
        text(R.id.result_text).setText(inputStatus.isEmpty() || won || lost ? game.message : inputStatus);
        TextView rewards = text(R.id.mission_reward);
        rewards.setVisibility(won && !leveledUp ? View.VISIBLE : View.GONE);
        if (won && !leveledUp) {
            int level = MonsterProgress.level(reward.after);
            rewards.setText(member.name() + " · 경험치 +" + (reward.after - reward.before)
                    + "\n" + "Lv. " + level
                    + " · " + MonsterProgress.xpInLevel(reward.after) + " / " + MonsterProgress.LEVEL_XP);
        }
        scene.invalidate();
    }

    private void renderLevelUp() {
        ((ImageView) findViewById(R.id.level_up_portrait)).setImageResource(member.species.sprite);
        text(R.id.level_up_name).setText(member.name());
        text(R.id.level_up_transition).setText(getString(R.string.mission_level_up_transition,
                MonsterProgress.level(reward.before), MonsterProgress.level(reward.after)));
        text(R.id.level_up_xp).setText(getString(R.string.mission_level_up_xp,
                reward.after - reward.before, MonsterProgress.xpInLevel(reward.after), MonsterProgress.LEVEL_XP));
    }

    /** The native interrupt device reports one press per event. */
    public void onBoardButton(String key, boolean pressed) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            ui.post(() -> onBoardButton(key, pressed));
        } else if (pressed && game != null && controlsReady()) {
            game.key(key);
            render();
        }
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        int key = event.getKeyCode();
        if (game != null && game.phase == RescueEngine.Phase.RUNNING
                && key >= KeyEvent.KEYCODE_DPAD_UP && key <= KeyEvent.KEYCODE_DPAD_CENTER) return true;
        return super.dispatchKeyEvent(event);
    }

    @Override protected void onResume() {
        super.onResume();
        if (scene == null) return;
        board = new RescueBoardController();
        buttonsReady = adcReady = false;
        final int generation = ++inputEpoch;
        inputs = new RescueBoardInputs(this, new RescueBoardInputs.Listener() {
            @Override public void key(String name) {
                ui.post(() -> {
                    if (generation != inputEpoch) return;
                    switch (name) {
                        case "Center": onBoardButton("CE", true); break;
                        case "Up": onBoardButton("UP", true); break;
                        case "Down": onBoardButton("DN", true); break;
                        case "Left": onBoardButton("LT", true); break;
                        case "Right": onBoardButton("RT", true); break;
                        default: break;
                    }
                });
            }

            @Override public void power(int percent) {
                ui.post(() -> {
                    if (generation != inputEpoch) return;
                    if (Math.abs(game.power - percent) >= 2 || game.power != percent && (percent == 0 || percent == 100)) {
                        game.setPower(percent);
                        render();
                    }
                });
            }

            @Override public void connected(boolean keys, boolean adc) {
                ui.post(() -> {
                    if (generation != inputEpoch) return;
                    buttonsReady = keys;
                    adcReady = adc;
                    if (controlsReady() && game.phase == RescueEngine.Phase.PAUSED) {
                        game.resume();
                        lastTick = SystemClock.elapsedRealtime();
                    } else if (!controlsReady()) game.pause();
                    render();
                });
            }
        });
        inputs.start();
        lastTick = SystemClock.elapsedRealtime();
        render();
        ui.post(loop);
    }

    @Override protected void onPause() {
        ++inputEpoch;
        if (inputs != null) { inputs.close(); inputs = null; }
        ui.removeCallbacksAndMessages(null);
        if (game != null) game.pause();
        if (board != null) { board.close(); board = null; }
        super.onPause();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        if (game != null) state.putSerializable("game", game);
        state.putString("run", runId);
        state.putBoolean("outcome", outcomeHandled);
        super.onSaveInstanceState(state);
    }
}
