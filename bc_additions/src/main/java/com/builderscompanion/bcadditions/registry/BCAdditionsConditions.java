package com.builderscompanion.bcadditions.registry;

import com.builderscompanion.bcadditions.BCAdditions;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class BCAdditionsConditions {

    private static boolean registered = false;

    private BCAdditionsConditions() {}

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        // register exactly once
        if (registered) return;
        registered = true;

        event.enqueueWork(() ->
                CraftingHelper.register(new ConfigEnabledCondition.Serializer())
        );
    }
}
