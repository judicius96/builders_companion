package com.builderscompanion.bcadditions.config;

//DEPRECATED

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.Arrays;
import java.util.List;

public final class BCAdditionsConfig {

    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Common COMMON;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        COMMON = new Common(b);
        COMMON_SPEC = b.build();
    }

    public static final class Common {

        // =========================
        // Feature toggles
        // =========================
        public final ForgeConfigSpec.BooleanValue enablePatrolWards;
        public final ForgeConfigSpec.BooleanValue enableGlowCrystal;
        public final ForgeConfigSpec.BooleanValue enableTokenOfSol;
        public final ForgeConfigSpec.BooleanValue enableRoseQuartzGeodes;
        public final ForgeConfigSpec.BooleanValue enableBuddingTouch;
        public final ForgeConfigSpec.BooleanValue enableWildNetherWart;
        public final ForgeConfigSpec.BooleanValue enableEndermanGriefing;
        public final ForgeConfigSpec.BooleanValue enableTokenOfLuna;

        // NEW: Ectoplasm / Specter system
        public final ForgeConfigSpec.BooleanValue enableEctoplasmModule;

        // =========================
        // Patrol ward settings
        // =========================
        public final ForgeConfigSpec.IntValue patrolWardRadius;

        // =========================
        // Glow Crystal settings
        // =========================
        public final ForgeConfigSpec.IntValue glowCrystalBaseRadius;
        public final ForgeConfigSpec.DoubleValue glowCrystalYMultiplier;

        // =========================
        // Budding Touch settings
        // =========================
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> additionalBuddingBlocks;

        // =========================
        // Origin Harvest settings
        // =========================
        public final ForgeConfigSpec.DoubleValue originHarvestBaseChance;

        // =========================
        // Ectoplasm settings
        // =========================
        public final ForgeConfigSpec.BooleanValue enableTetheredSpiritSpawns;

        // Eligibility sources (Option A + B)
        public final ForgeConfigSpec.BooleanValue allowMobTypeUndead;
        public final ForgeConfigSpec.BooleanValue allowWhitelistTag;

        // Spawn gating / anti-farm levers
        public final ForgeConfigSpec.BooleanValue requirePlayerKill;

        // Parity spawn values from Random Things
        public final ForgeConfigSpec.IntValue tetheredSpiritLifetimeTicks;       // default 400
        public final ForgeConfigSpec.DoubleValue tetheredSpiritChanceNormal;     // default 0.01
        public final ForgeConfigSpec.DoubleValue tetheredSpiritChanceMoonMult;   // default 2.0
        public final ForgeConfigSpec.DoubleValue tetheredSpiritChanceEndIncrease;// default 0.07

        // Yield rules
        public final ForgeConfigSpec.DoubleValue nonSpectralEctoplasmChance;     // default 0.80
        public final ForgeConfigSpec.DoubleValue spectralBonusChance1;           // default 0.33
        public final ForgeConfigSpec.DoubleValue spectralBonusChance2;           // default 0.33

        //Silk Touch II
        public final ForgeConfigSpec.BooleanValue enableSilkTouchII;

        Common(ForgeConfigSpec.Builder b) {

            b.push("features");

            enablePatrolWards = b
                    .comment("Enable Patrol Wards: prevents illager PATROL spawns within radius of ward blocks.")
                    .define("patrolWards", true);

            enableGlowCrystal = b
                    .comment("Enable Glow Crystal projected lighting (places vanilla minecraft:light blocks in nearby air).")
                    .define("glowCrystal", true);

            enableTokenOfSol = b
                    .comment("Enable Token of Sol: prevents zombification of hoglins/piglins in the overworld.")
                    .define("tokenOfSol", true);

            enableTokenOfLuna = b
                    .comment("Enable Token of Luna: prevents baby animals from groing up.")
                    .define("tokenOfLuna", true);

            enableWildNetherWart = b
                    .comment("Enable Wild Nether Wart world generation.")
                    .define("wildNetherWart", true);

            enableRoseQuartzGeodes = b
                    .comment("Enable Rose Quartz geodes, budding blocks, and crystal growth (requires Biomes O' Plenty).")
                    .define("roseQuartzGeodes", true);

            enableBuddingTouch = b
                    .comment("Enable Budding Touch enchantment: allows harvesting budding blocks with the enchantment.")
                    .define("buddingTouch", true);

            originHarvestBaseChance = b
                    .comment("Base chance (in %) for Origin Harvest to drop a spawn egg per enchantment level",
                            "Level 1 = base%, Level 2 = base%*2, Level 3 = base%*3",
                            "Default: 5.0 (so Level 3 = 15% chance)")
                    .defineInRange("originHarvestBaseChance", 5.0, 0.1, 50.0);

            enableEndermanGriefing = b
                    .comment("Enable Enderman griefing (Endermen picking up/placing blocks).")
                    .define("endermanGriefing", true);

            enableEctoplasmModule = b
                    .comment("Enable Ectoplasm module: Tethered Spirits, ectoplasm drops, and Spectral Sword yield bonuses.")
                    .define("ectoplasm", true);

            enableSilkTouchII = b
                    .comment("Enable Silk Touch II enchantment: allows harvesting spawners at level 2.")
                    .define("silkTouchII", true);

            b.pop();

            b.push("patrol_ward");
            patrolWardRadius = b
                    .comment("Radius (blocks) around warding core/effigy that prevents PATROL spawns.")
                    .defineInRange("radius", 64, 8, 256);
            b.pop();

            b.push("glow_crystal");
            glowCrystalBaseRadius = b
                    .comment("Base radius (blocks) for a stage 1 Glow Crystal.",
                            "Each additional stage multiplies this by the stage number.",
                            "Stage 1 = base, Stage 2 = base×2, Stage 3 = base×3, Stage 4 = base×4.")
                    .defineInRange("baseRadius", 24, 8, 256);

            glowCrystalYMultiplier = b
                    .comment("Vertical range multiplier relative to the horizontal radius.",
                            "Default 0.5 means vertical reach = radius × 0.5.",
                            "Stage 4 at default base 24: horizontal 96, vertical ±48.")
                    .defineInRange("yMultiplier", 0.5, 0.1, 2.0);
            b.pop();

            b.push("budding_touch");
            additionalBuddingBlocks = b
                    .comment("Additional block IDs that Budding Touch should work on.",
                            "Budding Touch automatically works on blocks with 'budding' in their name.",
                            "Add entries here for blocks that don't follow that naming convention.",
                            "Format: 'modid:block_name' (e.g., 'somemod:special_crystal_block')")
                    .defineList("additionalBlocks",
                            Arrays.asList(),
                            obj -> obj instanceof String);
            b.pop();

            // =========================
            // Ectoplasm / Tethered Spirit module
            // =========================
            b.push("ectoplasm");

            enableTetheredSpiritSpawns = b
                    .comment("If true, eligible mob deaths can spawn a Tethered Spirit (parity-inspired behavior).")
                    .define("tetheredSpiritSpawns", true);

            allowMobTypeUndead = b
                    .comment("If true, mobs with MobType.UNDEAD are eligible sources for Tethered Spirit spawns.")
                    .define("allowMobTypeUndead", true);

            allowWhitelistTag = b
                    .comment("If true, entity types in the bcadditions:tethered_spirit_sources tag are also eligible sources.",
                            "Use this to include modded mobs that are undead-ish but not correctly classified as UNDEAD.")
                    .define("allowWhitelistTag", true);

            requirePlayerKill = b
                    .comment("If true, only player kills can spawn Tethered Spirits (prevents passive/automation farming).")
                    .define("requirePlayerKill", true);

            tetheredSpiritLifetimeTicks = b
                    .comment("Parity default from Random Things: 400 ticks (20 seconds).")
                    .defineInRange("spiritLifetimeTicks", 400, 20, 20 * 60 * 10);

            tetheredSpiritChanceNormal = b
                    .comment("Base chance for Tethered Spirit spawn per eligible death.",
                            "Default: 0.15 (15% ->primary ectoplasm souce.")
                    .defineInRange("spiritChanceNormal", 0.15D, 0.0D, 1.0D);

            tetheredSpiritChanceMoonMult = b
                    .comment("Full Moon Multiplier for spirit spawn chance.")
                    .defineInRange("spiritChanceMoonMult", 2.0D, 0.0D, 50.0D);

            tetheredSpiritChanceEndIncrease = b
                    .comment("Additive spawn chance increase after defeating Ender Dragon.")
                    .defineInRange("spiritChanceEndIncrease", 0.1D, 0.0D, 1.0D);

            nonSpectralEctoplasmChance = b
                    .comment("Chance to drop 1 ectoplasm when freeing a Tethered Spirit with a non-Spectral weapon.",
                            "Your design default: 0.80 (80%).")
                    .defineInRange("nonSpectralEctoplasmChance", 0.80D, 0.0D, 1.0D);

            spectralBonusChance1 = b
                    .comment("Additional ectoplasm roll chance when using a Spectral Sword.",
                            "Your design default: 0.33 (33%).")
                    .defineInRange("spectralBonusChance1", 0.33D, 0.0D, 1.0D);

            spectralBonusChance2 = b
                    .comment("Additional ectoplasm roll chance when using a Spectral Sword (second bonus roll).",
                            "Your design default: 0.33 (33%).")
                    .defineInRange("spectralBonusChance2", 0.33D, 0.0D, 1.0D);

            b.pop(); // ectoplasm
        }
    }

    private BCAdditionsConfig() {}
}
