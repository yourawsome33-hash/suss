package com.animefight.common.combat.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Event;

import java.util.List;

/**
 * Base of all Anime Fight combat events.
 * Posted on MinecraftForge.EVENT_BUS, server side only, by {@link com.animefight.common.combat.CombatEvents}.
 * Listeners: subscribe to a subclass, e.g. {@code @SubscribeEvent void on(CombatEvent.HitLanded e)}.
 */
public class CombatEvent extends Event {
    private final List<LivingEntity> participants;

    protected CombatEvent(LivingEntity... participants) {
        this.participants = List.of(participants);
    }

    /** Everyone involved. Used to pick who gets told about it. */
    public List<LivingEntity> getParticipants() {
        return participants;
    }

    /** A melee hit went through. */
    public static class HitLanded extends CombatEvent {
        private final LivingEntity attacker;
        private final LivingEntity victim;
        private final float damage;
        private final boolean heavy;
        private final boolean critical;

        public HitLanded(LivingEntity attacker, LivingEntity victim, float damage, boolean heavy, boolean critical) {
            super(attacker, victim);
            this.attacker = attacker;
            this.victim = victim;
            this.damage = damage;
            this.heavy = heavy;
            this.critical = critical;
        }

        public LivingEntity getAttacker() { return attacker; }
        public LivingEntity getVictim() { return victim; }
        public float getDamage() { return damage; }
        /** Heavy hits drive the big effects (hit stop, shake). */
        public boolean isHeavy() { return heavy; }
        public boolean isCritical() { return critical; }
    }

    /** A shield block that started just in time. */
    public static class ParryLanded extends CombatEvent {
        private final LivingEntity defender;
        private final LivingEntity attacker;
        private final float blockedDamage;

        public ParryLanded(LivingEntity defender, LivingEntity attacker, float blockedDamage) {
            super(defender, attacker);
            this.defender = defender;
            this.attacker = attacker;
            this.blockedDamage = blockedDamage;
        }

        public LivingEntity getDefender() { return defender; }
        public LivingEntity getAttacker() { return attacker; }
        public float getBlockedDamage() { return blockedDamage; }
    }

    /** Two fighters traded hits inside a short window. */
    public static class Clash extends CombatEvent {
        private final LivingEntity first;
        private final LivingEntity second;

        /** @param first hit first; @param second hit back and closed the clash */
        public Clash(LivingEntity first, LivingEntity second) {
            super(first, second);
            this.first = first;
            this.second = second;
        }

        public LivingEntity getFirst() { return first; }
        public LivingEntity getSecond() { return second; }
    }

    /** A hit knocked the victim back hard. */
    public static class Launch extends CombatEvent {
        private final LivingEntity attacker;
        private final LivingEntity victim;
        private final float strength;

        public Launch(LivingEntity attacker, LivingEntity victim, float strength) {
            super(attacker, victim);
            this.attacker = attacker;
            this.victim = victim;
            this.strength = strength;
        }

        public LivingEntity getAttacker() { return attacker; }
        public LivingEntity getVictim() { return victim; }
        public float getStrength() { return strength; }
    }
}
