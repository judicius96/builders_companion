package com.builderscompanion.bcadditions.item;

import com.builderscompanion.bcadditions.registry.BCAdditionsBlocks;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class IllagerSkullItem extends BlockItem {

    public IllagerSkullItem(Properties props) {
        super(BCAdditionsBlocks.ILLAGER_SKULL.get(), props);
    }

    @Override
    public EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return EquipmentSlot.HEAD;
    }
}