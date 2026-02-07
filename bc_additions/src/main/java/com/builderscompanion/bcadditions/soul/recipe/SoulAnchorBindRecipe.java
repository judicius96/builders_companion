package com.builderscompanion.bcadditions.soul.recipe;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.soul.SoulboundUtil;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class SoulAnchorBindRecipe extends CustomRecipe {

    public static final ResourceLocation SOUL_ANCHOR_ID =
            ResourceLocation.fromNamespaceAndPath(BCAdditions.MODID, "spectralanchor");

    // Optional escape-hatch tag: data/bc_additions/tags/items/soul_anchor_extra_bindable.json
    public static final TagKey<Item> EXTRA_BINDABLE =
            TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                    ResourceLocation.fromNamespaceAndPath(BCAdditions.MODID, "soul_anchor_extra_bindable"));

    public SoulAnchorBindRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer inv, Level level) {
        int anchors = 0;
        ItemStack target = ItemStack.EMPTY;

        BCAdditions.LOGGER.info("=== SoulAnchorBindRecipe.matches() called ===");

        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;

            BCAdditions.LOGGER.info("Slot {}: {}", i, s);

            if (isSoulAnchor(s)) {
                anchors++;
                if (anchors > 1) return false;
            } else {
                if (!target.isEmpty()) return false;
                target = s;
            }
        }

        BCAdditions.LOGGER.info("anchors: {}, target: {}, soulbound: {}, bindable: {}",
                anchors, target, SoulboundUtil.isSoulbound(target), isBindable(target));

        if (anchors != 1) return false;
        if (target.isEmpty()) return false;
        if (SoulboundUtil.isSoulbound(target)) return false;

        return isBindable(target);
    }

    private static boolean isSoulAnchor(ItemStack stack) {
        return stack.is(com.builderscompanion.bcadditions.registry.BCAdditionsItems.SPECTRALANCHOR.get());
    }


    private static boolean isBindable(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        ItemStack preview = new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD);
        SoulboundUtil.setSoulbound(preview);
        return preview;
    }

    @Override
    public ItemStack assemble(CraftingContainer inv, RegistryAccess registryAccess) {
        ItemStack target = ItemStack.EMPTY;

        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;
            if (isSoulAnchor(s)) continue;
            target = s;
            BCAdditions.LOGGER.info("Found target item: {}", target);
            break;
        }

        if (target.isEmpty()) {
            BCAdditions.LOGGER.info("Target is empty, returning EMPTY");
            return ItemStack.EMPTY;
        }
        if (!isBindable(target)) {
            BCAdditions.LOGGER.info("Target not bindable, returning EMPTY");
            return ItemStack.EMPTY;
        }
        if (SoulboundUtil.isSoulbound(target)) {
            BCAdditions.LOGGER.info("Target already soulbound, returning EMPTY");
            return ItemStack.EMPTY;
        }

        ItemStack out = target.copy();
        out.setCount(1);
        SoulboundUtil.setSoulbound(out);

        BCAdditions.LOGGER.info("Returning soulbound item: {}, has tag: {}", out, SoulboundUtil.isSoulbound(out));
        return out;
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
