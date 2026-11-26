package com.animefight.client;

import com.animefight.AnimeFight;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client-only entry. Forge only loads this class on the physical client
 * (value = Dist.CLIENT), so a dedicated server never sees it.
 * The presentation layer (hit stop, shake, FOV punch) will hang off here.
 */
@Mod.EventBusSubscriber(modid = AnimeFight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        AnimeFight.LOGGER.info("[{}] client setup done", AnimeFight.MOD_ID);
    }
}
