package com.builderscompanion.bcadditions.world;

//DEPRECATED

import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;

public final class GlowCrystalLightProjector {

    private GlowCrystalLightProjector() {}

    public static LongArrayList buildCandidatePositions(BlockPos origin, int minRadius, int maxRadius, int step) {
        LongArrayList out = new LongArrayList();

        int ox = origin.getX();
        int oy = origin.getY();
        int oz = origin.getZ();

        int minR2 = minRadius * minRadius;
        int maxR2 = maxRadius * maxRadius;

        for (int dx = -maxRadius; dx <= maxRadius; dx += step) {
            for (int dy = -maxRadius; dy <= maxRadius; dy += step) {
                for (int dz = -maxRadius; dz <= maxRadius; dz += step) {
                    int d2 = dx * dx + dy * dy + dz * dz;
                    if (d2 < minR2 || d2 > maxR2) continue;
                    out.add(new BlockPos(ox + dx, oy + dy, oz + dz).asLong());
                }
            }
        }

        return out;
    }
}