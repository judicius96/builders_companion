package com.builderscompanion.bcadditions.item;

import com.builderscompanion.bcadditions.luna.LunaAgeLock;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

import java.util.List;

public class TokenOfLunaFullMoonItem extends Item {

    public TokenOfLunaFullMoonItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        // Always acknowledge on client so you get the hand animation
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        // Server side: do the real work
        if (!(target instanceof AgeableMob ageable)) {
            return InteractionResult.PASS;
        }

        // If you only want babies:
        if (!ageable.isBaby()) {
            return InteractionResult.PASS;
        }

        // Example: instantly grow up (or partially)
        // Option A: grow to adult
        ageable.setAge(0); // adult

        // OR Option B: age up by N seconds (20 ticks = 1 sec)
        // ageable.ageUp(20 * 60, true); // +60 seconds, show particles

        // Consume item unless creative
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return InteractionResult.CONSUME; // handled, don’t let other interactions run
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.bc_additions.token_of_luna_full_moon"));
    }
}
