package com.builderscompanion.bcadditions.world;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.registry.BCAdditionsItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PatrolHumerusDrops {

    private static final String TAG_PATROL_SPAWN = "bc_additions_patrol_spawn";
    private static final double HUMERUS_CHANCE = 0.125; // 1/8

    private PatrolHumerusDrops() {}

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn e) {
        if (!(e.getEntity() instanceof Pillager pillager)) return;
        if (e.getSpawnType() != MobSpawnType.PATROL) return;

        CompoundTag pd = pillager.getPersistentData();
        pd.putBoolean(TAG_PATROL_SPAWN, true);
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof Pillager pillager)) return;

        // Only true patrol spawns
        if (!pillager.getPersistentData().getBoolean(TAG_PATROL_SPAWN)) return;

        // Only player kills
        if (!(e.getSource().getEntity() instanceof Player)) return;

        // 1 in 8 chance
        if (pillager.getRandom().nextDouble() >= 0.125) return;

        ItemStack drop = new ItemStack(BCAdditionsItems.ILLAGER_HUMERUS.get());
        ItemEntity itemEntity = new ItemEntity(
                pillager.level(),
                pillager.getX(),
                pillager.getY(),
                pillager.getZ(),
                drop
        );

        pillager.level().addFreshEntity(itemEntity);
    }

}
