package com.builderscompanion.bcadditions.enchantment;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import com.builderscompanion.bcadditions.registry.BCAdditionsEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SilkTouchIIHandler {

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!BCAdditionsConfig.COMMON.enableSilkTouchII.get()) return;
        if (event.getPlayer() == null) return;

        BlockState state = event.getState();
        if (!state.is(Blocks.SPAWNER)) return;

        ItemStack tool = event.getPlayer().getMainHandItem();
        int level = tool.getEnchantmentLevel(BCAdditionsEnchantments.SILK_TOUCH_II.get());

        if (level < 2) return;

        Level world = (Level) event.getLevel();
        BlockPos pos = event.getPos();

        ItemStack drop = new ItemStack(Blocks.SPAWNER);
        ItemEntity itemEntity = new ItemEntity(world,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                drop);
        world.addFreshEntity(itemEntity);

        world.removeBlock(pos, false);
        event.setCanceled(true);
    }
}