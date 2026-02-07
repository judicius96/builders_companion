package com.builderscompanion.bcadditions.registry;

import net.minecraft.world.food.FoodProperties;
import com.builderscompanion.bcadditions.registry.BCAdditionsFoods;


public final class BCAdditionsFoods {
    public static final FoodProperties LOTUS_BLOSSOM = new FoodProperties.Builder()
            .nutrition(2)
            .saturationMod(0.2f)
            .alwaysEat()
            .build();

    private BCAdditionsFoods() {}
}
