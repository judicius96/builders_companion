package com.builderscompanion.dyedwaters.compat.jei;

import com.builderscompanion.dyedwaters.recipes.DyedWaterRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

public class DyedWaterDisplayRecipe {

    private final DyedWaterRecipes.RecipeVariant variant;
    private final List<ItemStack> itemInputs;    // dyes, clay, glow ink, charcoal, plain water bucket
    private final List<FluidStack> fluidInputs;  // colored water as inputs
    private final List<FluidStack> fluidOutputs; // colored water as outputs

    public DyedWaterDisplayRecipe(
            DyedWaterRecipes.RecipeVariant variant,
            List<ItemStack> itemInputs,
            List<FluidStack> fluidInputs,
            List<FluidStack> fluidOutputs) {
        this.variant = variant;
        this.itemInputs = itemInputs;
        this.fluidInputs = fluidInputs;
        this.fluidOutputs = fluidOutputs;
    }

    public DyedWaterRecipes.RecipeVariant getVariant() { return variant; }
    public List<ItemStack> getItemInputs() { return itemInputs; }
    public List<FluidStack> getFluidInputs() { return fluidInputs; }
    public List<FluidStack> getFluidOutputs() { return fluidOutputs; }
}