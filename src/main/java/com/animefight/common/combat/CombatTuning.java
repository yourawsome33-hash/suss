package com.animefight.common.combat;

/** Rules for what counts as heavy, parry, clash, launch. Moves to config later. */
public final class CombatTuning {
    private CombatTuning() {}

    /** Player attack charge needed for a heavy hit (1.0 = full cooldown bar). */
    public static final float HEAVY_MIN_CHARGE = 0.9f;
    /** Damage that makes a hit heavy (crits are heavy at any damage if charged). */
    public static final float HEAVY_MIN_DAMAGE = 8.0f;
    /** Shield is up after 5 ticks of use. Blocks up to this many ticks of use are parries. */
    public static final int PARRY_WINDOW_TICKS = 10;
    /** Hit back within this many ticks to clash. */
    public static final int CLASH_WINDOW_TICKS = 6;
    /** Knockback strength that counts as a launch. Sprint + Knockback I, or Knockback II. */
    public static final float LAUNCH_MIN_KNOCKBACK = 0.9f;
}
