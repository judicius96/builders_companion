package com.builderscompanion.bcadditions.blockentity;

import com.builderscompanion.bcadditions.block.GlowCrystalGrowthBlock;
import com.builderscompanion.bcadditions.registry.BCAdditionsBlockEntities;
import com.builderscompanion.bcadditions.world.GlowCrystalLightProjector;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class GlowCrystalBlockEntity extends BlockEntity {

    // Hardcoded performance controls (for now)
    private static final int PROJECT_EVERY_TICKS = 5;
    private static final int MAX_LIGHTS = 500;
    private static final int LIGHTS_PER_RUN = 25;
    private static final int GRID_STEP = 8;

    private final LongOpenHashSet placedLights = new LongOpenHashSet();

    private LongArrayList candidates = new LongArrayList();
    private int scanIndex = 0;
    private boolean scanComplete = false;

    private int cachedCount = -1;
    private int cachedRadius = -1;
    private int cachedStep = -1;

    public GlowCrystalBlockEntity(BlockPos pos, BlockState state) {
        super(BCAdditionsBlockEntities.GLOW_CRYSTAL_BE.get(), pos, state);
    }

    public static void tickServer(Level level, BlockPos pos, BlockState state, GlowCrystalBlockEntity be) {
        if (level.isClientSide) return;

        if ((level.getGameTime() % PROJECT_EVERY_TICKS) != 0) return;

        int stage = state.getValue(GlowCrystalGrowthBlock.STAGE);

        // If stage changed, reset scan to allow new ring placement
        if (be.cachedCount != stage) {
            be.scanComplete = false;
            be.scanIndex = 0;
        }

        // If scan is complete, stop ticking
        if (be.scanComplete) return;

        int radius = radiusForStage(stage);
        int step = GRID_STEP;

        if (MAX_LIGHTS <= 0 || LIGHTS_PER_RUN <= 0) return;
        if (be.placedLights.size() >= MAX_LIGHTS) {
            be.scanComplete = true;
            return;
        }

        if (be.cachedCount != stage || be.cachedRadius != radius || be.cachedStep != step || be.candidates.isEmpty()) {
            // Calculate min and max radius based on stage
            int minRadius = (stage - 1) * 24;
            int maxRadius = stage * 24;

            System.out.println("Stage: " + stage + ", MinR: " + minRadius + ", MaxR: " + maxRadius + ", Candidates: " + be.candidates.size() + ", ScanComplete: " + be.scanComplete);

            be.candidates = GlowCrystalLightProjector.buildCandidatePositions(pos, minRadius, maxRadius, step);
            be.scanIndex = 0;
            be.scanComplete = false;
            be.cachedCount = stage;
            be.cachedRadius = radius;
            be.cachedStep = step;
            be.setChanged();
        }

        int placedThisRun = 0;
        int safety = be.candidates.size();

        while (placedThisRun < LIGHTS_PER_RUN && be.placedLights.size() < MAX_LIGHTS && safety-- > 0) {
            if (be.scanIndex >= be.candidates.size()) {
                be.scanComplete = true;
                be.setChanged();
                break;
            }

            long packed = be.candidates.getLong(be.scanIndex++);

            if (be.placedLights.contains(packed)) continue;

            BlockPos target = BlockPos.of(packed);

            if (!level.isLoaded(target)) continue;
            if (!level.getBlockState(target).isAir()) continue;

            if (hasLightInColumn(be.placedLights, target)) continue;

            level.setBlock(target, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15), 3);
            be.placedLights.add(packed);
            placedThisRun++;
        }

        if (placedThisRun > 0) be.setChanged();
    }

    // Check if there's already a light at this X/Z position (any Y level)
    private static boolean hasLightInColumn(LongOpenHashSet placedLights, BlockPos target) {
        int x = target.getX();
        int z = target.getZ();

        for (long packed : placedLights) {
            BlockPos existing = BlockPos.of(packed);
            if (existing.getX() == x && existing.getZ() == z) {
                return true;  // Light already exists in this column
            }
        }
        return false;
    }

    public void cleanupProjectedLights() {
        if (this.level == null || this.level.isClientSide) return;

        for (long packed : this.placedLights) {
            BlockPos p = BlockPos.of(packed);
            if (!this.level.isLoaded(p)) continue;

            if (this.level.getBlockState(p).is(Blocks.LIGHT)) {
                this.level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            }
        }
        this.placedLights.clear();
        this.setChanged();
    }

    private static int radiusForStage(int stage) {
        return switch (stage) {
            case 2 -> 48;
            case 3 -> 72;
            case 4 -> 96;
            default -> 24;
        };
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLongArray("PlacedLights", this.placedLights.toLongArray());
        tag.putInt("ScanIndex", this.scanIndex);
        tag.putBoolean("ScanComplete", this.scanComplete);
        tag.putInt("CachedCount", this.cachedCount);
        tag.putInt("CachedRadius", this.cachedRadius);
        tag.putInt("CachedStep", this.cachedStep);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.placedLights.clear();
        for (long v : tag.getLongArray("PlacedLights")) this.placedLights.add(v);
        this.scanIndex = tag.getInt("ScanIndex");
        this.scanComplete = tag.getBoolean("ScanComplete");
        this.cachedCount = tag.getInt("CachedCount");
        this.cachedRadius = tag.getInt("CachedRadius");
        this.cachedStep = tag.getInt("CachedStep");
    }
}