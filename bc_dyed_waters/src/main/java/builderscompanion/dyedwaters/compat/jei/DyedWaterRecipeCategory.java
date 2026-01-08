package com.builderscompanion.dyedwaters.compat.jei;

import com.builderscompanion.core.item.tintedliquids.TintedWaterBucketItem;
import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsItems;
import com.builderscompanion.dyedwaters.recipe.DyedWaterRecipes;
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

import java.util.ArrayList;
import java.util.List;

public class DyedWaterRecipeCategory implements IRecipeCategory<com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe> {

    public static final RecipeType<com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe> TYPE =
            RecipeType.create("dyed_waters", "dyed_water_crafting", com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe.class);

    private final Component title;
    private final IDrawable background;
    private final IDrawable icon;

    public DyedWaterRecipeCategory(IGuiHelper guiHelper) {
        this.title = Component.literal("Dyed Water Crafting");
        this.background = guiHelper.createBlankDrawable(140, 20);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(Items.WATER_BUCKET));
    }

    @Override
    public RecipeType<com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe recipe, IFocusGroup focuses) {
        System.out.println("=== setRecipe Debug ===");
        System.out.println("Recipe variant: " + recipe.getVariant());
        System.out.println("Focuses: " + focuses);
        System.out.println("Focuses class: " + focuses.getClass().getName());

        List<ItemStack> inputs = recipe.getInputs();

        switch (recipe.getVariant()) {
            case BASE_DYE:
                // Water + Dye + Dye
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                        .addItemStack(new ItemStack(Items.WATER_BUCKET));
                builder.addSlot(RecipeIngredientRole.INPUT, 20, 1)
                        .addItemStacks(inputs);
                builder.addSlot(RecipeIngredientRole.INPUT, 39, 1)
                        .addItemStacks(inputs);
                builder.addSlot(RecipeIngredientRole.OUTPUT, 95, 1)
                        .addItemStacks(recipe.getOutputs());
                break;

            case INFUSED_SKIP:
                // Water + Dye + Dye + Clay
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                        .addItemStack(new ItemStack(Items.WATER_BUCKET));
                builder.addSlot(RecipeIngredientRole.INPUT, 20, 1)
                        .addItemStacks(inputs);
                builder.addSlot(RecipeIngredientRole.INPUT, 39, 1)
                        .addItemStacks(inputs);
                builder.addSlot(RecipeIngredientRole.INPUT, 58, 1)
                        .addItemStack(new ItemStack(Items.CLAY_BALL));
                builder.addSlot(RecipeIngredientRole.OUTPUT, 115, 1)
                        .addItemStacks(recipe.getOutputs());
                break;

            case INFUSED_UPGRADE:
                // Dyed Bucket + Dye + Clay
                int halfSize = inputs.size() / 2;
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                        .addItemStacks(inputs.subList(0, halfSize));
                builder.addSlot(RecipeIngredientRole.INPUT, 20, 1)
                        .addItemStacks(inputs.subList(halfSize, inputs.size()));
                builder.addSlot(RecipeIngredientRole.INPUT, 39, 1)
                        .addItemStack(new ItemStack(Items.CLAY_BALL));
                builder.addSlot(RecipeIngredientRole.OUTPUT, 95, 1)
                        .addItemStacks(recipe.getOutputs());
                break;

            case RADIANT:
                // Dyed Bucket + Glow Ink + Glow Ink
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                        .addItemStacks(recipe.getInputs());
                builder.addSlot(RecipeIngredientRole.INPUT, 20, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 39, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                builder.addSlot(RecipeIngredientRole.OUTPUT, 95, 1)
                        .addItemStacks(recipe.getOutputs());
                break;

            case INFUSED_RADIANT_FROM_RADIANT:
                // Radiant Bucket + Glow Ink + Shroomlight
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                        .addItemStacks(inputs);
                builder.addSlot(RecipeIngredientRole.INPUT, 20, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 39, 1)
                        .addItemStack(new ItemStack(Items.SHROOMLIGHT));
                builder.addSlot(RecipeIngredientRole.OUTPUT, 95, 1)
                        .addItemStacks(recipe.getOutputs());
                break;

            case INFUSED_RADIANT_SKIP:
                // Dyed Bucket + Glow Ink + Glow Ink + Shroomlight
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                        .addItemStacks(inputs);
                builder.addSlot(RecipeIngredientRole.INPUT, 20, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 39, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 58, 1)
                        .addItemStack(new ItemStack(Items.SHROOMLIGHT));
                builder.addSlot(RecipeIngredientRole.OUTPUT, 115, 1)
                        .addItemStacks(recipe.getOutputs());
                break;

            case INFUSED_RADIANT_FROM_INFUSED:
                // Infused Bucket + Glow Ink + Glow Ink
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                        .addItemStacks(inputs);
                builder.addSlot(RecipeIngredientRole.INPUT, 20, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 39, 1)
                        .addItemStack(new ItemStack(Items.GLOW_INK_SAC));
                builder.addSlot(RecipeIngredientRole.OUTPUT, 85, 1)
                        .addItemStacks(recipe.getOutputs());
                break;

            case REMOVE_DYE:
                // Non-radiant Bucket + Charcoal + Charcoal
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                        .addItemStacks(inputs);
                builder.addSlot(RecipeIngredientRole.INPUT, 20, 1)
                        .addItemStack(new ItemStack(Items.CHARCOAL));
                builder.addSlot(RecipeIngredientRole.INPUT, 39, 1)
                        .addItemStack(new ItemStack(Items.CHARCOAL));
                builder.addSlot(RecipeIngredientRole.OUTPUT, 95, 1)
                        .addItemStacks(recipe.getOutputs());
                break;

            case REMOVE_GLOW:
                // Radiant Bucket + Ink Sac + Ink Sac
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                        .addItemStacks(inputs);
                builder.addSlot(RecipeIngredientRole.INPUT, 20, 1)
                        .addItemStack(new ItemStack(Items.INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 39, 1)
                        .addItemStack(new ItemStack(Items.INK_SAC));
                builder.addSlot(RecipeIngredientRole.OUTPUT, 95, 1)
                        .addItemStacks(recipe.getOutputs());
                break;

            case REMOVE_BOTH:
                // Radiant Bucket + Ink Sac + Ink Sac + Charcoal + Charcoal
                builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                        .addItemStacks(inputs);
                builder.addSlot(RecipeIngredientRole.INPUT, 20, 1)
                        .addItemStack(new ItemStack(Items.INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 39, 1)
                        .addItemStack(new ItemStack(Items.INK_SAC));
                builder.addSlot(RecipeIngredientRole.INPUT, 58, 1)
                        .addItemStack(new ItemStack(Items.CHARCOAL));
                builder.addSlot(RecipeIngredientRole.INPUT, 77, 1)
                        .addItemStack(new ItemStack(Items.CHARCOAL));
                builder.addSlot(RecipeIngredientRole.OUTPUT, 133, 1)
                        .addItemStacks(recipe.getOutputs());
                break;
        }
    }
}