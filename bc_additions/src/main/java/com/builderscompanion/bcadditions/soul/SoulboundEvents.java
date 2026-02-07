package com.builderscompanion.bcadditions.soul;

import com.builderscompanion.bcadditions.BCAdditions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Iterator;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID)
public class SoulboundEvents {

    private static final String STASH_KEY = "bcadditions_soulbound_stash";

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide) return;

        ListTag stash = new ListTag();

        Iterator<ItemEntity> it = e.getDrops().iterator();
        while (it.hasNext()) {
            ItemEntity drop = it.next();
            ItemStack s = drop.getItem();

            if (SoulboundUtil.isSoulbound(s)) {
                CompoundTag saved = new CompoundTag();
                s.save(saved);
                stash.add(saved);
                it.remove(); // prevent drop
            }
        }

        if (!stash.isEmpty()) {
            player.getPersistentData().put(STASH_KEY, stash);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone e) {
        if (!e.isWasDeath()) return;

        CompoundTag oldPD = e.getOriginal().getPersistentData();
        if (oldPD.contains(STASH_KEY, Tag.TAG_LIST)) {
            e.getEntity().getPersistentData().put(STASH_KEY, oldPD.get(STASH_KEY));
        }

        // Give items back immediately on clone (server-side)
        Player newPlayer = e.getEntity();
        if (newPlayer.level().isClientSide) return;

        CompoundTag newPD = newPlayer.getPersistentData();
        if (!newPD.contains(STASH_KEY, Tag.TAG_LIST)) return;

        ListTag stash = newPD.getList(STASH_KEY, Tag.TAG_COMPOUND);
        for (int i = 0; i < stash.size(); i++) {
            ItemStack stack = ItemStack.of(stash.getCompound(i));
            if (stack.isEmpty()) continue;

            if (!newPlayer.getInventory().add(stack)) {
                newPlayer.drop(stack, false);
            }
        }

        newPD.remove(STASH_KEY);
    }
}
