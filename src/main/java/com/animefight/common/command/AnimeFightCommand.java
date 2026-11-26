package com.animefight.common.command;

import com.animefight.AnimeFight;
import com.animefight.common.capability.CombatData;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** /animefight debug  - toggle combat event messages in chat for yourself. */
@Mod.EventBusSubscriber(modid = AnimeFight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AnimeFightCommand {
    private AnimeFightCommand() {}

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("animefight")
                .then(Commands.literal("debug").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    CombatData data = CombatData.get(player);
                    if (data == null) return 0;
                    data.setDebug(!data.isDebug());
                    boolean on = data.isDebug();
                    ctx.getSource().sendSuccess(() -> Component.literal("Anime Fight debug: " + (on ? "ON" : "OFF")), false);
                    return 1;
                })));
    }
}
