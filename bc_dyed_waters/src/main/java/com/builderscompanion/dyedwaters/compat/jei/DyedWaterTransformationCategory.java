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
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;

import java.util.List;

public class DyedWaterTransformationCategory implements IRecipeCategory<com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe> {

    public static final RecipeType<com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe> TYPE =
            RecipeType.create("dyed_waters", "dyed_water_transformation", com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe.class);

    private static final int FLUID_SLOT_WIDTH = 16;
    private static final int FLUID_SLOT_HEIGHT = 16;

    private final Component title;
    private final IDrawable background;
    private final IDrawable icon;

    public DyedWaterTransformationCategory(IGuiHelper guiHelper) {
        this.title = Component.literal("Dyed Water Transformation");
        this.background = guiHelper.createBlankDrawable(116, 54);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(Items.GLOW_INK_SAC));
    }

    @Override
    public RecipeType<com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe> getRecipeType() { return TYPE; }

    @Override
    public Component getTitle() { return title; }

    @Override
    public IDrawable getBackground() { return background; }

    @Override
    public IDrawable getIcon() { return icon; }

    private void addFluidSlot(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x, int y, List<FluidStack> stacks) {
        builder.addSlot(role, x, y)
                .addIngredients(ForgeTypes.FLUID_STACK, stacks)
                .setFluidRenderer(FluidType.BUCKET_VOLUME, false, FLUID_SLOT_WIDTH, FLUID_SLOT_HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe recipe, IFocusGroup focuses) {
        List<ItemStack> items = recipe.getItemInputs();
        List<FluidStack> fluidIn = recipe.getFluidInputs();
        List<FluidStack> fluidOut = recipe.getFluidOutputs();

        switch (recipe.getVariant()) {

            case INFUSED_SKIP:
                // Water + Dye + Dye + Clay → infused colored water
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                        .addItemStack(new ItemStack(Items.WATER_BUCKET));
                builder.addSlot(RecipeIngredientRole.INPUT, 19, 1)
                        .addItemStack(items.get(0));
                builder.addSlot(RecipeIngredientRole.INPUT, 37, 1)
                        .addItemStack(items.get(0));
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 19)
                        .addItemStack(new ItemStack(Items.CLAY_BALL));
                addFluidSlot(builder, RecipeIngredientRole.OUTPUT, 95, 19, fluidOut);
                break;

            case INFUSED_UPGRADE:
                // Dyed water + Dye + Clay → infused dyed water
                addFluidSlot(builder, RecipeIngredientRole.INPUT, 1, 1, fluidIn);
                builder.addSlot(RecipeIngredientRole.INPUT, 19, 1)
                        .addItemStacks(items);
                builder.addSlot(RecipeIngredientRole.INPUT, 37, 1)
                        .addItemStack(new ItemStack(Items.CLAY_BALL));
                addFluidSlot(builder, RecipeIngredientRole.OUTPUT, 95, 19, fluidOut);
                break;

            case RADIANT:
                // Dyed water + Glow Ink + Glow Ink → radiant water
                addFluidSlot(builder, RecipeIngredientRole.INPUT, 1, 1, fluidIn);
                builder.addSlot(RecipeIngredientRole.INPUT, 19, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 37, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                addFluidSlot(builder, RecipeIngredientRole.OUTPUT, 95, 19, fluidOut);
                break;

            case INFUSED_RADIANT_FROM_RADIANT:
                // Radiant water + Glow Ink + Shroomlight → infused radiant water
                addFluidSlot(builder, RecipeIngredientRole.INPUT, 1, 1, fluidIn);
                builder.addSlot(RecipeIngredientRole.INPUT, 19, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 37, 1)
                        .addItemStack(new ItemStack(Items.SHROOMLIGHT));
                addFluidSlot(builder, RecipeIngredientRole.OUTPUT, 95, 19, fluidOut);
                break;

            case INFUSED_RADIANT_SKIP:
                // Dyed water + Glow Ink + Glow Ink + Shroomlight → infused radiant water
                addFluidSlot(builder, RecipeIngredientRole.INPUT, 1, 1, fluidIn);
                builder.addSlot(RecipeIngredientRole.INPUT, 19, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 37, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 19)
                        .addItemStack(new ItemStack(Items.SHROOMLIGHT));
                addFluidSlot(builder, RecipeIngredientRole.OUTPUT, 95, 19, fluidOut);
                break;

            case INFUSED_RADIANT_FROM_INFUSED:
                // Infused water + Glow Ink + Glow Ink → infused radiant water
                addFluidSlot(builder, RecipeIngredientRole.INPUT, 1, 1, fluidIn);
                builder.addSlot(RecipeIngredientRole.INPUT, 19, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 37, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                addFluidSlot(builder, RecipeIngredientRole.OUTPUT, 95, 19, fluidOut);
                break;

            case REMOVE_DYE:
                // Non-radiant colored water + Charcoal + Charcoal → plain water bucket
                addFluidSlot(builder, RecipeIngredientRole.INPUT, 1, 1, fluidIn);
                builder.addSlot(RecipeIngredientRole.INPUT, 19, 1)
                        .addItemStack(new ItemStack(Items.CHARCOAL));
                builder.addSlot(RecipeIngredientRole.INPUT, 37, 1)
                        .addItemStack(new ItemStack(Items.CHARCOAL));
                builder.addSlot(RecipeIngredientRole.OUTPUT, 95, 19)
                        .addItemStack(new ItemStack(Items.WATER_BUCKET));
                break;

            case REMOVE_GLOW:
                // Radiant colored water + Ink Sac + Ink Sac → non-radiant version
                addFluidSlot(builder, RecipeIngredientRole.INPUT, 1, 1, fluidIn);
                builder.addSlot(RecipeIngredientRole.INPUT, 19, 1)
                        .addItemStack(new ItemStack(Items.INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 37, 1)
                        .addItemStack(new ItemStack(Items.INK_SAC));
                addFluidSlot(builder, RecipeIngredientRole.OUTPUT, 95, 19, fluidOut);
                break;

            case REMOVE_BOTH:
                // Radiant colored water + Ink Sac + Ink Sac + Charcoal + Charcoal → plain water bucket
                addFluidSlot(builder, RecipeIngredientRole.INPUT, 1, 1, fluidIn);
                builder.addSlot(RecipeIngredientRole.INPUT, 19, 1)
                        .addItemStack(new ItemStack(Items.INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 37, 1)
                        .addItemStack(new ItemStack(Items.INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 19)
                        .addItemStack(new ItemStack(Items.CHARCOAL));
                builder.addSlot(RecipeIngredientRole.INPUT, 19, 19)
                        .addItemStack(new ItemStack(Items.CHARCOAL));
                builder.addSlot(RecipeIngredientRole.OUTPUT, 95, 19)
                        .addItemStack(new ItemStack(Items.WATER_BUCKET));
                break;
        }
    }
}