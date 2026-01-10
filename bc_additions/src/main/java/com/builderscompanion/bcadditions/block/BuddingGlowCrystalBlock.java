package com.builderscompanion.bcadditions.block;

import com.builderscompanion.bcadditions.registry.BCAdditionsBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

public class BuddingGlowCrystalBlock extends BuddingAmethystBlock {

    public BuddingGlowCrystalBlock(Properties props) {
        super(props);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Match vanilla budding amethyst tick chance (1 in 5)
        if (random.nextInt(5) != 0) return;

        Direction dir = Direction.getRandom(random);
        BlockPos targetPos = pos.relative(dir);
        BlockState targetState = level.getBlockState(targetPos);

        Block next = null;

        Block smallBud  = BCAdditionsBlocks.SMALL_GLOW_BUD.get();
        Block mediumBud = BCAdditionsBlocks.MEDIUM_GLOW_BUD.get();
        Block largeBud  = BCAdditionsBlocks.LARGE_GLOW_BUD.get();
        Block cluster   = BCAdditionsBlocks.GLOW_CLUSTER.get();

        if (canGrowNewBud(targetState)) {
            next = smallBud;
        } else if (targetState.is(smallBud) && hasFacing(targetState, dir)) {
            next = mediumBud;
        } else if (targetState.is(mediumBud) && hasFacing(targetState, dir)) {
            next = largeBud;
        } else if (targetState.is(largeBud) && hasFacing(targetState, dir)) {
            next = cluster;
        }

        if (next == null) return;

        boolean waterlogged = targetState.getFluidState().getType() == Fluids.WATER;

        BlockState newState = next.defaultBlockState()
                .setValue(AmethystClusterBlock.FACING, dir)
                .setValue(AmethystClusterBlock.WATERLOGGED, waterlogged);

        level.setBlock(targetPos, newState, Block.UPDATE_ALL);
    }

    private static boolean canGrowNewBud(BlockState state) {
        return state.isAir()
                || (state.is(Blocks.WATER) && state.getFluidState().getAmount() == 8);
    }

    private static boolean hasFacing(BlockState state, Direction direction) {
        return state.hasProperty(AmethystClusterBlock.FACING)
                && state.getValue(AmethystClusterBlock.FACING) == direction;
    }
}
