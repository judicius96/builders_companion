package com.builderscompanion.core.registry.tintedliquids;

import com.builderscompanion.core.block.tintedliquids.TintedCauldronBlock;
import com.builderscompanion.core.item.tintedliquids.TintedWaterBucketItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.level.gameevent.GameEvent;

public final class TintedCauldronInteractions {

    private TintedCauldronInteractions() {}

    // ===== Registration =====

    // Called from BCCore.commonSetup after all registries are frozen
    public static void register() {
        registerFillFromEmpty();
        registerTintedCauldronInteractions();
    }

    // ===== Fill Empty Cauldron =====

    // Handles using a tinted bucket on a vanilla empty cauldron
    private static void registerFillFromEmpty() {
        CauldronInteraction.EMPTY.put(
                TintedLiquidsItems.TINTED_WATER_BUCKET.get(),
                (state, level, pos, player, hand, stack) -> {
                    int typeId = TintedWaterBucketItem.getTypeId(stack);
                    if (!isValid(typeId)) return InteractionResult.CONSUME;

                    if (!level.isClientSide) {
                        BlockState newState = TintedLiquidsRegistry.TINTED_CAULDRON_BLOCK.get()
                                .defaultBlockState()
                                .setValue(TintedCauldronBlock.LEVEL, 3);
                        level.setBlock(pos, newState, 3);

                        BlockEntity be = level.getBlockEntity(pos);
                        if (be instanceof TintedLiquidsBlockEntity.TintedWaterCauldronBlockEntity cauldronBe) {
                            cauldronBe.setTypeId(typeId);
                        }

                        player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                        player.awardStat(Stats.FILL_CAULDRON);
                        level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
                        level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
                    }
                    return InteractionResult.sidedSuccess(level.isClientSide);
                }
        );
    }

    // ===== Tinted Cauldron Interactions =====

    private static void registerTintedCauldronInteractions() {
        var map = TintedCauldronBlock.TINTED_INTERACTIONS;

        // Empty bucket on tinted cauldron - drain fully, return tinted bucket
        map.put(Items.BUCKET, (state, level, pos, player, hand, stack) -> {
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof TintedLiquidsBlockEntity.TintedWaterCauldronBlockEntity cauldronBe)) return InteractionResult.CONSUME;
            int typeId = cauldronBe.getTypeId();
            if (!isValid(typeId)) return InteractionResult.CONSUME;

            if (!level.isClientSide) {
                ItemStack result = new ItemStack(TintedLiquidsItems.TINTED_WATER_BUCKET.get());
                TintedWaterBucketItem.setTypeId(result, typeId);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, result));
                player.awardStat(Stats.USE_CAULDRON);
                level.setBlock(pos, Blocks.CAULDRON.defaultBlockState(), 3);
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1f, 1f);
                level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        });

        // Matching tinted bucket on non-full cauldron - top it up
        map.put(TintedLiquidsItems.TINTED_WATER_BUCKET.get(), (state, level, pos, player, hand, stack) -> {
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof TintedLiquidsBlockEntity.TintedWaterCauldronBlockEntity cauldronBe)) return InteractionResult.CONSUME;

            int cauldronTypeId = cauldronBe.getTypeId();
            int bucketTypeId = TintedWaterBucketItem.getTypeId(stack);

            if (cauldronTypeId != bucketTypeId) return InteractionResult.CONSUME;
            if (state.getValue(TintedCauldronBlock.LEVEL) >= 3) return InteractionResult.CONSUME;

            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(TintedCauldronBlock.LEVEL, 3), 3);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                player.awardStat(Stats.FILL_CAULDRON);
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        });
    }

    // ===== Helpers =====

    private static boolean isValid(int typeId) {
        return typeId >= 0 && typeId < TintedIdRanges.MAX_TYPE_ID;
    }
}