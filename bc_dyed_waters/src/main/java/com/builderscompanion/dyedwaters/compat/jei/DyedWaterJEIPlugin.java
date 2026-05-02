package com.builderscompanion.dyedwaters.compat.jei;

import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsItems;
import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsRegistry;
import com.builderscompanion.dyedwaters.recipes.DyedWaterRecipes;
import com.builderscompanion.dyedwaters.registry.DyedColorRegistry;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@JeiPlugin
public class DyedWaterJEIPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation("dyed_waters", "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new com.builderscompanion.dyedwaters.compat.jei.DyedWaterCraftingCategory(registration.getJeiHelpers().getGuiHelper()),
                new com.builderscompanion.dyedwaters.compat.jei.DyedWaterTransformationCategory(registration.getJeiHelpers().getGuiHelper())
        );
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.useNbtForSubtypes(TintedLiquidsItems.TINTED_WATER_BUCKET.get());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // Crafting category: one recipe per color
        List<com.builderscompanion.dyedwaters.compat.jei.DyedWaterCraftingRecipe> craftingRecipes = new ArrayList<>();
        Set<Integer> processedColors = new HashSet<>();

        for (DyedColorRegistry.ColorEntry entry : DyedColorRegistry.getUniqueColors()) {
            if (!"dyed".equals(entry.category)) continue;
            if (!processedColors.add(entry.rgb)) continue;

            ItemStack dye = findDyeForColor(entry.rgb);
            if (dye.isEmpty()) continue;

            craftingRecipes.add(new com.builderscompanion.dyedwaters.compat.jei.DyedWaterCraftingRecipe(dye, createFluidStack(entry.typeId)));
        }

        registration.addRecipes(com.builderscompanion.dyedwaters.compat.jei.DyedWaterCraftingCategory.TYPE, craftingRecipes);

        // Transformation category: one recipe per color per variant
        List<com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe> transformationRecipes = new ArrayList<>();

        Set<Integer> processedTransformColors = new HashSet<>();
        for (DyedColorRegistry.ColorEntry entry : DyedColorRegistry.getUniqueColors()) {
            if (!"dyed".equals(entry.category)) continue;
            if (!processedTransformColors.add(entry.rgb)) continue;

            ItemStack dye = findDyeForColor(entry.rgb);

            // INFUSED_SKIP: water + dye + dye + clay → infused
            if (!dye.isEmpty()) {
                transformationRecipes.add(new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(
                        DyedWaterRecipes.RecipeVariant.INFUSED_SKIP,
                        List.of(dye),
                        List.of(),
                        List.of(createFluidStack(entry.typeId + 1))
                ));
            }

            // INFUSED_UPGRADE: base + dye + clay → infused
            if (!dye.isEmpty()) {
                transformationRecipes.add(new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(
                        DyedWaterRecipes.RecipeVariant.INFUSED_UPGRADE,
                        List.of(dye),
                        List.of(createFluidStack(entry.typeId)),
                        List.of(createFluidStack(entry.typeId + 1))
                ));
            }

            // RADIANT: base + glow ink + glow ink → radiant
            transformationRecipes.add(new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(
                    DyedWaterRecipes.RecipeVariant.RADIANT,
                    List.of(),
                    List.of(createFluidStack(entry.typeId)),
                    List.of(createFluidStack(entry.typeId + 2))
            ));

            // INFUSED_RADIANT_FROM_RADIANT: radiant + glow ink + shroomlight → infused radiant
            transformationRecipes.add(new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(
                    DyedWaterRecipes.RecipeVariant.INFUSED_RADIANT_FROM_RADIANT,
                    List.of(),
                    List.of(createFluidStack(entry.typeId + 2)),
                    List.of(createFluidStack(entry.typeId + 3))
            ));

            // INFUSED_RADIANT_SKIP: base + glow ink + glow ink + shroomlight → infused radiant
            transformationRecipes.add(new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(
                    DyedWaterRecipes.RecipeVariant.INFUSED_RADIANT_SKIP,
                    List.of(),
                    List.of(createFluidStack(entry.typeId)),
                    List.of(createFluidStack(entry.typeId + 3))
            ));

            // INFUSED_RADIANT_FROM_INFUSED: infused + glow ink + glow ink → infused radiant
            transformationRecipes.add(new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(
                    DyedWaterRecipes.RecipeVariant.INFUSED_RADIANT_FROM_INFUSED,
                    List.of(),
                    List.of(createFluidStack(entry.typeId + 1)),
                    List.of(createFluidStack(entry.typeId + 3))
            ));

            // REMOVE_DYE: base → plain water
            transformationRecipes.add(new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(
                    DyedWaterRecipes.RecipeVariant.REMOVE_DYE,
                    List.of(),
                    List.of(createFluidStack(entry.typeId)),
                    List.of()
            ));

            // REMOVE_DYE: infused → plain water
            transformationRecipes.add(new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(
                    DyedWaterRecipes.RecipeVariant.REMOVE_DYE,
                    List.of(),
                    List.of(createFluidStack(entry.typeId + 1)),
                    List.of()
            ));

            // REMOVE_GLOW: radiant → base
            transformationRecipes.add(new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(
                    DyedWaterRecipes.RecipeVariant.REMOVE_GLOW,
                    List.of(),
                    List.of(createFluidStack(entry.typeId + 2)),
                    List.of(createFluidStack(entry.typeId))
            ));

            // REMOVE_GLOW: infused radiant → infused
            transformationRecipes.add(new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(
                    DyedWaterRecipes.RecipeVariant.REMOVE_GLOW,
                    List.of(),
                    List.of(createFluidStack(entry.typeId + 3)),
                    List.of(createFluidStack(entry.typeId + 1))
            ));

            // REMOVE_BOTH: radiant → plain water
            transformationRecipes.add(new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(
                    DyedWaterRecipes.RecipeVariant.REMOVE_BOTH,
                    List.of(),
                    List.of(createFluidStack(entry.typeId + 2)),
                    List.of()
            ));

            // REMOVE_BOTH: infused radiant → plain water
            transformationRecipes.add(new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(
                    DyedWaterRecipes.RecipeVariant.REMOVE_BOTH,
                    List.of(),
                    List.of(createFluidStack(entry.typeId + 3)),
                    List.of()
            ));
        }

        registration.addRecipes(com.builderscompanion.dyedwaters.compat.jei.DyedWaterTransformationCategory.TYPE, transformationRecipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(Items.WATER_BUCKET), com.builderscompanion.dyedwaters.compat.jei.DyedWaterCraftingCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Items.BUCKET), com.builderscompanion.dyedwaters.compat.jei.DyedWaterCraftingCategory.TYPE);

        registration.addRecipeCatalyst(new ItemStack(Items.GLOW_INK_SAC), com.builderscompanion.dyedwaters.compat.jei.DyedWaterTransformationCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Items.INK_SAC), com.builderscompanion.dyedwaters.compat.jei.DyedWaterTransformationCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Items.CHARCOAL), com.builderscompanion.dyedwaters.compat.jei.DyedWaterTransformationCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Items.CLAY_BALL), com.builderscompanion.dyedwaters.compat.jei.DyedWaterTransformationCategory.TYPE);
    }

    // ===== Helpers =====

    private FluidStack createFluidStack(int typeId) {
        return new FluidStack(TintedLiquidsRegistry.STILL_FLUIDS[typeId], FluidType.BUCKET_VOLUME);
    }

    private ItemStack findDyeForColor(int rgb) {
        List<String> dyeNames = DyedColorRegistry.getDyesForColor(rgb);
        if (dyeNames.isEmpty()) return ItemStack.EMPTY;

        String primaryDyeName = dyeNames.get(0).toLowerCase().replace(" ", "_");

        for (Item item : ForgeRegistries.ITEMS) {
            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
            if (itemId != null && itemId.getPath().contains(primaryDyeName + "_dye")) {
                return new ItemStack(item);
            }
        }
        return ItemStack.EMPTY;
    }
}