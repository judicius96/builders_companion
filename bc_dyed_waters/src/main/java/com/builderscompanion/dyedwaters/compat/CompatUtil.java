package com.builderscompanion.dyedwaters.compat;

import net.minecraftforge.fml.ModList;

public class CompatUtil {

    public static boolean isJEILoaded() {
        return ModList.get().isLoaded("jei");
    }

    public static boolean isEMILoaded() {
        return ModList.get().isLoaded("emi");
    }
}