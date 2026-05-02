package com.builderscompanion.core.item.tintedliquids;

import com.builderscompanion.core.api.TintedLiquidProviderRegistry;
import com.builderscompanion.core.registry.tintedliquids.TintedIdRanges;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class TintedIceBlockItem extends BlockItem {

    public TintedIceBlockItem(Block block, Properties props) {
        super(block, props);
    }

    @Override
    public Component getName(ItemStack stack) {
        int typeId = getTypeId(stack);
        if (!isValidTypeId(typeId)) {
            return Component.literal("Tinted Ice");
        }
        Component baseName = TintedLiquidProviderRegistry.getDisplayName(typeId);
        if (baseName == null) {
            return Component.literal("Tinted Ice");
        }
        String base = baseName.getString().replace(" Bucket","");
        if (typeId >= TintedIdRanges.DYE_START) {
            return Component.literal("Dyed " + base + " Ice");
        }
        return Component.literal(base + " Ice");
    }

    public static int getTypeId(ItemStack stack) {
        CompoundTag beTag = stack.getTagElement("BlockEntityTag");
        if (beTag == null || !beTag.contains("type_id")) return -1;
        return beTag.getInt("type_id");
    }

    private static boolean isValidTypeId(int typeId) {
        return typeId >= 0 && typeId < TintedIdRanges.MAX_TYPE_ID;
    }
}