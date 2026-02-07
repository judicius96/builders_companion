package com.builderscompanion.bcadditions.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

import javax.annotation.Nullable;
import java.util.List;

public class SpectralSwordItem extends SwordItem {

    public SpectralSwordItem(Tier tier, int attackDamageBonus, float attackSpeed, Properties props) {
        super(tier, attackDamageBonus, attackSpeed, props);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack,
                                @Nullable net.minecraft.world.level.Level level,
                                List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);

        tooltip.add(Component.literal("Leaves a thin veil where it cuts."));
    }
}

