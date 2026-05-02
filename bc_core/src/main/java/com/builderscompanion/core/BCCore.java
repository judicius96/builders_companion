package com.builderscompanion.core;

import com.builderscompanion.core.client.BlockColorHandler;
import com.builderscompanion.core.client.FluidRenderSetup;
import com.builderscompanion.core.registry.tintedliquids.TintedCauldronInteractions;
import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsBlockEntity;
import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsItems;
import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsRegistry;
import com.builderscompanion.core.util.BCLogger;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

import java.util.function.Consumer;

@Mod("bc_core")
public class BCCore {

    public static final String MODID = "bc_core";

    public BCCore() {
        BCLogger.info("Builders Companion Core initializing...");
        final IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        TintedLiquidsRegistry.registerAllTypeIds();
        TintedLiquidsItems.ITEMS.register(modBus);
        TintedLiquidsRegistry.FLUID_TYPES.register(modBus);
        TintedLiquidsRegistry.FLUIDS.register(modBus);
        TintedLiquidsRegistry.BLOCKS.register(modBus);
        TintedLiquidsBlockEntity.BLOCK_ENTITIES.register(modBus);

        modBus.addListener((Consumer<FMLCommonSetupEvent>) this::commonSetup);
        modBus.addListener((Consumer<FMLLoadCompleteEvent>) this::onLoadComplete);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modBus.addListener((Consumer<FMLClientSetupEvent>) FluidRenderSetup::clientSetup);
            modBus.addListener((Consumer<FMLClientSetupEvent>) BlockColorHandler::onClientSetup);
        }

        BCLogger.info("BC Core initialized");
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            BCLogger.info("Builders Companion Core - Common Setup");
            TintedCauldronInteractions.register();
            BCLogger.info("BC-Core initialization complete");
        });
    }

    private void onLoadComplete(FMLLoadCompleteEvent event) {
        event.enqueueWork(() -> {
            BCLogger.info("BC Core: Load complete, populating fluid arrays...");
            TintedLiquidsRegistry.populateArrays();
        });
    }
}