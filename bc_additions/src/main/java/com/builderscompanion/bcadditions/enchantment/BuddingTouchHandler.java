package com.builderscompanion.bcadditions.enchantment;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import com.builderscompanion.bcadditions.registry.BCAdditionsEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BuddingTouchHandler {

    private static final TagKey<Block> BUDDING_TAG =
            BlockTags.create(new ResourceLocation(BCAdditions.MODID, "budding"));

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        // Check if feature is enabled
        if (!BCAdditionsConfig.COMMON.enableBuddingTouch.get()) return;

        if (event.getPlayer() == null) return;

        ItemStack tool = event.getPlayer().getMainHandItem();
        int buddingTouchLevel = tool.getEnchantmentLevel(BCAdditionsEnchantments.BUDDING_TOUCH.get());

        if (buddingTouchLevel > 0) {
            BlockState state = event.getState();
            ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(state.getBlock());

            // Check if block qualifies for Budding Touch
            boolean isBuddingBlock = state.is(BUDDING_TAG) // In the tag
                    || (blockId != null && blockId.getPath().contains("budding")) // Has "budding" in name
                    || BCAdditionsConfig.COMMON.additionalBuddingBlocks.get().contains(blockId.toString()); // In config list

            if (isBuddingBlock) {
                Level level = (Level) event.getLevel();
                BlockPos pos = event.getPos();

                // Drop the budding block itself
                ItemStack drop = new ItemStack(state.getBlock());
                ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
                level.addFreshEntity(itemEntity);

                // Remove the block
                level.removeBlock(pos, false);

                // Cancel default drops
                event.setCanceled(true);
            }
        }
    }
}