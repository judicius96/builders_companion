package com.builderscompanion.bcadditions.config;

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

        // =========================
        // Patrol ward settings
        // =========================
        public final ForgeConfigSpec.IntValue patrolWardRadius;

        // =========================
        // Glow Crystal settings
        // =========================
        public final ForgeConfigSpec.IntValue glowCrystalMaxLights;
        public final ForgeConfigSpec.IntValue glowCrystalLightsPerTick;

        // =========================
        // Budding Touch settings
        // =========================
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> additionalBuddingBlocks;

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

            enableWildNetherWart = b
                    .comment("Enable Wild Nether Wart world generation.")
                    .define("wildNetherWart", true);

            enableRoseQuartzGeodes = b
                    .comment("Enable Rose Quartz geodes, budding blocks, and crystal growth (requires Biomes O' Plenty).")
                    .define("roseQuartzGeodes", true);

            enableBuddingTouch = b
                    .comment("Enable Budding Touch enchantment: allows harvesting budding blocks with the enchantment.")
                    .define("buddingTouch", true);

            enableEndermanGriefing = b
                    .comment("Enable Enderman griefing (Endermen picking up/placing blocks).")
                    .define("endermanGriefing", true);

            b.pop();

            b.push("patrol_ward");
            patrolWardRadius = b
                    .comment("Radius (blocks) around warding core/effigy that prevents PATROL spawns.")
                    .defineInRange("radius", 64, 8, 256);
            b.pop();

            b.push("glow_crystal");
            glowCrystalMaxLights = b
                    .comment("Maximum number of minecraft:light blocks a single Glow Crystal can maintain at once.")
                    .defineInRange("maxLights", 350, 0, 50000);

            glowCrystalLightsPerTick = b
                    .comment("How many minecraft:light blocks a Glow Crystal can place per server tick cycle.")
                    .defineInRange("lightsPerTick", 25, 0, 2000);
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
        }
    }

    private BCAdditionsConfig() {}
}