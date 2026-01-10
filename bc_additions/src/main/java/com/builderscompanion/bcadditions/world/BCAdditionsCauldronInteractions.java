package com.builderscompanion.bcadditions.world;

import com.builderscompanion.bcadditions.registry.BCAdditionsBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class BCAdditionsCauldronInteractions {

    private BCAdditionsCauldronInteractions() {}

    public static void register() {
        // Right-click FULL water cauldron with Budding Amethyst -> Budding Glow Crystal
        CauldronInteraction.WATER.put(Items.AMETHYST_SHARD, (state, level, pos, player, hand, stack) -> {
            if (level.isClientSide) return InteractionResult.SUCCESS;

            // Require full cauldron
            int cauldronLevel = state.getValue(LayeredCauldronBlock.LEVEL);
            if (cauldronLevel < 3) return InteractionResult.PASS;

            // Require reagents in inventory
            if (countItem(player, Items.GLOWSTONE_DUST) < 2) return InteractionResult.PASS;
            if (countItem(player, Items.QUARTZ) < 1) return InteractionResult.PASS;

            // Consume: 2 glowstone + 1 quartz
            consumeItem(player, Items.GLOWSTONE_DUST, 2);
            consumeItem(player, Items.QUARTZ, 1);

            // Consume the budding amethyst used on the cauldron
            stack.shrink(1);

            // Give output
            ItemStack out = new ItemStack(BCAdditionsBlocks.BUDDING_GLOW_CRYSTAL.get().asItem(), 1);
            if (!player.addItem(out)) {
                player.drop(out, false);
            }

            // FX + optionally lower water level by 3
            level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.8F, 1.0F);
            level.setBlock(pos, Blocks.CAULDRON.defaultBlockState(), 3);

            return InteractionResult.CONSUME;
        });
    }

    private static int countItem(Player player, net.minecraft.world.item.Item item) {
        return player.getInventory().countItem(item);
    }

    private static void consumeItem(Player player, net.minecraft.world.item.Item item, int count) {
        // clearOrCountMatchingItems removes up to `count` matching items
        player.getInventory().clearOrCountMatchingItems(s -> s.is(item), count, player.inventoryMenu.getCraftSlots());
    }
}
