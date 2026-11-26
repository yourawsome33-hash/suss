package com.animefight.common.combat;

import com.animefight.AnimeFight;
import com.animefight.common.capability.CombatData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Watches vanilla combat on the server and turns it into Anime Fight events.
 * Listens at LOWEST priority so other mods have had their say (and cancelled hits are skipped).
 */
@Mod.EventBusSubscriber(modid = AnimeFight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CombatDetector {
    private CombatDetector() {}

    /** Last melee hit per victim, so the knockback that follows can be tied to its attacker. */
    private record PendingHit(LivingEntity attacker, long tick) {}
    private static final Map<LivingEntity, PendingHit> PENDING_HITS = new WeakHashMap<>();

    // 1. Player starts a swing: remember charge before vanilla resets it.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        CombatData data = CombatData.get(player);
        if (data != null) {
            data.startSwing(event.getTarget().getId(), player.getAttackStrengthScale(0.5f), player.level().getGameTime());
        }
    }

    // 2. Vanilla decides crit or not.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCrit(CriticalHitEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        Event.Result result = event.getResult();
        boolean crit = result == Event.Result.ALLOW || (result == Event.Result.DEFAULT && event.isVanillaCritical());
        CombatData data = CombatData.get(player);
        if (data != null) data.setSwingCrit(crit);
    }

    // 3. Damage goes through: HitLanded, maybe Clash.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) return;
        DamageSource source = event.getSource();
        if (!isMelee(source) || !(source.getEntity() instanceof LivingEntity attacker) || attacker == victim) return;

        long now = victim.level().getGameTime();
        float damage = event.getAmount();
        boolean critical = false;
        boolean heavy;

        if (attacker instanceof Player player) {
            CombatData data = CombatData.get(player);
            boolean mainTarget = data != null && data.isSwingAt(victim.getId(), now);
            critical = mainTarget && data.isSwingCrit();
            heavy = mainTarget && data.getSwingCharge() >= CombatTuning.HEAVY_MIN_CHARGE
                    && (critical || damage >= CombatTuning.HEAVY_MIN_DAMAGE);
        } else {
            heavy = damage >= CombatTuning.HEAVY_MIN_DAMAGE;
        }

        CombatEvents.hitLanded(attacker, victim, damage, heavy, critical);
        checkClash(attacker, victim, now);
        PENDING_HITS.put(victim, new PendingHit(attacker, now));
    }

    // 4. Shield block right after raising it: ParryLanded.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onShieldBlock(ShieldBlockEvent event) {
        LivingEntity defender = event.getEntity();
        if (defender.level().isClientSide) return;
        if (!(event.getDamageSource().getEntity() instanceof LivingEntity attacker)) return;
        if (defender.getTicksUsingItem() > CombatTuning.PARRY_WINDOW_TICKS) return;
        CombatEvents.parryLanded(defender, attacker, event.getBlockedDamage());
    }

    // 5. Strong knockback right after a hit: Launch.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onKnockback(LivingKnockBackEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) return;
        PendingHit hit = PENDING_HITS.get(victim);
        if (hit == null || hit.tick() != victim.level().getGameTime()) return;
        if (event.getStrength() < CombatTuning.LAUNCH_MIN_KNOCKBACK) return;
        PENDING_HITS.remove(victim);
        CombatEvents.launch(hit.attacker(), victim, event.getStrength());
    }

    private static boolean isMelee(DamageSource source) {
        return source.is(DamageTypes.PLAYER_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO);
    }

    /** attacker just hit victim. If victim hit attacker a moment ago, that is a clash. */
    private static void checkClash(LivingEntity attacker, LivingEntity victim, long now) {
        CombatData attackerData = attacker instanceof Player p ? CombatData.get(p) : null;
        CombatData victimData = victim instanceof Player p ? CombatData.get(p) : null;
        int window = CombatTuning.CLASH_WINDOW_TICKS;

        boolean clash = (attackerData != null && attackerData.hurtRecentlyBy(victim.getId(), now, window))
                || (victimData != null && victimData.hitRecently(attacker.getId(), now, window));

        if (clash) {
            // victim struck first, attacker answered
            CombatEvents.clash(victim, attacker);
            if (attackerData != null) attackerData.clearTrade();
            if (victimData != null) victimData.clearTrade();
        } else {
            if (attackerData != null) attackerData.recordHit(victim.getId(), now);
            if (victimData != null) victimData.recordHurt(attacker.getId(), now);
        }
    }
}
