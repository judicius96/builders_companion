package com.builderscompanion.bcadditions.event;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import com.builderscompanion.bcadditions.registry.BCAdditionsEnchantments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class OriginHarvestEventHandler {

    private static final Random RANDOM = new Random();

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        // Only process if killed by a player
        Entity sourceEntity = event.getSource().getEntity();
        if (!(sourceEntity instanceof Player player)) {
            return;
        }

        // Get the weapon used
        ItemStack weapon = player.getMainHandItem();

        // Check if weapon has Origin Harvest enchantment
        int enchantmentLevel = EnchantmentHelper.getItemEnchantmentLevel(
                BCAdditionsEnchantments.ORIGIN_HARVEST.get(), weapon);

        if (enchantmentLevel <= 0) {
            return;
        }

        // Get the killed entity
        LivingEntity killed = event.getEntity();
        EntityType<?> entityType = killed.getType();

        // Don't drop eggs for boss mobs or players
        if (killed instanceof Player || !killed.canChangeDimensions()) {
            return;
        }

        // Calculate drop chance (configurable base chance * enchantment level)
        double baseChance = BCAdditionsConfig.COMMON.originHarvestBaseChance.get();
        double dropChance = baseChance * enchantmentLevel;

        // Roll for drop
        if (RANDOM.nextDouble() * 100.0 < dropChance) {
            // Try to get spawn egg for this entity type
            ItemStack spawnEgg = getSpawnEggForEntity(entityType);

            if (!spawnEgg.isEmpty()) {
                // Drop the spawn egg at the killed entity's location
                ItemEntity itemEntity = new ItemEntity(
                        killed.level(),
                        killed.getX(),
                        killed.getY(),
                        killed.getZ(),
                        spawnEgg
                );
                killed.level().addFreshEntity(itemEntity);
            }
        }
    }

    private static ItemStack getSpawnEggForEntity(EntityType<?> entityType) {
        // Try to get the spawn egg item for this entity type
        ItemStack egg = new ItemStack(ForgeSpawnEggItem.fromEntityType(entityType));

        if (egg.getItem() == Items.AIR) {
            // No spawn egg exists for this entity
            return ItemStack.EMPTY;
        }

        return egg;
    }
}