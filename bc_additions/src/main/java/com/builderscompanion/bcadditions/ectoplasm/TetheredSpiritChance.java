package com.builderscompanion.bcadditions.ectoplasm;

import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import net.minecraft.server.level.ServerLevel;

public final class TetheredSpiritChance {

    private TetheredSpiritChance() {}

    public static double compute(ServerLevel level) {
        double base = BCAdditionsConfig.COMMON.tetheredSpiritChanceNormal.get();
        double moonMult = BCAdditionsConfig.COMMON.tetheredSpiritChanceMoonMult.get();
        double endAdd = BCAdditionsConfig.COMMON.tetheredSpiritChanceEndIncrease.get();

        // 0..1 (full moon ~ 1.0)
        double moon = level.getMoonBrightness();

        // Parity behavior: base scaled by moon multiplier, smoothly based on moon brightness
        double chance = base * (1.0 + (moonMult - 1.0) * moon);

        // Post-dragon additive increase (stored in overworld SavedData)
        boolean dragonDefeated = EctoplasmWorldData.get(level.getServer().overworld()).isDragonDefeated();
        if (dragonDefeated) {
            chance += endAdd;
        }

        // Clamp to [0, 1]
        if (chance < 0.0) chance = 0.0;
        if (chance > 1.0) chance = 1.0;

        return chance;
    }
}
