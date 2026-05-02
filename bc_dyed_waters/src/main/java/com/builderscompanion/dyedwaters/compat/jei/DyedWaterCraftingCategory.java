package com.builderscompanion.dyedwaters.compat.jei;

import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fluids.FluidType;

import java.util.List;

public class DyedWaterCraftingCategory implements IRecipeCategory<com.builderscompanion.dyedwaters.compat.jei.DyedWaterCraftingRecipe> {

    public static final RecipeType<com.builderscompanion.dyedwaters.compat.jei.DyedWaterCraftingRecipe> TYPE =
            RecipeType.create("dyed_waters", "dyed_water_crafting", com.builderscompanion.dyedwaters.compat.jei.DyedWaterCraftingRecipe.class);

    private final Component title;
    private final IDrawable background;
    private final IDrawable icon;

    public DyedWaterCraftingCategory(IGuiHelper guiHelper) {
        this.title = Component.literal("Dyed Water Crafting");
        this.background = guiHelper.createBlankDrawable(116, 54);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(Items.WATER_BUCKET));
    }

    @Override
    public RecipeType<com.builderscompanion.dyedwaters.compat.jei.DyedWaterCraftingRecipe> getRecipeType() { return TYPE; }

    @Override
    public Component getTitle() { return title; }

    @Override
    public IDrawable getBackground() { return background; }

    @Override
    public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, com.builderscompanion.dyedwaters.compat.jei.DyedWaterCraftingRecipe recipe, IFocusGroup focuses) {
        // Row 1: Water Bucket | Dye | Dye
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                .addItemStack(new ItemStack(Items.WATER_BUCKET));
        builder.addSlot(RecipeIngredientRole.INPUT, 19, 1)
                .addItemStack(recipe.getDye());
        builder.addSlot(RecipeIngredientRole.INPUT, 37, 1)
                .addItemStack(recipe.getDye());

        // Output: colored water fluid
        builder.addSlot(RecipeIngredientRole.OUTPUT, 95, 19)
                .addIngredients(ForgeTypes.FLUID_STACK, List.of(recipe.getOutput()))
                .setFluidRenderer(FluidType.BUCKET_VOLUME, false, 16, 16);
    }
}