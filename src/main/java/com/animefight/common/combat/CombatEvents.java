package com.animefight.common.combat;

import com.animefight.common.combat.event.CombatEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;

/** The one place that posts combat events. Server side only. */
public final class CombatEvents {
    private CombatEvents() {}

    public static void hitLanded(LivingEntity attacker, LivingEntity victim, float damage, boolean heavy, boolean critical) {
        MinecraftForge.EVENT_BUS.post(new CombatEvent.HitLanded(attacker, victim, damage, heavy, critical));
    }

    public static void parryLanded(LivingEntity defender, LivingEntity attacker, float blockedDamage) {
        MinecraftForge.EVENT_BUS.post(new CombatEvent.ParryLanded(defender, attacker, blockedDamage));
    }

    public static void clash(LivingEntity first, LivingEntity second) {
        MinecraftForge.EVENT_BUS.post(new CombatEvent.Clash(first, second));
    }

    public static void launch(LivingEntity attacker, LivingEntity victim, float strength) {
        MinecraftForge.EVENT_BUS.post(new CombatEvent.Launch(attacker, victim, strength));
    }
}
