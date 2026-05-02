package com.builderscompanion.core.compat;

import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsRegistry;
import de.leximon.fluidlogged.mixin.extensions.LevelExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;

public class FluidloggedHandler {

    public static boolean placeFluid(Level level, BlockPos pos, int typeId) {
        FluidState fluidState = TintedLiquidsRegistry.STILL_FLUIDS[typeId].defaultFluidState();
        return ((LevelExtension) level).setFluid(pos, fluidState, 3);
    }
}