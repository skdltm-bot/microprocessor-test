package com.example.famous_camera;

import org.junit.Test;

import java.util.EnumSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ExpeditionRegionTest {
    @Test public void unownedRegionOpensExploration() {
        assertNull(ExpeditionRegion.unlockedAt(.18f, .46f, EnumSet.noneOf(ExpeditionRegion.class)));
    }

    @Test public void coloredRiverUsesTheWaterMonsterAndWaterMission() {
        EnumSet<ExpeditionRegion> unlocked = EnumSet.of(ExpeditionRegion.WATER);
        ExpeditionRegion river = ExpeditionRegion.unlockedAt(.18f, .46f, unlocked);
        assertEquals(MonsterCatalog.WATER, river.speciesId);
        assertEquals(MissionDefinition.Kind.WATER_LEVEL, MissionDefinition.fromId(river.missionId).kind);
        assertEquals(river, ExpeditionRegion.unlockedAt(.447f, .832f, unlocked));
        assertNull(ExpeditionRegion.unlockedAt(.76f, .31f, unlocked));
    }

    @Test public void markersAndColoredRegionsUseTheSameMission() {
        EnumSet<ExpeditionRegion> unlocked = EnumSet.allOf(ExpeditionRegion.class);
        for (ExpeditionRegion region : unlocked) {
            assertEquals(region, ExpeditionRegion.unlockedAt(region.pinX, region.pinY, unlocked));
            assertEquals(region.speciesId, MissionDefinition.fromId(region.missionId).speciesId);
        }
    }

    @Test public void mapRoadRemainsAnExplorationEntryWithAllRegionsUnlocked() {
        EnumSet<ExpeditionRegion> unlocked = EnumSet.allOf(ExpeditionRegion.class);
        assertNull(ExpeditionRegion.unlockedAt(.46f, .45f, unlocked));
        assertNull(ExpeditionRegion.unlockedAt(1.1f, .2f, unlocked));
    }
}
