package com.builderscompanion.bcadditions.item;

import com.builderscompanion.bcadditions.registry.BCAdditionsBlocks;
import com.builderscompanion.bcadditions.block.GlowCrystalGrowthBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class GlowShardItem extends Item {

    public GlowShardItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos clicked = ctx.getClickedPos();
        Direction face = ctx.getClickedFace();
        BlockPos placePos = clicked.relative(face);

        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockState clickedState = level.getBlockState(clicked);

        // Candle-style: if you click an existing growth block, increment its stage
        if (clickedState.is(BCAdditionsBlocks.GLOW_CRYSTAL_GROWTH.get())) {
            if (clickedState.hasProperty(GlowCrystalGrowthBlock.STAGE)
                    && clickedState.getValue(GlowCrystalGrowthBlock.STAGE) < 4) {

                level.setBlock(clicked, clickedState.setValue(
                        GlowCrystalGrowthBlock.STAGE,
                        clickedState.getValue(GlowCrystalGrowthBlock.STAGE) + 1
                ), 3);

                if (!ctx.getPlayer().getAbilities().instabuild) {
                    ctx.getItemInHand().shrink(1);
                }
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        }

        // Normal placement: place in the adjacent block space
        if (!level.getBlockState(placePos).canBeReplaced()) return InteractionResult.PASS;

        boolean ceiling = face == Direction.DOWN;
        boolean waterlogged = level.getFluidState(placePos).getType() == net.minecraft.world.level.material.Fluids.WATER;

        level.setBlock(placePos,
                BCAdditionsBlocks.GLOW_CRYSTAL_GROWTH.get().defaultBlockState()
                        .setValue(GlowCrystalGrowthBlock.STAGE, 1)
                        .setValue(GlowCrystalGrowthBlock.CEILING, ceiling)
                        .setValue(GlowCrystalGrowthBlock.WATERLOGGED, waterlogged),
                3);

        if (!ctx.getPlayer().getAbilities().instabuild) {
            ctx.getItemInHand().shrink(1);
        }

        return InteractionResult.CONSUME;
    }
}