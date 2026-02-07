package com.builderscompanion.bcadditions.item;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/**
 * Plants lotus_0 ONLY on farmland and always as wild=false.
 */
public class LotusSeedItem extends Item {

    private final Supplier<BlockState> placedStateSupplier;

    /**
     * @param props item properties
     * @param placedStateSupplier should return the exact BlockState to place (lotus_0 with wild=false)
     */
    public LotusSeedItem(Properties props, Supplier<BlockState> placedStateSupplier) {
        super(props);
        this.placedStateSupplier = placedStateSupplier;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos clickedPos = ctx.getClickedPos();
        BlockPos placePos = clickedPos.relative(ctx.getClickedFace());

        // Must plant on top of FARMLAND (clicked block must be farmland)
        BlockState below = level.getBlockState(clickedPos);
        if (!below.is(Blocks.FARMLAND)) {
            return InteractionResult.FAIL;
        }

        // Must place into empty/replaceable space
        BlockState target = level.getBlockState(placePos);
        if (!target.canBeReplaced(new net.minecraft.world.item.context.BlockPlaceContext(ctx))) {
            return InteractionResult.FAIL;
        }

        BlockState placeState = placedStateSupplier.get();
        if (placeState == null) {
            return InteractionResult.FAIL;
        }

        if (!placeState.canSurvive(level, placePos)) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            level.setBlock(placePos, placeState, 3);

            // Placement sound
            SoundType sound = placeState.getSoundType();
            level.playSound(
                    null,
                    placePos,
                    sound.getPlaceSound(),
                    SoundSource.BLOCKS,
                    (sound.getVolume() + 1.0F) / 2.0F,
                    sound.getPitch() * 0.8F
            );

            ItemStack stack = ctx.getItemInHand();
            stack.shrink(1);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}

