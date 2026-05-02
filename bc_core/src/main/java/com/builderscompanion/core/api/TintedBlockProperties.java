package com.builderscompanion.core.api;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class TintedBlockProperties {

    // ===== Liquid Blocks =====

    public static BlockBehaviour.Properties createLiquidBlockProps(boolean radiant) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WATER)
                .noCollission()
                .strength(100.0f)
                .noLootTable()
                .liquid()
                .replaceable()
                .pushReaction(PushReaction.DESTROY)
                .sound(SoundType.EMPTY)
                .randomTicks()
                .lightLevel(state -> radiant ? 12 : 0);
    }

    // ===== Ice Block =====

    public static BlockBehaviour.Properties createIceBlockProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.ICE)
                .friction(0.98f)
                .strength(0.5f)
                .sound(SoundType.GLASS)
                .noOcclusion()
                .isViewBlocking((state, level, pos) -> false)
                .randomTicks();
    }
}