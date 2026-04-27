package com.builderscompanion.bcadditions.world;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.registry.BCAdditionsBlocks;
import com.builderscompanion.bcadditions.registry.BCAdditionsItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class IllagerDrops {

    private static final String TAG_PATROL_RAID_SPAWN = "bc_additions_patrol_raid_spawn";
    private static final double HUMERUS_CHANCE = 0.125; // 1/8
    private static final double SKULL_CHANCE = 0.05;   // 1/20

    private IllagerDrops() {}

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn e) {
        if (!(e.getEntity() instanceof Pillager)
                && !(e.getEntity() instanceof Vindicator)
                && !(e.getEntity() instanceof Evoker)) return;

        MobSpawnType spawnType = e.getSpawnType();
        if (spawnType != MobSpawnType.PATROL && spawnType != MobSpawnType.EVENT) return;

        e.getEntity().getPersistentData().putBoolean(TAG_PATROL_RAID_SPAWN, true);
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent e) {
        // Only player kills
        if (!(e.getSource().getEntity() instanceof Player)) return;

        CompoundTag pd = e.getEntity().getPersistentData();
        if (!pd.getBoolean(TAG_PATROL_RAID_SPAWN)) return;

        // Humerus — pillager patrol/raid only
        if (e.getEntity() instanceof Pillager pillager) {
            if (pillager.getRandom().nextDouble() < HUMERUS_CHANCE) {
                spawnDrop(pillager, new ItemStack(BCAdditionsItems.ILLAGER_HUMERUS.get()));
            }
        }

        // Skull — pillager, vindicator, evoker patrol/raid
        if (e.getEntity() instanceof Pillager
                || e.getEntity() instanceof Vindicator
                || e.getEntity() instanceof Evoker) {
            if (e.getEntity().getRandom().nextDouble() < SKULL_CHANCE) {
                spawnDrop(e.getEntity(), new ItemStack(BCAdditionsBlocks.ILLAGER_SKULL.get().asItem()));
            }
        }
    }

    private static void spawnDrop(net.minecraft.world.entity.LivingEntity entity, ItemStack stack) {
        ItemEntity itemEntity = new ItemEntity(
                entity.level(),
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                stack
        );
        entity.level().addFreshEntity(itemEntity);
    }
}