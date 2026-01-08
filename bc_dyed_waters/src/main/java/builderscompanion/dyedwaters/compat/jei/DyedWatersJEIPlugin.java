package com.builderscompanion.dyedwaters.compat.jei;

import com.builderscompanion.core.item.tintedliquids.TintedWaterBucketItem;
import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsItems;
import com.builderscompanion.dyedwaters.recipe.DyedWaterRecipes;
import com.builderscompanion.dyedwaters.registry.DyedColorRegistry;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@JeiPlugin
public class DyedWatersJEIPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation("dyed_waters", "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        // Register our custom category
        registration.addRecipeCategories(
                new com.builderscompanion.dyedwaters.compat.jei.DyedWaterRecipeCategory(registration.getJeiHelpers().getGuiHelper())
        );
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.useNbtForSubtypes(TintedLiquidsItems.TINTED_WATER_BUCKET.get());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        System.out.println("=== DyedWaters JEI Plugin - registerRecipes called ===");

        List<com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe> displayRecipes = new ArrayList<>();

        displayRecipes.add(createBaseDyeRecipe());
        displayRecipes.add(createInfusedSkipRecipe());
        displayRecipes.add(createInfusedUpgradeRecipe());
        displayRecipes.add(createRadiantRecipe());
        displayRecipes.add(createInfusedRadiantFromRadiantRecipe());
        displayRecipes.add(createInfusedRadiantSkipRecipe());
        displayRecipes.add(createInfusedRadiantFromInfusedRecipe());
        displayRecipes.add(createRemoveDyeRecipe());
        displayRecipes.add(createRemoveGlowRecipe());
        displayRecipes.add(createRemoveBothRecipe());

        System.out.println("Total display recipes to register: " + displayRecipes.size());

        registration.addRecipes(com.builderscompanion.dyedwaters.compat.jei.DyedWaterRecipeCategory.TYPE, displayRecipes);

        System.out.println("=== Registration complete ===");
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(
                new ItemStack(Items.WATER_BUCKET),
                com.builderscompanion.dyedwaters.compat.jei.DyedWaterRecipeCategory.TYPE
        );
    }

    private com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe createBaseDyeRecipe() {
        List<ItemStack> inputs = new ArrayList<>();
        List<ItemStack> outputs = new ArrayList<>();

        System.out.println("=== Creating Base Dye Recipe ===");

        // Get all unique RGB colors (only "dyed" category, which is base variants)
        Set<Integer> processedColors = new HashSet<>();

        for (DyedColorRegistry.ColorEntry entry : DyedColorRegistry.getUniqueColors()) {
            if (!"dyed".equals(entry.category)) continue;

            // Skip duplicates (we only want one entry per RGB)
            if (!processedColors.add(entry.rgb)) continue;

            System.out.println("Processing color: rgb=0x" + Integer.toHexString(entry.rgb) + " typeId=" + entry.typeId);

            // Get all dye IDs that have this color from DyedColorRegistry
            List<String> dyeNames = DyedColorRegistry.getDyesForColor(entry.rgb);
            if (dyeNames.isEmpty()) {
                System.out.println("  WARNING: No dye names found for RGB 0x" + Integer.toHexString(entry.rgb));
                continue;
            }

            // Use the first dye name (primary dye)
            String primaryDyeName = dyeNames.get(0).toLowerCase().replace(" ", "_");
            System.out.println("  Primary dye name: " + primaryDyeName);

            // Try to find the dye item in the registry
            ItemStack dyeStack = ItemStack.EMPTY;
            for (Item item : ForgeRegistries.ITEMS) {
                ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
                if (itemId != null && itemId.getPath().contains(primaryDyeName + "_dye")) {
                    dyeStack = new ItemStack(item);
                    System.out.println("  Found dye item: " + itemId);
                    break;
                }
            }

            if (dyeStack.isEmpty()) {
                System.out.println("  WARNING: Could not find dye item for: " + primaryDyeName);
                continue;
            }

            inputs.add(dyeStack);

            // Create output bucket
            ItemStack bucket = new ItemStack(TintedLiquidsItems.TINTED_WATER_BUCKET.get());
            TintedWaterBucketItem.setTypeId(bucket, entry.typeId);
            outputs.add(bucket);

            System.out.println("  Added to recipe!");
        }

        System.out.println("Total dyes in recipe: " + inputs.size());
        System.out.println("=== End Base Dye Recipe ===");

        return new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(DyedWaterRecipes.RecipeVariant.BASE_DYE, inputs, outputs);
    }

    private ItemStack getDyeForColor(int rgb) {
        // Find dye item that matches this RGB color
        for (var item : ForgeRegistries.ITEMS.getValues()) {
            if (item instanceof DyeItem) {
                String dyeId = ForgeRegistries.ITEMS.getKey(item).toString();
                Integer dyeRgb = DyedColorRegistry.getDyeColor(dyeId);
                if (dyeRgb != null && dyeRgb == rgb) {
                    return new ItemStack(item);
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe createInfusedSkipRecipe() {
        // water + 2 matching dyes + clay = infused colored water
        List<ItemStack> inputs = new ArrayList<>();
        List<ItemStack> outputs = new ArrayList<>();

        Set<Integer> processedColors = new HashSet<>();

        for (DyedColorRegistry.ColorEntry entry : DyedColorRegistry.getUniqueColors()) {
            if (!"dyed".equals(entry.category)) continue;
            if (!processedColors.add(entry.rgb)) continue;

            // Find matching dye item for this color
            List<String> dyeNames = DyedColorRegistry.getDyesForColor(entry.rgb);
            if (dyeNames.isEmpty()) continue;

            String primaryDyeName = dyeNames.get(0).toLowerCase().replace(" ", "_");
            ItemStack dyeStack = ItemStack.EMPTY;

            for (Item item : ForgeRegistries.ITEMS) {
                ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
                if (itemId != null && itemId.getPath().contains(primaryDyeName + "_dye")) {
                    dyeStack = new ItemStack(item);
                    break;
                }
            }

            if (dyeStack.isEmpty()) continue;

            inputs.add(dyeStack); // Dye cycles through all colors
            outputs.add(createBucketWithTypeId(entry.typeId + 1)); // Infused variant
        }

        return new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(DyedWaterRecipes.RecipeVariant.INFUSED_SKIP, inputs, outputs);
    }

    private com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe createInfusedUpgradeRecipe() {
        // dyed water + matching dye + clay = infused colored water
        List<ItemStack> buckets = new ArrayList<>();
        List<ItemStack> dyes = new ArrayList<>();
        List<ItemStack> outputs = new ArrayList<>();

        Set<Integer> processedColors = new HashSet<>();

        for (DyedColorRegistry.ColorEntry entry : DyedColorRegistry.getUniqueColors()) {
            if (!"dyed".equals(entry.category)) continue;
            if (!processedColors.add(entry.rgb)) continue;

            // Find matching dye item for this color
            List<String> dyeNames = DyedColorRegistry.getDyesForColor(entry.rgb);
            if (dyeNames.isEmpty()) continue;

            String primaryDyeName = dyeNames.get(0).toLowerCase().replace(" ", "_");
            ItemStack dyeStack = ItemStack.EMPTY;

            for (Item item : ForgeRegistries.ITEMS) {
                ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
                if (itemId != null && itemId.getPath().contains(primaryDyeName + "_dye")) {
                    dyeStack = new ItemStack(item);
                    break;
                }
            }

            if (dyeStack.isEmpty()) continue;

            buckets.add(createBucketWithTypeId(entry.typeId)); // Base dyed bucket
            dyes.add(dyeStack); // Matching dye
            outputs.add(createBucketWithTypeId(entry.typeId + 1)); // Infused variant
        }

        // Store buckets then dyes (category will split them)
        List<ItemStack> inputs = new ArrayList<>();
        inputs.addAll(buckets);
        inputs.addAll(dyes);

        return new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(DyedWaterRecipes.RecipeVariant.INFUSED_UPGRADE, inputs, outputs);
    }

    private com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe createRadiantRecipe() {
        // dyed water + 2 glow ink = radiant colored water
        List<ItemStack> inputs = new ArrayList<>();
        List<ItemStack> outputs = new ArrayList<>();

        Set<Integer> processedColors = new HashSet<>();
        for (DyedColorRegistry.ColorEntry entry : DyedColorRegistry.getUniqueColors()) {
            if (!"dyed".equals(entry.category)) continue;
            if (!processedColors.add(entry.rgb)) continue;

            inputs.add(createBucketWithTypeId(entry.typeId)); // base variant
            outputs.add(createBucketWithTypeId(entry.typeId + 2)); // +2 = radiant
        }

        return new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(DyedWaterRecipes.RecipeVariant.RADIANT, inputs, outputs);
    }

    private com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe createInfusedRadiantFromRadiantRecipe() {
        // radiant water + glow ink + shroomlight = infused radiant water
        List<ItemStack> inputs = new ArrayList<>();
        List<ItemStack> outputs = new ArrayList<>();

        Set<Integer> processedColors = new HashSet<>();
        for (DyedColorRegistry.ColorEntry entry : DyedColorRegistry.getUniqueColors()) {
            if (!"dyed".equals(entry.category)) continue;
            if (!processedColors.add(entry.rgb)) continue;

            inputs.add(createBucketWithTypeId(entry.typeId + 2)); // radiant variant
            outputs.add(createBucketWithTypeId(entry.typeId + 3)); // +3 = infused radiant
        }

        return new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(DyedWaterRecipes.RecipeVariant.INFUSED_RADIANT_FROM_RADIANT, inputs, outputs);
    }

    private com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe createInfusedRadiantSkipRecipe() {
        // dyed water + 2 glow ink + shroomlight = infused radiant water
        List<ItemStack> inputs = new ArrayList<>();
        List<ItemStack> outputs = new ArrayList<>();

        Set<Integer> processedColors = new HashSet<>();
        for (DyedColorRegistry.ColorEntry entry : DyedColorRegistry.getUniqueColors()) {
            if (!"dyed".equals(entry.category)) continue;
            if (!processedColors.add(entry.rgb)) continue;

            inputs.add(createBucketWithTypeId(entry.typeId)); // base variant
            outputs.add(createBucketWithTypeId(entry.typeId + 3)); // +3 = infused radiant
        }

        return new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(DyedWaterRecipes.RecipeVariant.INFUSED_RADIANT_SKIP, inputs, outputs);
    }

    private com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe createInfusedRadiantFromInfusedRecipe() {
        // infused water + 2 glow ink = infused radiant water
        List<ItemStack> inputs = new ArrayList<>();
        List<ItemStack> outputs = new ArrayList<>();

        Set<Integer> processedColors = new HashSet<>();
        for (DyedColorRegistry.ColorEntry entry : DyedColorRegistry.getUniqueColors()) {
            if (!"dyed".equals(entry.category)) continue;
            if (!processedColors.add(entry.rgb)) continue;

            inputs.add(createBucketWithTypeId(entry.typeId + 1)); // infused variant
            outputs.add(createBucketWithTypeId(entry.typeId + 3)); // +3 = infused radiant
        }

        return new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(DyedWaterRecipes.RecipeVariant.INFUSED_RADIANT_FROM_INFUSED, inputs, outputs);
    }

    private com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe createRemoveDyeRecipe() {
        // any non-radiant colored water + 2 charcoal = vanilla water
        List<ItemStack> inputs = new ArrayList<>();

        Set<Integer> processedColors = new HashSet<>();
        for (DyedColorRegistry.ColorEntry entry : DyedColorRegistry.getUniqueColors()) {
            if (!"dyed".equals(entry.category)) continue;
            if (!processedColors.add(entry.rgb)) continue;

            inputs.add(createBucketWithTypeId(entry.typeId)); // base variant
            inputs.add(createBucketWithTypeId(entry.typeId + 1)); // infused variant
        }

        List<ItemStack> outputs = new ArrayList<>();
        outputs.add(new ItemStack(Items.WATER_BUCKET));

        return new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(DyedWaterRecipes.RecipeVariant.REMOVE_DYE, inputs, outputs);
    }

    private com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe createRemoveGlowRecipe() {
        // any radiant colored water + 2 ink sac = non-radiant version
        List<ItemStack> inputs = new ArrayList<>();
        List<ItemStack> outputs = new ArrayList<>();

        Set<Integer> processedColors = new HashSet<>();
        for (DyedColorRegistry.ColorEntry entry : DyedColorRegistry.getUniqueColors()) {
            if (!"dyed".equals(entry.category)) continue;
            if (!processedColors.add(entry.rgb)) continue;

            // Inputs: radiant and infused radiant
            inputs.add(createBucketWithTypeId(entry.typeId + 2)); // radiant (var 2)
            inputs.add(createBucketWithTypeId(entry.typeId + 3)); // infused radiant (var 3)

            // Outputs: base and infused
            outputs.add(createBucketWithTypeId(entry.typeId)); // base (var 0)
            outputs.add(createBucketWithTypeId(entry.typeId + 1)); // infused (var 1)
        }

        return new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(DyedWaterRecipes.RecipeVariant.REMOVE_GLOW, inputs, outputs);
    }

    private com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe createRemoveBothRecipe() {
        // any radiant colored water + 2 ink sac + 2 charcoal = vanilla water
        List<ItemStack> inputs = new ArrayList<>();

        Set<Integer> processedColors = new HashSet<>();
        for (DyedColorRegistry.ColorEntry entry : DyedColorRegistry.getUniqueColors()) {
            if (!"dyed".equals(entry.category)) continue;
            if (!processedColors.add(entry.rgb)) continue;

            inputs.add(createBucketWithTypeId(entry.typeId + 2)); // radiant
            inputs.add(createBucketWithTypeId(entry.typeId + 3)); // infused radiant
        }

        List<ItemStack> outputs = new ArrayList<>();
        outputs.add(new ItemStack(Items.WATER_BUCKET));

        return new com.builderscompanion.dyedwaters.compat.jei.DyedWaterDisplayRecipe(DyedWaterRecipes.RecipeVariant.REMOVE_BOTH, inputs, outputs);
    }

    // Helper method
    private ItemStack createBucketWithTypeId(int typeId) {
        ItemStack bucket = new ItemStack(TintedLiquidsItems.TINTED_WATER_BUCKET.get());
        TintedWaterBucketItem.setTypeId(bucket, typeId);
        return bucket;
    }
}