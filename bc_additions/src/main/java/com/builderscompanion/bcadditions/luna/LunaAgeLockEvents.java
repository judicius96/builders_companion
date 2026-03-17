package com.builderscompanion.bcadditions.luna;

import com.builderscompanion.bcadditions.BCAdditions;
import net.minecraft.world.entity.AgeableMob;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID)
public final class LunaAgeLockEvents {
    private LunaAgeLockEvents() {}

    // Clamp once per second
    private static final int CLAMP_INTERVAL_TICKS = 20;

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        var entity = event.getEntity();
        if (entity.level().isClientSide) return;

        // Only check every N ticks per entity
        if ((entity.tickCount % CLAMP_INTERVAL_TICKS) != 0) return;

        if (!(entity instanceof AgeableMob ageable)) return;
        if (!entity.getPersistentData().getBoolean(LunaAgeLock.TAG_AGE_LOCKED)) return;

        // Clamp back to baby age if vanilla has incremented it
        if (ageable.getAge() > LunaAgeLock.LOCKED_BABY_AGE) {
            ageable.setAge(LunaAgeLock.LOCKED_BABY_AGE);
        }
    }
}
