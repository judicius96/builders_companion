package com.builderscompanion.core.api;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class TintedBlockProperties {
    public static BlockBehaviour.Properties createLiquidBlockProps(boolean radiant) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WATER)
                .replaceable()
                .noCollission()
                .strength(100.0F)
                .noLootTable()
                .liquid()
                .pushReaction(PushReaction.DESTROY)
                .sound(SoundType.WET_GRASS)
                .lightLevel(state -> radiant ? 12 : 0);
    }
}