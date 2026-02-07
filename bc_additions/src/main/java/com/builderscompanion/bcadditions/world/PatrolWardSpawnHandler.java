package com.builderscompanion.bcadditions.world;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PatrolWardSpawnHandler {

    // Blocks that count as patrol wards go into this tag.
    private static final TagKey<Block> PATROL_WARDS = TagKey.create(
            net.minecraft.core.registries.Registries.BLOCK,
            new ResourceLocation(BCAdditions.MODID, "patrol_wards")
    );

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn e) {
        // Config toggle (module on/off)
        if (!BCAdditionsConfig.COMMON.enablePatrolWards.get()) return;

        Mob mob = e.getEntity();

        // Exploit-proofing: only block RANDOM PATROLS
        if (e.getSpawnType() != MobSpawnType.PATROL) return;

        // Keep conservative: pillagers (and optionally any illager if you want broader coverage)
        if (!isPatrolMob(mob)) return;

        Level level = mob.level();
        if (level.isClientSide) return;

        int r = BCAdditionsConfig.COMMON.patrolWardRadius.get();
        if (r <= 0) return;

        if (hasWardInRange(level, mob.blockPosition(), r)) {
            e.setCanceled(true);
        }
    }

    private static boolean isPatrolMob(Mob mob) {
        // Most patrols are pillagers; this is safest.
        if (mob instanceof Pillager) return true;

        // If you want to catch modded patrol illagers, loosen this:
        return mob instanceof AbstractIllager;
    }

    private static boolean hasWardInRange(Level level, BlockPos origin, int radius) {
        int r2 = radius * radius;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();

        // Sphere-ish scan around the spawn position.
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if ((dx * dx + dy * dy + dz * dz) > r2) continue;

                    m.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    BlockState st = level.getBlockState(m);

                    if (st.is(PATROL_WARDS)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private PatrolWardSpawnHandler() {}
}
