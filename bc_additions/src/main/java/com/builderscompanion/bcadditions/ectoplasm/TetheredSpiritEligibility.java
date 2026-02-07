package com.builderscompanion.bcadditions.ectoplasm;

import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import com.builderscompanion.bcadditions.entity.TetheredSpiritEntity;
import com.builderscompanion.bcadditions.registry.BCAdditionsTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;

public final class TetheredSpiritEligibility {

    private TetheredSpiritEligibility() {}

    public static boolean isEligible(ServerLevel level, LivingEntity victim, DamageSource source) {
        if (!BCAdditionsConfig.COMMON.enableEctoplasmModule.get()) return false;
        if (!BCAdditionsConfig.COMMON.enableTetheredSpiritSpawns.get()) return false;

        // never recurse
        if (victim instanceof TetheredSpiritEntity) return false;

        if (BCAdditionsConfig.COMMON.requirePlayerKill.get()) {
            if (!(source.getEntity() instanceof Player)) return false;
        }

        boolean eligible = false;

        if (BCAdditionsConfig.COMMON.allowMobTypeUndead.get()) {
            eligible |= (victim.getMobType() == MobType.UNDEAD);
        }

        if (BCAdditionsConfig.COMMON.allowWhitelistTag.get()) {
            eligible |= victim.getType().is(BCAdditionsTags.EntityTypes.TETHERED_SPIRIT_SOURCES);
        }

        return eligible;
    }
}
