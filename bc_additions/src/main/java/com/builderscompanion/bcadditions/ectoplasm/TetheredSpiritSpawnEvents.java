package com.builderscompanion.bcadditions.ectoplasm;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.entity.TetheredSpiritEntity;
import com.builderscompanion.bcadditions.registry.BCAdditionsEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID)
public final class TetheredSpiritSpawnEvents {

    private TetheredSpiritSpawnEvents() {}

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;

        LivingEntity victim = event.getEntity();

        // Parity: after the Ender Dragon is defeated, increase chance (+0.07)
        if (victim instanceof EnderDragon) {
            EctoplasmWorldData.get(level.getServer().overworld()).setDragonDefeated(true);
        }

        // Eligibility gate (includes config/module toggles, UNDEAD/tag, player-kill requirement, and "not a spirit")
        if (!TetheredSpiritEligibility.isEligible(level, victim, event.getSource())) return;

        // Parity chance roll (1% base, moon multiplier, +7% post-dragon)
        double chance = TetheredSpiritChance.compute(level);
        if (chance <= 0) return;

        if (level.random.nextDouble() >= chance) return;

        spawnSpirit(level, victim);
    }

    private static void spawnSpirit(ServerLevel level, LivingEntity victim) {
        TetheredSpiritEntity spirit =
                BCAdditionsEntities.TETHERED_SPIRIT.get().create(level);

        if (spirit == null) return;

        double x = victim.getX();
        double y = victim.getY() + 1.6; // feels “head height”
        double z = victim.getZ();

        spirit.moveTo(x, y, z, level.random.nextFloat() * 360f, 0f);
        spirit.setAnchor(x, y, z);

        level.addFreshEntity(spirit);
    }
}
