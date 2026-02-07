package com.builderscompanion.bcadditions.registry;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

public class ToolTiers {

    public static final Tier SPECTRAL = new Tier() {
        @Override
        public int getUses() {
            return 1000; // Durability
        }

        @Override
        public float getSpeed() {
            return 7.0f; // Mining speed
        }

        @Override
        public float getAttackDamageBonus() {
            return 2.5f; // Attack damage bonus
        }

        @Override
        public int getLevel() {
            return 3; // Mining level
        }

        @Override
        public int getEnchantmentValue() {
            return 0; // Enchantability
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(BCAdditionsItems.SPECTRALINGOT.get());
        }
    };
}