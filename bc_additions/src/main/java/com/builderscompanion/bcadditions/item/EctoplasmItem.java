package com.builderscompanion.bcadditions.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import javax.annotation.Nullable;
import java.util.List;

public class EctoplasmItem extends Item {

    private final boolean alwaysGlint;

    public EctoplasmItem(Properties props) {
        this(props, false);
    }

    public EctoplasmItem(Properties props, boolean alwaysGlint) {
        super(props);
        this.alwaysGlint = alwaysGlint;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        // Leave false if you don’t want it to shimmer by default
        return alwaysGlint || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack,
                                @Nullable net.minecraft.world.level.Level level,
                                List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.literal("Unstable residue from the in-between."));
    }
}
