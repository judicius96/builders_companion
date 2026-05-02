package com.builderscompanion.core.block.tintedliquids;

import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.core.cauldron.CauldronInteraction;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class TintedCauldronBlock extends AbstractCauldronBlock implements EntityBlock {

    // ===== Block State =====

    public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL_CAULDRON;

    // ===== Interaction Map =====

    // Populated later by TintedCauldronInteractions.register()
    public static final Map<Item, CauldronInteraction> TINTED_INTERACTIONS = new HashMap<>();

    public TintedCauldronBlock(BlockBehaviour.Properties props) {
        super(props, TINTED_INTERACTIONS);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    public boolean isFull(BlockState state) {
        return state.getValue(LEVEL) == 3;
    }

    // ===== Redstone Calculation ====

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(LEVEL);
    }

    // ===== EntityBlock =====

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TintedLiquidsBlockEntity.TintedWaterCauldronBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return null;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }
}