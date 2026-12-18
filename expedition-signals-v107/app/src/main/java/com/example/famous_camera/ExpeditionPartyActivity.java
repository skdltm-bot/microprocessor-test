package com.example.famous_camera;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

/** Lets the player select a regional mission and an eligible owned monster. */
public final class ExpeditionPartyActivity extends AppCompatActivity {
    private ExpeditionRegion region;
    private LinearLayout content;
    private String missionId;
    private String speciesId;
    private int memberNumber;

    static Intent intent(Context context, ExpeditionRegion region) {
        return new Intent(context, ExpeditionPartyActivity.class).putExtra("region", region.name());
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        String name = getIntent().getStringExtra("region");
        if (name == null) { finish(); return; }
        region = ExpeditionRegion.valueOf(name);
        if (saved != null) {
            missionId = saved.getString("mission");
            speciesId = saved.getString("species");
            memberNumber = saved.getInt("member");
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_expedition_party);
        content = findViewById(R.id.party_content);
    }

    @Override protected void onResume() {
        super.onResume();
        if (content != null) render();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putString("mission", missionId);
        state.putString("species", speciesId);
        state.putInt("member", memberNumber);
        super.onSaveInstanceState(state);
    }

    @Override public void onBackPressed() {
        if (speciesId != null) {
            speciesId = null;
        } else if (missionId != null) {
            missionId = null;
        } else {
            super.onBackPressed();
            return;
        }
        render();
    }

    private void render() {
        content.removeAllViews();
        ScrollView scroll = findViewById(R.id.party_scroll);
        scroll.scrollTo(0, 0);
        if (missionId == null) {
            renderMissionList();
            return;
        }
        MissionDefinition mission = MissionDefinition.fromId(missionId);
        String type = MonsterCatalog.species(mission.speciesId).type;
        MonsterRepository.Member member = speciesId == null ? null : MonsterRepository.member(this, speciesId, memberNumber);
        if (member == null) {
            speciesId = null;
            List<MonsterRepository.Member> party = MonsterRepository.party(this, type);
            ShellNavigation.header(this, mission.title, type + " 속성 · 출동할 몬스터를 고르세요");
            for (MonsterRepository.Member owned : party) addMember(owned);
            if (party.isEmpty()) content.addView(label("이 미션에 출동할 " + type
                    + " 속성 몬스터를 먼저 포획하세요.", 17, false));
            return;
        }

        ShellNavigation.header(this, member.name(), type + " 속성 · 몬스터 정보");
        ImageView image = portrait(member);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(dp(138), dp(138));
        imageParams.gravity = Gravity.CENTER_HORIZONTAL;
        content.addView(image, imageParams);
        content.addView(label(member.progress(), 19, true));
        content.addView(label(member.species.description, 17, false));
        View start = getLayoutInflater().inflate(R.layout.party_mission_action, content, false);
        content.addView(start);
        start.setOnClickListener(view -> startActivity(RescueMissionActivity.intent(this, mission, member)));
    }

    private void renderMissionList() {
        String regionId = MissionDefinition.fromId(region.missionId).region;
        ShellNavigation.header(this, MissionDefinition.regionName(regionId), "구조 미션을 고르세요");
        for (String id : MissionDefinition.idsForRegion(regionId)) {
            MissionDefinition mission = MissionDefinition.fromId(id);
            String type = MonsterCatalog.species(mission.speciesId).type;
            TextView row = label(mission.title + "\n" + type + " 속성 출동", 19, true);
            row.setBackgroundResource(R.drawable.field_button);
            row.setPadding(dp(14), dp(10), dp(14), dp(10));
            row.setFocusable(true);
            row.setOnClickListener(view -> {
                missionId = id;
                render();
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.bottomMargin = dp(8);
            content.addView(row, params);
        }
    }

    private void addMember(MonsterRepository.Member member) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(8), dp(10), dp(8));
        row.setBackgroundResource(R.drawable.field_button);

        row.addView(portrait(member), new LinearLayout.LayoutParams(dp(56), dp(56)));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(dp(10), 0, 0, 0);
        labels.addView(label(member.name(), 18, true));
        labels.addView(label(member.progress(), 14, false));
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(10);
        content.addView(row, params);
        row.setFocusable(true);
        row.setContentDescription(member.name() + " · " + member.progress());
        row.setOnClickListener(view -> {
            speciesId = member.species.id;
            memberNumber = member.number;
            render();
        });
    }

    private ImageView portrait(MonsterRepository.Member member) {
        ImageView image = new ImageView(this);
        image.setImageResource(member.species.sprite);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return image;
    }

    private TextView label(String value, int size, boolean bold) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextSize(size);
        label.setTextColor(bold ? 0xFFF3FFF9 : 0xFFCCDBE9);
        if (bold) label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        label.setPadding(0, dp(4), 0, dp(4));
        return label;
    }

    private int dp(int size) { return Math.round(size * getResources().getDisplayMetrics().density); }
}
