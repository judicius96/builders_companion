package com.builderscompanion.bcadditions.block;

import com.builderscompanion.bcadditions.blockentity.GlowCrystalBlockEntity;
import com.builderscompanion.bcadditions.registry.BCAdditionsBlockEntities;
import com.builderscompanion.bcadditions.registry.BCAdditionsBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class GlowCrystalGrowthBlock extends BaseEntityBlock {

    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 1, 4);
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 12, 13);

    public GlowCrystalGrowthBlock(Properties props) {
        super(props.pushReaction(PushReaction.DESTROY));
        this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, 1));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GlowCrystalBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return createTickerHelper(type, BCAdditionsBlockEntities.GLOW_CRYSTAL_BE.get(), GlowCrystalBlockEntity::tickServer);
    }

    @Override
    public void onRemove(BlockState oldState, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!oldState.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof GlowCrystalBlockEntity g) g.cleanupProjectedLights();
        }
        super.onRemove(oldState, level, pos, newState, isMoving);
    }

    // Keep your existing methods below
    public boolean canIncrement(BlockState state) {
        return state.getValue(STAGE) < 4;
    }

    public BlockState increment(BlockState state) {
        int s = state.getValue(STAGE);
        return state.setValue(STAGE, Math.min(4, s + 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(STAGE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(BCAdditionsBlocks.GLOW_SHARD.get());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        int stage = state.getValue(STAGE);
        return switch(stage) {
            case 4 -> 6;
            case 3 -> 4;
            case 2 -> 3;
            default -> 2;  // Stage 1
        };
    }
}
