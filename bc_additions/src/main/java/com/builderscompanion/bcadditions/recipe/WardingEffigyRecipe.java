package com.builderscompanion.bcadditions.recipe;

import com.builderscompanion.bcadditions.registry.BCAdditionsBlocks;
import com.builderscompanion.bcadditions.registry.BCAdditionsItems;
import com.builderscompanion.bcadditions.registry.BCAdditionsRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class WardingEffigyRecipe extends CustomRecipe {

    public WardingEffigyRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        if (container.getWidth() != 3 || container.getHeight() != 3) return false;

        // Pattern:
        //  S
        // HBH
        //  L

        ItemStack top = container.getItem(1);      // [0,1]
        ItemStack left = container.getItem(3);     // [1,0]
        ItemStack center = container.getItem(4);   // [1,1]
        ItemStack right = container.getItem(5);    // [1,2]
        ItemStack bottom = container.getItem(7);   // [2,1]

        // Check skull
        if (!top.is(BCAdditionsBlocks.ILLAGER_SKULL.get().asItem())) return false;

        // Check humerus
        if (!left.is(BCAdditionsItems.ILLAGER_HUMERUS.get())) return false;
        if (!right.is(BCAdditionsItems.ILLAGER_HUMERUS.get())) return false;

        // Check ominous banner
        if (!center.is(Items.WHITE_BANNER)) return false;
        if (!isOminousBanner(center)) return false;

        // Check lodestone
        if (!bottom.is(Items.LODESTONE)) return false;

        // All other slots must be empty
        for (int i = 0; i < 9; i++) {
            if (i == 1 || i == 3 || i == 4 || i == 5 || i == 7) continue;
            if (!container.getItem(i).isEmpty()) return false;
        }

        return true;
    }

    private boolean isOminousBanner(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("BlockEntityTag")) return false;

        CompoundTag blockEntityTag = tag.getCompound("BlockEntityTag");
        if (!blockEntityTag.contains("Patterns")) return false;

        ListTag patterns = blockEntityTag.getList("Patterns", 10);
        if (patterns.size() != 8) return false;

        String[] expectedPatterns = {"mr", "bs", "cs", "bo", "ms", "hh", "mc", "bo"};
        int[] expectedColors = {9, 8, 7, 8, 15, 8, 8, 15};

        for (int i = 0; i < 8; i++) {
            CompoundTag pattern = patterns.getCompound(i);
            if (!pattern.getString("Pattern").equals(expectedPatterns[i])) return false;
            if (pattern.getInt("Color") != expectedColors[i]) return false;
        }

        return true;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.withSize(9, Ingredient.EMPTY);
        ingredients.set(1, Ingredient.of(BCAdditionsBlocks.ILLAGER_SKULL.get().asItem()));
        ingredients.set(3, Ingredient.of(BCAdditionsItems.ILLAGER_HUMERUS.get()));
        ingredients.set(4, Ingredient.of(Items.WHITE_BANNER));
        ingredients.set(5, Ingredient.of(BCAdditionsItems.ILLAGER_HUMERUS.get()));
        ingredients.set(7, Ingredient.of(Items.LODESTONE));
        return ingredients;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess access) {
        return new ItemStack(BCAdditionsBlocks.WARDING_EFFIGY.get());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BCAdditionsRecipes.WARDING_EFFIGY_SERIALIZER.get();
    }
}