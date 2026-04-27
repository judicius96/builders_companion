package com.builderscompanion.bcadditions.block;

import com.builderscompanion.bcadditions.blockentity.GlowCrystalBlockEntity;
import com.builderscompanion.bcadditions.registry.BCAdditionsBlockEntities;
import com.builderscompanion.bcadditions.registry.BCAdditionsBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class GlowCrystalGrowthBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {

    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 1, 4);
    public static final BooleanProperty CEILING = BooleanProperty.create("ceiling");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape SHAPE_FLOOR = Block.box(3, 0, 3, 13, 12, 13);
    private static final VoxelShape SHAPE_CEILING = Block.box(3, 4, 3, 13, 16, 13);

    public GlowCrystalGrowthBlock(Properties props) {
        super(props.pushReaction(PushReaction.DESTROY));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(STAGE, 1)
                .setValue(CEILING, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean ceiling = context.getClickedFace() == Direction.DOWN;
        boolean waterlogged = context.getLevel().getFluidState(context.getClickedPos().relative(context.getClickedFace())).getType() == Fluids.WATER;
        return this.defaultBlockState()
                .setValue(STAGE, 1)
                .setValue(CEILING, ceiling)
                .setValue(WATERLOGGED, waterlogged);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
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
            if (be instanceof GlowCrystalBlockEntity g) g.removeChildLights();
        }
        super.onRemove(oldState, level, pos, newState, isMoving);
    }

    public boolean canIncrement(BlockState state) {
        return state.getValue(STAGE) < 4;
    }

    public BlockState increment(BlockState state) {
        int s = state.getValue(STAGE);
        return state.setValue(STAGE, Math.min(4, s + 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(STAGE, CEILING, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(CEILING) ? SHAPE_CEILING : SHAPE_FLOOR;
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
        return switch (stage) {
            case 4 -> 15;
            case 3 -> 12;
            case 2 -> 9;
            default -> 6;
        };
    }
}