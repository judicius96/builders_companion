package com.builderscompanion.core.client;

import com.builderscompanion.core.api.TintedLiquidProviderRegistry;
import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsBlockEntity;
import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsRegistry;
import net.minecraft.client.Minecraft;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class BlockColorHandler {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            var blockColors = Minecraft.getInstance().getBlockColors();

            // Tinted cauldron - tintindex 0 is the liquid surface in the vanilla cauldron models
            blockColors.register(
                    (state, level, pos, tintIndex) -> {
                        if (tintIndex != 0 || level == null || pos == null) return -1;
                        if (level.getBlockEntity(pos) instanceof TintedLiquidsBlockEntity.TintedWaterCauldronBlockEntity be && be.hasTypeId()) {
                            return TintedLiquidProviderRegistry.getRgbColor(be.getTypeId()) | 0xFF000000;
                        }
                        return -1;
                    },
                    TintedLiquidsRegistry.TINTED_CAULDRON_BLOCK.get()
            );

            // Tinted ice - tintindex 0 on all faces of the ice model
            blockColors.register(
                    (state, level, pos, tintIndex) -> {
                        if (tintIndex != 0 || level == null || pos == null) return -1;
                        if (level.getBlockEntity(pos) instanceof TintedLiquidsBlockEntity.TintedIceBlockEntity be && be.hasTypeId()) {
                            return TintedLiquidProviderRegistry.getRgbColor(be.getTypeId()) | 0xFF000000;
                        }
                        return -1;
                    },
                    TintedLiquidsRegistry.TINTED_ICE_BLOCK.get()
            );
        });
    }
}