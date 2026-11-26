package com.animefight.compat;

import net.minecraftforge.fml.ModList;

/**
 * The only door to Epic Fight. Never import Epic Fight classes outside
 * this package, and only call into them after isLoaded() is true.
 */
public final class EpicFightCompat {
    public static final String MOD_ID = "epicfight";

    private EpicFightCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }
}
