package com.builderscompanion.bcadditions.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;

public class OriginHarvestEnchantment extends Enchantment {

    public OriginHarvestEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMinCost(int level) {
        return 15 + (level - 1) * 9;
    }

    @Override
    public int getMaxCost(int level) {
        return super.getMinCost(level) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        // Exclusive with loot/reward enchants
        if (other == Enchantments.MOB_LOOTING) {
            return false;
        }

        // Check Ensorcellation enchants by registry name
        String otherKey = net.minecraftforge.registries.ForgeRegistries.ENCHANTMENTS.getKey(other).toString();
        if (otherKey.equals("ensorcellation:hunter") ||
                otherKey.equals("ensorcellation:pilfering") ||
                otherKey.equals("ensorcellation:xp_boost") ||
                otherKey.equals("ensorcellation:leech") ||
                otherKey.equals("ensorcellation:vorpal")) {
            return false;
        }

        return super.checkCompatibility(other);
    }
}