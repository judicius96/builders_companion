package com.builderscompanion.core.block.tintedliquids;

import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsBlockEntity;
import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class TintedIceBlock extends HalfTransparentBlock implements EntityBlock {

    public TintedIceBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    // ===== Melting =====

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBrightness(LightLayer.BLOCK, pos) > 11 - state.getLightBlock(level, pos)) {
            melt(state, level, pos);
        }
    }

    protected void melt(BlockState state, Level level, BlockPos pos) {
        if (level.dimensionType().ultraWarm()) {
            level.removeBlock(pos, false);
            return;
        }

        // Read typeId before the block is replaced
        int typeId = -1;
        if (level.getBlockEntity(pos) instanceof TintedLiquidsBlockEntity.TintedIceBlockEntity be) {
            typeId = be.getTypeId();
        }

        LiquidBlock liquidBlock = (typeId >= 0 && typeId < TintedLiquidsRegistry.LIQUID_BLOCKS.length)
                ? TintedLiquidsRegistry.LIQUID_BLOCKS[typeId]
                : null;

        BlockState meltState = liquidBlock != null
                ? liquidBlock.defaultBlockState()
                : Blocks.WATER.defaultBlockState();

        level.setBlockAndUpdate(pos, meltState);
        level.neighborChanged(pos, meltState.getBlock(), pos);
    }

    // ===== Silk Touch =====

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                              @Nullable BlockEntity be, ItemStack tool) {
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0) {
            if (be instanceof TintedLiquidsBlockEntity.TintedIceBlockEntity iceBe && iceBe.hasTypeId()) {
                ItemStack drop = new ItemStack(TintedLiquidsRegistry.TINTED_ICE_BLOCK.get());
                CompoundTag beTag = new CompoundTag();
                beTag.putInt("type_id", iceBe.getTypeId());
                drop.addTagElement("BlockEntityTag", beTag);
                popResource(level, pos, drop);
                return;
            }
        }
        // No silk touch - melt to tinted water, no item drop
        super.playerDestroy(level, player, pos, state, be, tool);
        if (!level.isClientSide) {
            melt(state, level, pos);
        }
    }

    @Override
    public int getLightBlock(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        return 0;
    }

    // ===== EntityBlock =====

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TintedLiquidsBlockEntity.TintedIceBlockEntity(pos, state);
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