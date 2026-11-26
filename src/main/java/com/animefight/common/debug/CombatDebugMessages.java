package com.animefight.common.debug;

import com.animefight.AnimeFight;
import com.animefight.common.capability.CombatData;
import com.animefight.common.combat.event.CombatEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Prints combat events in chat for players who turned on /animefight debug. Server side. */
@Mod.EventBusSubscriber(modid = AnimeFight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CombatDebugMessages {
    private CombatDebugMessages() {}

    @SubscribeEvent
    public static void onHit(CombatEvent.HitLanded e) {
        String kind = e.isHeavy() ? "HEAVY HIT" : "Hit";
        String crit = e.isCritical() ? " (crit)" : "";
        send(e, ChatFormatting.RED, String.format("%s%s: %s -> %s, %.1f dmg",
                kind, crit, name(e.getAttacker()), name(e.getVictim()), e.getDamage()));
    }

    @SubscribeEvent
    public static void onParry(CombatEvent.ParryLanded e) {
        send(e, ChatFormatting.AQUA, String.format("PARRY: %s parried %s, %.1f blocked",
                name(e.getDefender()), name(e.getAttacker()), e.getBlockedDamage()));
    }

    @SubscribeEvent
    public static void onClash(CombatEvent.Clash e) {
        send(e, ChatFormatting.GOLD, String.format("CLASH: %s <-> %s", name(e.getFirst()), name(e.getSecond())));
    }

    @SubscribeEvent
    public static void onLaunch(CombatEvent.Launch e) {
        send(e, ChatFormatting.LIGHT_PURPLE, String.format("LAUNCH: %s sent %s flying, strength %.2f",
                name(e.getAttacker()), name(e.getVictim()), e.getStrength()));
    }

    private static void send(CombatEvent event, ChatFormatting color, String text) {
        Component msg = Component.literal("[AF] ").withStyle(ChatFormatting.DARK_GRAY)
                .append(Component.literal(text).withStyle(color));
        for (LivingEntity entity : event.getParticipants()) {
            if (entity instanceof ServerPlayer player) {
                CombatData data = CombatData.get(player);
                if (data != null && data.isDebug()) player.sendSystemMessage(msg);
            }
        }
    }

    private static String name(LivingEntity entity) {
        return entity.getName().getString();
    }
}
