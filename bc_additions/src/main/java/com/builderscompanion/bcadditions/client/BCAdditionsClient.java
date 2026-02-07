package com.builderscompanion.bcadditions.client;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.client.render.TetheredSpiritRenderer;
import com.builderscompanion.bcadditions.registry.BCAdditionsBlocks;
import com.builderscompanion.bcadditions.registry.BCAdditionsEntities;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BCAdditionsClient {

    private BCAdditionsClient() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(BCAdditionsEntities.TETHERED_SPIRIT.get(), TetheredSpiritRenderer::new);
    }

    @SubscribeEvent
    public static void onClientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // Cut Out List
            ItemBlockRenderTypes.setRenderLayer(BCAdditionsBlocks.SMALL_GLOW_BUD.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(BCAdditionsBlocks.MEDIUM_GLOW_BUD.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(BCAdditionsBlocks.LARGE_GLOW_BUD.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(BCAdditionsBlocks.GLOW_CLUSTER.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(BCAdditionsBlocks.GLOW_CRYSTAL_GROWTH.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(BCAdditionsBlocks.LOTUS.get(), RenderType.cutout());


        });
    }
}
