package com.builderscompanion.bcadditions.soul.recipe;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.soul.SoulboundUtil;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class SoulAnchorBindRecipe extends CustomRecipe {

    // (This constant is unused right now; safe to keep or delete.)
    public static final ResourceLocation SOUL_ANCHOR_ID =
            ResourceLocation.fromNamespaceAndPath(BCAdditions.MODID, "spectralanchor");

    public SoulAnchorBindRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer inv, Level level) {
        int anchors = 0;
        ItemStack target = ItemStack.EMPTY;

        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;

            if (isSoulAnchor(s)) {
                anchors++;
                if (anchors > 1) return false;
            } else {
                // Only allow exactly one non-anchor input
                if (!target.isEmpty()) return false;
                target = s;
            }
        }

        if (anchors != 1) return false;
        if (target.isEmpty()) return false;
        if (SoulboundUtil.isSoulbound(target)) return false;

        return true; // no bindability checks
    }

    private static boolean isSoulAnchor(ItemStack stack) {
        return stack.is(com.builderscompanion.bcadditions.registry.BCAdditionsItems.SPECTRALANCHOR.get());
    }

    @Override
    public ItemStack assemble(CraftingContainer inv, RegistryAccess registryAccess) {
        ItemStack target = ItemStack.EMPTY;

        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;
            if (isSoulAnchor(s)) continue;

            target = s;
            break;
        }

        if (target.isEmpty()) return ItemStack.EMPTY;
        if (SoulboundUtil.isSoulbound(target)) return ItemStack.EMPTY;

        ItemStack out = target.copy();
        out.setCount(1);
        SoulboundUtil.setSoulbound(out);
        return out;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        // Preview shown in recipe book/JEI-like contexts.
        ItemStack preview = new ItemStack(Items.DIAMOND_SWORD);
        SoulboundUtil.setSoulbound(preview);
        return preview;
    }

    @Override
    public boolean canCraftInDimensions(int w, int h) {
        return w * h >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.SOUL_ANCHOR_BIND.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}
