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

/** Lets the player choose an owned monster before selecting a regional mission. */
public final class ExpeditionPartyActivity extends AppCompatActivity {
    private ExpeditionRegion region;
    private LinearLayout content;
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
        state.putString("species", speciesId);
        state.putInt("member", memberNumber);
        super.onSaveInstanceState(state);
    }

    @Override public void onBackPressed() {
        if (speciesId == null) {
            super.onBackPressed();
            return;
        }
        speciesId = null;
        render();
    }

    private void render() {
        content.removeAllViews();
        ScrollView scroll = findViewById(R.id.party_scroll);
        scroll.scrollTo(0, 0);
        String regionId = MissionDefinition.fromId(region.missionId).region;
        MonsterRepository.Member member = speciesId == null ? null : MonsterRepository.member(this, speciesId, memberNumber);
        if (member == null) {
            speciesId = null;
            ShellNavigation.header(this, MissionDefinition.regionName(regionId), "출동할 포켓몬을 먼저 고르세요");
            for (String id : MissionDefinition.idsForRegion(regionId)) {
                MissionDefinition mission = MissionDefinition.fromId(id);
                List<MonsterRepository.Member> party = MonsterRepository.party(
                        this, MonsterCatalog.species(mission.speciesId).type);
                for (MonsterRepository.Member owned : party) addMember(owned);
            }
            if (content.getChildCount() == 0) {
                content.addView(label("출동할 포켓몬을 먼저 포획하세요.", 17, false));
            }
            return;
        }
        renderMissionList(regionId, member);
    }

    private void renderMissionList(String regionId, MonsterRepository.Member member) {
        ShellNavigation.header(this, MissionDefinition.regionName(regionId), "구조 미션을 고르세요");
        content.addView(label(member.name() + " · " + member.progress(), 18, true));
        content.addView(label(member.species.description, 15, false));
        TextView change = label("포켓몬 다시 고르기", 16, true);
        change.setBackgroundResource(R.drawable.field_button);
        change.setPadding(dp(14), dp(10), dp(14), dp(10));
        change.setFocusable(true);
        change.setOnClickListener(view -> onBackPressed());
        LinearLayout.LayoutParams changeParams = new LinearLayout.LayoutParams(-1, -2);
        changeParams.bottomMargin = dp(10);
        content.addView(change, changeParams);
        for (String id : MissionDefinition.idsForRegion(regionId)) {
            MissionDefinition mission = MissionDefinition.fromId(id);
            String type = MonsterCatalog.species(mission.speciesId).type;
            boolean eligible = type.equals(member.species.type);
            TextView row = label(mission.title + "\n" + (eligible ? "출동 가능" : type + " 속성 포켓몬 필요"),
                    19, true);
            row.setBackgroundResource(R.drawable.field_button);
            row.setPadding(dp(14), dp(10), dp(14), dp(10));
            if (eligible) {
                row.setFocusable(true);
                row.setOnClickListener(view -> startActivity(RescueMissionActivity.intent(this, mission, member)));
            } else {
                row.setTextColor(0xFFA6BCD0);
            }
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
