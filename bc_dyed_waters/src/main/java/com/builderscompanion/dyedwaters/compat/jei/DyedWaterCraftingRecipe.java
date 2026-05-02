package com.builderscompanion.dyedwaters.compat.jei;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public class DyedWaterCraftingRecipe {

    private final ItemStack dye;
    private final FluidStack output;

    public DyedWaterCraftingRecipe(ItemStack dye, FluidStack output) {
        this.dye = dye;
        this.output = output;
    }

    public ItemStack getDye() { return dye; }
    public FluidStack getOutput() { return output; }
}