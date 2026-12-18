package com.example.famous_camera;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class RegionalMissionNavigationTest {
    @Test public void selectPokemonBeforeOpeningEachRegionalMission() {
        Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        for (String id : new String[] {MonsterCatalog.WATER, MonsterCatalog.FIRE, MonsterCatalog.FOREST}) {
            MonsterRepository.recordCapture(context, "regional-menu-test-" + id, id);
        }
        for (ExpeditionRegion region : ExpeditionRegion.values()) {
            String regionId = MissionDefinition.fromId(region.missionId).region;
            try (ActivityScenario<ExpeditionPartyActivity> scenario =
                         ActivityScenario.launch(ExpeditionPartyActivity.intent(context, region))) {
                for (String id : MissionDefinition.idsForRegion(regionId)) {
                    MissionDefinition mission = MissionDefinition.fromId(id);
                    Instrumentation.ActivityMonitor monitor =
                            instrumentation.addMonitor(RescueMissionActivity.class.getName(), null, false);
                    try {
                        scenario.onActivity(party -> {
                            ViewGroup content = party.findViewById(R.id.party_content);
                            assertEquals(3, content.getChildCount());
                            assertNull(findText(content, mission.title + "\n출동 가능"));
                            String memberName = MonsterCatalog.name(mission.speciesId) + " #1";
                            View member = null;
                            for (int i = 0; i < content.getChildCount(); i++) {
                                View row = content.getChildAt(i);
                                if (row.getContentDescription() != null
                                        && row.getContentDescription().toString().startsWith(memberName + " ·")) {
                                    member = row;
                                    break;
                                }
                            }
                            assertNotNull("Expected an owned monster " + memberName, member);
                            member.performClick();
                            TextView start = findText(content, mission.title + "\n출동 가능");
                            assertNotNull(start);
                            for (String otherId : MissionDefinition.idsForRegion(regionId)) {
                                if (id.equals(otherId)) continue;
                                MissionDefinition other = MissionDefinition.fromId(otherId);
                                String type = MonsterCatalog.species(other.speciesId).type;
                                TextView unavailable = findText(content, other.title + "\n" + type + " 속성 포켓몬 필요");
                                assertNotNull(unavailable);
                                assertFalse(unavailable.isClickable());
                            }
                            start.performClick();
                        });
                        Activity opened = instrumentation.waitForMonitorWithTimeout(monitor, 5000);
                        assertNotNull("Could not open " + id, opened);
                        assertEquals(id, opened.getIntent().getStringExtra("mission_id"));
                        instrumentation.runOnMainSync(opened::finish);
                        instrumentation.waitForIdleSync();
                        scenario.onActivity(ExpeditionPartyActivity::onBackPressed);
                    } finally {
                        instrumentation.removeMonitor(monitor);
                    }
                }
            }
        }
    }

    private static TextView findText(View view, String wanted) {
        if (view instanceof TextView && wanted.contentEquals(((TextView)view).getText())) {
            return (TextView)view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup)view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView match = findText(group.getChildAt(i), wanted);
                if (match != null) return match;
            }
        }
        return null;
    }
}
