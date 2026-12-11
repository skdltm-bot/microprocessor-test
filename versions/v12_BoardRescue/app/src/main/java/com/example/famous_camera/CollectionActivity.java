package com.example.famous_camera;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class CollectionActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_collection);
        ShellNavigation.header(this, "내 몬스터 도감", "함께할 친구들을 확인해요.");
        ShellNavigation.bind(this, findViewById(R.id.mode_navigation), R.id.nav_collection);
        findViewById(R.id.collection_capture).setOnClickListener(v ->
                ShellNavigationStart.capture(this));
        String required=getIntent().getStringExtra("rescue_species");
        if(required!=null){
            ShellNavigation.header(this,"출동 몬스터 선택","보유한 "+MonsterCatalog.name(required)+"를 눌러 데려가세요.");
            findViewById(R.id.mode_navigation).setVisibility(View.GONE);
            bindSelection(R.id.count_water,MonsterCatalog.WATER,required);
            bindSelection(R.id.count_fire,MonsterCatalog.FIRE,required);
            bindSelection(R.id.count_forest,MonsterCatalog.FOREST,required);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        String required=getIntent().getStringExtra("rescue_species");
        if(required!=null){
            bindSelection(R.id.count_water,MonsterCatalog.WATER,required);
            bindSelection(R.id.count_fire,MonsterCatalog.FIRE,required);
            bindSelection(R.id.count_forest,MonsterCatalog.FOREST,required);
        }
        update(R.id.count_water, MonsterCatalog.WATER);
        update(R.id.count_fire, MonsterCatalog.FIRE);
        update(R.id.count_forest, MonsterCatalog.FOREST);
        ((TextView)findViewById(R.id.collection_summary)).setText(
                "발견 " + MonsterRepository.discoveredCount(this) + " / 3종"
                + "   ·   총 " + MonsterRepository.totalCount(this) + "마리");
        findViewById(R.id.collection_empty).setVisibility(
                MonsterRepository.totalCount(this) == 0 ? View.VISIBLE : View.GONE);
    }

    private void update(int viewId, String speciesId) {
        int n = MonsterRepository.count(this, speciesId);
        ((TextView)findViewById(viewId)).setText(n == 0 ? "미발견 · 보유 0마리" : "보유 " + n + "마리");
    }

    private void bindSelection(int countId,String species,String required){
        View card=(View)findViewById(countId).getParent();
        boolean available=species.equals(required) && MonsterRepository.count(this,species)>0;
        card.setAlpha(available?1f:.45f);
        card.setContentDescription(MonsterCatalog.name(species)+(available?" 선택 가능":" 선택 불가"));
        card.setOnClickListener(v->{
            if(!species.equals(required) || MonsterRepository.count(this,species)<=0)return;
            setResult(RESULT_OK,new Intent().putExtra("selected_species",species));
            finish();
        });
    }
}

