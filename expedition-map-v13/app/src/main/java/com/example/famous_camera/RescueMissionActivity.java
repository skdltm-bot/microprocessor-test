package com.example.famous_camera;

import android.content.Context;
import android.content.Intent;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class RescueMissionActivity extends AppCompatActivity {
    private MissionDefinition mission;
    private RescueEngine game;
    private RescueSceneView scene;
    private RescueBoardController board;
    private boolean selected, buttonsReady, adcReady;
    private RescueBoardInputs inputs;
    private int inputEpoch;
    private String lastBoardStatus="", lastSegmentStatus="";
    private final Handler ui=new Handler(Looper.getMainLooper());
    private long lastTick, lastHud;
    private int lastSound;
    private boolean resultRecorded;
    private static final int PICK_MONSTER=41;
    private static final String EXTRA_EXPEDITION_SPECIES = "expedition_species";

    static Intent expeditionIntent(Context context, ExpeditionRegion region) {
        return new Intent(context, RescueMissionActivity.class)
                .putExtra("mission_id", region.missionId)
                .putExtra(EXTRA_EXPEDITION_SPECIES, region.speciesId);
    }

    private TextView text(int id) {return findViewById(id);}

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        try {mission=MissionDefinition.fromId(getIntent().getStringExtra("mission_id"));}
        catch(IllegalArgumentException e){finish();return;}
        try {game=saved==null?new RescueEngine(mission):(RescueEngine)saved.getSerializable("game");}
        catch(RuntimeException e){game=new RescueEngine(mission);}
        if(game==null)game=new RescueEngine(mission);
        if (saved != null) {
            selected = saved.getBoolean("selected");
            resultRecorded = saved.getBoolean("recorded");
        } else {
            selected = mission.speciesId.equals(getIntent().getStringExtra(EXTRA_EXPEDITION_SPECIES))
                    && MonsterRepository.count(this, mission.speciesId) > 0;
        }
        lastSound=game.event;
        setContentView(R.layout.activity_rescue_mission);
        ShellNavigation.header(this,mission.title,MissionDefinition.regionName(mission.region)+" · "+MonsterCatalog.name(mission.speciesId)+" 출동");
        ShellNavigation.bindField(this,findViewById(R.id.mode_navigation),R.id.nav_mission);
        findViewById(R.id.nav_mission).setOnClickListener(v->finish());
        text(R.id.mission_description).setText(mission.description);
        addScene();
        findViewById(R.id.choose_monster).setOnClickListener(v -> startActivityForResult(
                new Intent(this,CollectionActivity.class).putExtra("rescue_species",mission.speciesId),PICK_MONSTER));
        findViewById(R.id.go_capture).setOnClickListener(v -> ShellNavigationStart.capture(this));
        findViewById(R.id.start_mission).setOnClickListener(v -> {
            if(!selected || !buttonsReady || (mission.needsAdc && !adcReady) || MonsterRepository.count(this,mission.speciesId)<=0)return;
            if(game.phase==RescueEngine.Phase.PAUSED)game.resume();else game.start();
            lastTick=SystemClock.elapsedRealtime();
            render();
        });
        findViewById(R.id.reset_mission).setOnClickListener(v -> {
            int oldPower=game.power;game.pause();game=new RescueEngine(mission);game.setPower(oldPower);lastSound=0;resultRecorded=false;
            addScene();
            render();
        });
        render();
    }
    private void addScene(){
        FrameLayout frame=findViewById(R.id.rescue_scene);frame.removeAllViews();
        scene=new RescueSceneView(this,game);scene.setSelectionListener(this::render);frame.addView(scene);
    }
    /** The native interrupt device reports one press per event. No touch gameplay controls. */
    public void onBoardButton(String key,boolean pressed){
        if(Looper.myLooper()!=Looper.getMainLooper()){ui.post(()->onBoardButton(key,pressed));return;}
        if(pressed && game!=null){game.key(key);render();}
    }
    @Override public boolean dispatchKeyEvent(KeyEvent event){
        // During a mission consume duplicate Android DPAD events: the native reader is authoritative.
        int k=event.getKeyCode();
        if(game!=null && game.phase==RescueEngine.Phase.RUNNING && (k==KeyEvent.KEYCODE_DPAD_UP || k==KeyEvent.KEYCODE_DPAD_DOWN || k==KeyEvent.KEYCODE_DPAD_LEFT || k==KeyEvent.KEYCODE_DPAD_RIGHT || k==KeyEvent.KEYCODE_DPAD_CENTER))return true;
        return super.dispatchKeyEvent(event);
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==PICK_MONSTER && result==RESULT_OK && data!=null){
            selected=mission.speciesId.equals(data.getStringExtra("selected_species"))
                    && MonsterRepository.count(this,mission.speciesId)>0;
            render();
        }
    }
    private final Runnable loop=new Runnable(){public void run(){
        long now=SystemClock.elapsedRealtime();
        if(game.phase==RescueEngine.Phase.RUNNING){
            int oldEvent=game.event;game.tick((now-lastTick)/1000.0);
            if(scene!=null)scene.invalidate();
            if(board!=null)board.update(new RescueBoardState(game));
            if(now-lastHud>=200 || game.event!=oldEvent || game.phase!=RescueEngine.Phase.RUNNING)render();
        }
        else if(board!=null && !board.segmentStatus().equals(lastSegmentStatus)){lastSegmentStatus=board.segmentStatus();render();}
        lastTick=now;ui.postDelayed(this,50);
    }};
    private void updateText(int id,String value){TextView t=text(id);if(!value.contentEquals(t.getText()))t.setText(value);}
    private void render(){
        if(scene==null)return;lastHud=SystemClock.elapsedRealtime();
        if(game.phase==RescueEngine.Phase.WON && !resultRecorded){
            getSharedPreferences("rescue_results_v1",MODE_PRIVATE).edit()
                    .putInt(mission.id,getSharedPreferences("rescue_results_v1",MODE_PRIVATE).getInt(mission.id,0)+1).apply();
            resultRecorded=true;
        }
        int count=MonsterRepository.count(this,mission.speciesId);
        if(count==0)selected=false;
        boolean ready=game.phase==RescueEngine.Phase.READY;
        findViewById(R.id.rescue_header).setVisibility(ready?View.VISIBLE:View.GONE);
        updateText(R.id.monster_requirement,"도감 보유: "+MonsterCatalog.name(mission.speciesId)+" "+count+"마리"
                +(selected?" · 출동 선택 완료":" · 출동 몬스터를 선택하세요"));
        boolean showMonsterPicker = ready && (!selected || !getIntent().hasExtra(EXTRA_EXPEDITION_SPECIES));
        findViewById(R.id.choose_monster).setVisibility(showMonsterPicker ? View.VISIBLE : View.GONE);
        Button start=findViewById(R.id.start_mission);
        start.setVisibility(ready || game.phase==RescueEngine.Phase.PAUSED?View.VISIBLE:View.GONE);
        start.setText(game.phase==RescueEngine.Phase.PAUSED?"계속하기":"미션 시작");
        start.setEnabled(selected && count>0 && buttonsReady && (!mission.needsAdc || adcReady));
        findViewById(R.id.rescue_setup).setVisibility(ready?View.VISIBLE:View.GONE);
        findViewById(R.id.reset_mission).setVisibility(game.phase==RescueEngine.Phase.WON
                || game.phase==RescueEngine.Phase.LOST?View.VISIBLE:View.GONE);
        updateText(R.id.target_text,game.objective());
        updateText(R.id.power_value,game.instrument());
        ProgressBar timer = findViewById(R.id.mission_timer);
        timer.setProgress((int) Math.ceil(100 * game.seconds / mission.seconds));
        updateText(R.id.resource_text,"남은 시간 "+(int)Math.ceil(game.seconds)+"초"+
                (game.kind==MissionDefinition.Kind.WATER_LEVEL || game.kind==MissionDefinition.Kind.FOREST_SEARCH?"":" · 남은 "+mission.resourceLabel+" "+(int)game.resource+"%"));
        updateText(R.id.result_text,game.message);
        RescueBoardState s=new RescueBoardState(game);
        if(board!=null){
            board.update(s);
            String status=board.status();
            if(!status.equals(lastBoardStatus)){android.util.Log.i("RescueBoard",status);lastBoardStatus=status;}
        }
        updateText(R.id.input_hint,(!buttonsReady?"보드 버튼 연결 확인 중":mission.needsAdc&&!adcReady?"초록 손잡이 연결 확인 중":mission.controls)
                );
        scene.invalidate();
    }
    @Override protected void onResume(){
        super.onResume();if(game==null)return;
        board=new RescueBoardController();
        buttonsReady=false;adcReady=false;
        final int generation=++inputEpoch;
        inputs=new RescueBoardInputs(this,new RescueBoardInputs.Listener(){
            public void key(String name){ui.post(()->{
                if(generation!=inputEpoch)return;
                String key="Center".equals(name)?"CE":"Up".equals(name)?"UP":"Down".equals(name)?"DN":"Left".equals(name)?"LT":"Right".equals(name)?"RT":"";
                game.key(key);
                render();
            });}
            public void power(int percent){ui.post(()->{
                if(generation!=inputEpoch)return;
                if(Math.abs(game.power-percent)>=2 || (game.power!=percent && (percent==0 || percent==100))){game.setPower(percent);render();}
            });}
            public void connected(boolean keys,boolean adc){ui.post(()->{
                if(generation!=inputEpoch)return;buttonsReady=keys;adcReady=adc;
                if(!keys || (mission.needsAdc&&!adc))game.pause();render();
                android.util.Log.i("RescueInput","buttons="+keys+" adc="+adc);
            });}
        });
        inputs.start();
        lastTick=SystemClock.elapsedRealtime();ui.post(loop);
    }
    @Override protected void onPause(){
        ++inputEpoch;
        if(inputs!=null){inputs.close();inputs=null;}
        ui.removeCallbacksAndMessages(null);
        if(game!=null)game.pause();
        if(board!=null){board.close();board=null;}
        super.onPause();
    }
    @Override protected void onSaveInstanceState(Bundle state){
        if(game!=null){game.pause();state.putSerializable("game",game);state.putBoolean("selected",selected);
            state.putBoolean("recorded",resultRecorded);}
        super.onSaveInstanceState(state);
    }
}
