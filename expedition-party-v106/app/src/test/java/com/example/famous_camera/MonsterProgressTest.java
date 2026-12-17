package com.example.famous_camera;

import org.junit.Test;
import static org.junit.Assert.*;

public class MonsterProgressTest {
    @Test public void threeClearsReachLevelTwoWithTwentyXpRemaining() {
        int xp = 0;
        for (int i = 0; i < 3; i++) xp = MonsterProgress.afterWin(xp);
        assertEquals(2, MonsterProgress.level(xp));
        assertEquals(20, MonsterProgress.xpInLevel(xp));
    }

    @Test public void rewardReceiptRetainsTheSameResultOnRestore() {
        MonsterProgress.Reward first = new MonsterProgress.Reward(80, true);
        MonsterProgress.Reward restored = new MonsterProgress.Reward(80, false);
        assertTrue(first.leveledUp());
        assertEquals(first.after, restored.after);
        assertFalse(restored.firstAward);
    }

    @Test public void xpCannotOverflow() {
        assertEquals(Integer.MAX_VALUE, MonsterProgress.afterWin(Integer.MAX_VALUE - 1));
    }
}
