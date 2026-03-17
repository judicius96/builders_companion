package com.builderscompanion.bcadditions.registry;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

public class ConfigEnabledCondition implements ICondition {

    public static final ResourceLocation ID =
            new ResourceLocation(BCAdditions.MODID, "config_enabled");

    private final String key;

    public ConfigEnabledCondition(String key) {
        this.key = key;
    }

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public boolean test(ICondition.IContext context) {
        return switch (key) {
            case "tokenOfSol" ->
                    BCAdditionsConfig.COMMON.enableTokenOfSol.get();

            case "tokenOfLuna" ->
                    BCAdditionsConfig.COMMON.enableTokenOfLuna.get();

            case "wildNetherWart" ->
                    BCAdditionsConfig.COMMON.enableWildNetherWart.get();

            case "endermanGriefing" ->
                    BCAdditionsConfig.COMMON.enableEndermanGriefing.get();

            case "roseQuartzGeodes" ->
                    BCAdditionsConfig.COMMON.enableRoseQuartzGeodes.get();

            // Unknown key = feature disabled (fail closed)
            default -> false;
        };
    }

    // =========================
    // Serializer
    // =========================
    public static class Serializer implements IConditionSerializer<ConfigEnabledCondition> {

        @Override
        public void write(JsonObject json, ConfigEnabledCondition value) {
            json.addProperty("key", value.key);
        }

        @Override
        public ConfigEnabledCondition read(JsonObject json) {
            return new ConfigEnabledCondition(json.get("key").getAsString());
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    }
}
