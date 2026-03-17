package com.builderscompanion.bcadditions.item;

import com.builderscompanion.bcadditions.luna.LunaAgeLock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class TokenOfLunaNewMoonItem extends Item {

    public TokenOfLunaNewMoonItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        // client: do not mutate entity state
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (!(target instanceof AgeableMob ageable)) return InteractionResult.PASS;
        if (!ageable.isBaby()) return InteractionResult.PASS;

        // lock baby state
        var data = ageable.getPersistentData();
        data.putBoolean(LunaAgeLock.TAG_AGE_LOCKED, true);

        // force baby immediately (negative age = baby)
        ageable.setAge(LunaAgeLock.LOCKED_BABY_AGE);

        // consume
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.bc_additions.token_of_luna_new_moon"));
    }
}
