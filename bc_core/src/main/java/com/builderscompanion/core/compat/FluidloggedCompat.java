package com.builderscompanion.core.compat;

import net.minecraftforge.fml.ModList;

public class FluidloggedCompat {

    private static final boolean LOADED = ModList.get().isLoaded("fluidlogged");

    public static boolean isLoaded() {
        return LOADED;
    }

    public static boolean placeFluid(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, int typeId) {
        return FluidloggedHandler.placeFluid(level, pos, typeId);
    }
}