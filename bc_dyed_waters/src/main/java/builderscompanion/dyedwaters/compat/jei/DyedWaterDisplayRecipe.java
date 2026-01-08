package com.builderscompanion.dyedwaters.compat.jei;

import com.builderscompanion.dyedwaters.recipe.DyedWaterRecipes;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Display recipe for JEI - shows cycling dyed water recipes
 */
public class DyedWaterDisplayRecipe {

    private final DyedWaterRecipes.RecipeVariant variant;
    private final List<ItemStack> inputs;
    private final List<ItemStack> outputs;

    public DyedWaterDisplayRecipe(
            DyedWaterRecipes.RecipeVariant variant,
            List<ItemStack> inputs,
            List<ItemStack> outputs) {
        this.variant = variant;
        this.inputs = inputs;
        this.outputs = outputs;
    }

    public DyedWaterRecipes.RecipeVariant getVariant() {
        return variant;
    }

    public List<ItemStack> getInputs() {
        return inputs;
    }

    public List<ItemStack> getOutputs() {
        return outputs;
    }
}