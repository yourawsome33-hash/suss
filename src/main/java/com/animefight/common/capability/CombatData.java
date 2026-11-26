package com.animefight.common.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import org.jetbrains.annotations.Nullable;

/**
 * Per-player combat data (Forge capability, players only).
 * Only "debug" is saved. The rest is short-lived server memory.
 */
public final class CombatData {
    public static final Capability<CombatData> CAP = CapabilityManager.get(new CapabilityToken<>() {});

    private static final int NONE = -1;

    // saved
    private boolean debug;

    // current swing (set in AttackEntityEvent, read in the hurt that follows)
    private int swingTargetId = NONE;
    private long swingTick = NONE;
    private float swingCharge;
    private boolean swingCrit;

    // last trade, for clash checks
    private int lastHitTargetId = NONE;
    private long lastHitTick = NONE;
    private int lastHurtById = NONE;
    private long lastHurtTick = NONE;

    @Nullable
    public static CombatData get(Player player) {
        return player.getCapability(CAP).resolve().orElse(null);
    }

    public boolean isDebug() { return debug; }
    public void setDebug(boolean debug) { this.debug = debug; }

    public void startSwing(int targetId, float charge, long tick) {
        swingTargetId = targetId;
        swingCharge = charge;
        swingTick = tick;
        swingCrit = false;
    }

    public void setSwingCrit(boolean crit) { swingCrit = crit; }

    /** True if this player's current swing (this tick) is aimed at that entity. */
    public boolean isSwingAt(int targetId, long tick) {
        return swingTick == tick && swingTargetId == targetId;
    }

    public float getSwingCharge() { return swingCharge; }
    public boolean isSwingCrit() { return swingCrit; }

    public void recordHit(int targetId, long tick) { lastHitTargetId = targetId; lastHitTick = tick; }
    public void recordHurt(int byId, long tick) { lastHurtById = byId; lastHurtTick = tick; }

    public boolean hitRecently(int targetId, long now, int window) {
        return lastHitTargetId == targetId && now - lastHitTick <= window;
    }

    public boolean hurtRecentlyBy(int byId, long now, int window) {
        return lastHurtById == byId && now - lastHurtTick <= window;
    }

    public void clearTrade() {
        lastHitTargetId = NONE;
        lastHurtById = NONE;
    }

    /** On respawn or dimension change: keep saved settings only. */
    public void copyFrom(CombatData other) { debug = other.debug; }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("debug", debug);
        return tag;
    }

    public void load(CompoundTag tag) {
        debug = tag.getBoolean("debug");
    }
}
