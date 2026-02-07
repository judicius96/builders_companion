package com.builderscompanion.bcadditions.soul;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class SoulboundUtil {

    private static final String TAG = "bc_soulbound";

    public static boolean isSoulbound(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean(TAG);
    }

    public static void setSoulbound(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean(TAG, true);
    }
}
