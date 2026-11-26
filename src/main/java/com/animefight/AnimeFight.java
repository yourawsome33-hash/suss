package com.animefight;

import com.animefight.compat.EpicFightCompat;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Common entry point. Loads on both client and dedicated server.
 * Rule: nothing in here (or in common/) may touch net.minecraft.client.
 * Client-only wiring lives in {@link com.animefight.client.ClientSetup}.
 */
@Mod(AnimeFight.MOD_ID)
public final class AnimeFight {
    public static final String MOD_ID = "animefight";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AnimeFight(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("[{}] common setup done. Epic Fight loaded: {}", MOD_ID, EpicFightCompat.isLoaded());
    }
}
