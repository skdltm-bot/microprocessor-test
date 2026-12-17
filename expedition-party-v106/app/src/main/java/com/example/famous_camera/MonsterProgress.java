package com.example.famous_camera;

/** Progress belongs to an individual and starts at level 1. */
final class MonsterProgress {
    static final int MISSION_XP = 40;
    static final int LEVEL_XP = 100;

    private MonsterProgress() {}

    static int level(int xp) { return 1 + xp / LEVEL_XP; }
    static int xpInLevel(int xp) { return xp % LEVEL_XP; }
    static int afterWin(int xp) { return (int) Math.min(Integer.MAX_VALUE, (long) xp + MISSION_XP); }

    static final class Reward {
        final int before, after;
        final boolean firstAward;

        Reward(int before, boolean firstAward) {
            this.before = before;
            this.after = afterWin(before);
            this.firstAward = firstAward;
        }

        boolean leveledUp() { return level(after) > level(before); }
    }
}
