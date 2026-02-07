package com.builderscompanion.bcadditions.client;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.soul.SoulboundUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID, value = Dist.CLIENT)
public class SoulboundTooltip {

    // RGB color — change this to whatever you want
    private static final int SOULBOUND_RGB = 0x66E0FF; // soft cyan

    @SubscribeEvent
    public static void addTooltip(ItemTooltipEvent e) {
        ItemStack stack = e.getItemStack();

        if (SoulboundUtil.isSoulbound(stack)) {
            e.getToolTip().add(
                    Component.literal("Soulbound")
                            .setStyle(Style.EMPTY.withColor(SOULBOUND_RGB).withBold(true))
            );
        }
    }
}
