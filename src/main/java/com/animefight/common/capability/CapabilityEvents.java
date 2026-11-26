package com.animefight.common.capability;

import com.animefight.AnimeFight;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Register, attach and carry over the player capability. */
public final class CapabilityEvents {
    private CapabilityEvents() {}

    @Mod.EventBusSubscriber(modid = AnimeFight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent
        public static void onRegister(RegisterCapabilitiesEvent event) {
            event.register(CombatData.class);
        }
    }

    @Mod.EventBusSubscriber(modid = AnimeFight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeBus {
        @SubscribeEvent
        public static void onAttach(AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof Player) {
                CombatDataProvider provider = new CombatDataProvider();
                event.addCapability(CombatDataProvider.ID, provider);
                event.addListener(provider::invalidate);
            }
        }

        @SubscribeEvent
        public static void onClone(PlayerEvent.Clone event) {
            Player original = event.getOriginal();
            original.reviveCaps();
            CombatData oldData = CombatData.get(original);
            CombatData newData = CombatData.get(event.getEntity());
            if (oldData != null && newData != null) {
                newData.copyFrom(oldData);
            }
            original.invalidateCaps();
        }
    }
}
