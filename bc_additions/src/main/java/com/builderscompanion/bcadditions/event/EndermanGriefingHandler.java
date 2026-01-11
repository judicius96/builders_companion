package com.builderscompanion.bcadditions.event;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EndermanGriefingHandler {

    private EndermanGriefingHandler() {}

    @SubscribeEvent
    public static void onMobGriefingCheck(EntityMobGriefingEvent event) {
        // If enabled, do nothing and let vanilla gamerule / other mods decide.
        if (BCAdditionsConfig.COMMON.enableEndermanGriefing.get()) return;

        Entity e = event.getEntity();
        if (e instanceof EnderMan) {
            // This event is controlled via result, not cancellation.
            event.setResult(EntityMobGriefingEvent.Result.DENY);
        }
    }
}