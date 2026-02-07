package com.builderscompanion.bcadditions.client;

import com.builderscompanion.bcadditions.BCAdditions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID, value = Dist.CLIENT)
public class ModSourceTooltip {

    private static final int MOD_RGB = 0x888888; // gray

    @SubscribeEvent
    public static void addModLine(ItemTooltipEvent e) {
        ItemStack stack = e.getItemStack();

        // Only tag items from THIS mod
        if (!stack.getItem().builtInRegistryHolder().key().location()
                .getNamespace().equals(BCAdditions.MODID)) return;

        e.getToolTip().add(
                Component.literal("Builders Companion: Additions")
                        .setStyle(Style.EMPTY.withColor(MOD_RGB))
        );
    }
}

