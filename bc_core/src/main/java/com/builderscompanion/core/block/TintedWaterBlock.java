package com.builderscompanion.core.block.tintedliquids;

import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsBlockEntity;
import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsRegistry;
import com.builderscompanion.core.util.BCLogger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

import java.util.function.Supplier;

public class TintedWaterBlock extends LiquidBlock {

    private final int typeId;

    public TintedWaterBlock(Supplier<? extends FlowingFluid> fluid, Properties props, int typeId) {
        super(fluid, props);
        this.typeId = typeId;
    }

    // ===== Freezing =====

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BCLogger.info("TintedWaterBlock reandomTick fired at {} typeId={}", pos, typeId);
        super.randomTick(state, level, pos, random);

        if (level.getBiome(pos).value().shouldFreeze(level, pos, false)) {
            level.setBlockAndUpdate(pos, TintedLiquidsRegistry.TINTED_ICE_BLOCK.get().defaultBlockState());
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof TintedLiquidsBlockEntity.TintedIceBlockEntity iceBe) {
                iceBe.setTypeId(typeId);
            }
        }
    }
}