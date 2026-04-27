package com.builderscompanion.bcadditions.blockentity;

import com.builderscompanion.bcadditions.block.GlowCrystalGrowthBlock;
import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import com.builderscompanion.bcadditions.registry.BCAdditionsBlockEntities;
import com.builderscompanion.bcadditions.registry.BCAdditionsBlocks;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class GlowCrystalBlockEntity extends BlockEntity {

    private static final int TICK_RATE = 1;
    private static final int MIN_LIGHT_LEVEL = 8;

    private final LongOpenHashSet childLights = new LongOpenHashSet();
    private int ticks;
    private boolean scanComplete = false;
    private int cachedStage = -1;
    private int consecutiveFailures = 0;
    private long spreadStartTime = -1;

    public GlowCrystalBlockEntity(BlockPos pos, BlockState state) {
        super(BCAdditionsBlockEntities.GLOW_CRYSTAL_BE.get(), pos, state);
    }

    private void sendDebug(String msg) {
        this.level.players().forEach(player -> {
            if (player.blockPosition().distSqr(this.worldPosition) < 1024) {
                player.sendSystemMessage(Component.literal("[GlowCrystal] " + msg));
            }
        });
    }

    public void tick() {
        if (!this.level.isClientSide && ++this.ticks % TICK_RATE == 0) {

            if (!BCAdditionsConfig.COMMON.enableGlowCrystal.get()) return;

            BlockState state = this.level.getBlockState(this.worldPosition);
            int stage = state.getValue(GlowCrystalGrowthBlock.STAGE);
            boolean ceiling = state.getValue(GlowCrystalGrowthBlock.CEILING);

            int maxLights = stage * stage * 16;
            int baseRadius = BCAdditionsConfig.COMMON.glowCrystalBaseRadius.get();
            int radius = baseRadius * stage;
            int verticalRange = (int) Math.round(radius * BCAdditionsConfig.COMMON.glowCrystalYMultiplier.get());
            if (verticalRange < 1) verticalRange = 1;
            int failureLimit = maxLights * (radius / 2);

            if (this.cachedStage != stage) {
                this.removeChildLights();
                this.cachedStage = stage;
                this.scanComplete = false;
                this.consecutiveFailures = 0;
                this.spreadStartTime = -1;
                this.setChanged();
            }

            if (this.scanComplete) return;

            if (this.spreadStartTime == -1) {
                this.spreadStartTime = this.level.getGameTime();
                sendDebug("Crystal at " + this.worldPosition + " starting light spread.");
            }

            if (this.childLights.size() >= maxLights) {
                this.scanComplete = true;
                this.setChanged();
                long elapsed = (this.level.getGameTime() - this.spreadStartTime) / 20;
                sendDebug("Crystal at " + this.worldPosition + " done — hit max lights. Placed " + this.childLights.size() + " lights in " + elapsed + "s.");
                return;
            }

            if (this.consecutiveFailures >= failureLimit) {
                this.scanComplete = true;
                this.setChanged();
                long elapsed = (this.level.getGameTime() - this.spreadStartTime) / 20;
                sendDebug("Crystal at " + this.worldPosition + " done — hit failure limit. Placed " + this.childLights.size() + " lights in " + elapsed + "s.");
                return;
            }

            int dx = this.level.getRandom().nextIntBetweenInclusive(-radius, radius);
            int dz = this.level.getRandom().nextIntBetweenInclusive(-radius, radius);

            if ((long) dx * dx + (long) dz * dz > (long) radius * radius) return;

            int x = this.worldPosition.getX() + dx;
            int z = this.worldPosition.getZ() + dz;

            for (int i = 0; i <= verticalRange; i++) {
                for (int sign : new int[]{1, -1}) {
                    if (i == 0 && sign == -1) continue;

                    int y = this.worldPosition.getY() + (i * sign);
                    BlockPos targetPos = new BlockPos(x, y, z);

                    if (!this.level.isLoaded(targetPos)) continue;
                    BlockState targetState = this.level.getBlockState(targetPos);
                    if (!targetState.isAir() && !targetState.is(net.minecraft.world.level.block.Blocks.WATER)) continue;

                    BlockPos anchorPos = ceiling ? targetPos.above() : targetPos.below();
                    if (this.level.getBlockState(anchorPos).isAir()) continue;

                    if (this.level.getBrightness(LightLayer.BLOCK, targetPos) >= MIN_LIGHT_LEVEL) {
                        this.consecutiveFailures++;
                        return;
                    }

                    long packed = targetPos.asLong();
                    if (this.childLights.contains(packed)) {
                        this.consecutiveFailures++;
                        return;
                    }
                    boolean isWater = targetState.is(net.minecraft.world.level.block.Blocks.WATER);
                    BlockState lightState = BCAdditionsBlocks.GLOW_CRYSTAL_LIGHT.get().defaultBlockState()
                            .setValue(BlockStateProperties.WATERLOGGED, isWater);
                    if (this.level.setBlock(targetPos, lightState, 3)) {
                        this.childLights.add(packed);
                        this.consecutiveFailures = 0;
                        this.setChanged();
                    }
                    return;
                }
            }
        }
    }

    public static <T extends BlockEntity> void tickServer(Level level, BlockPos pos, BlockState state, T blockEntity) {
        if (blockEntity instanceof GlowCrystalBlockEntity be) {
            be.tick();
        }
    }

    public void removeChildLights() {
        if (this.level == null || this.level.isClientSide) return;

        for (long packed : this.childLights) {
            BlockPos p = BlockPos.of(packed);
            if (!this.level.isLoaded(p)) continue;
            if (this.level.getBlockState(p).is(BCAdditionsBlocks.GLOW_CRYSTAL_LIGHT.get())) {
                this.level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }
        }
        this.childLights.clear();
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLongArray("PlacedLights", this.childLights.toLongArray());
        tag.putInt("CachedStage", this.cachedStage);
        tag.putInt("Ticks", this.ticks);
        tag.putBoolean("ScanComplete", this.scanComplete);
        tag.putInt("ConsecutiveFailures", this.consecutiveFailures);
        tag.putLong("SpreadStartTime", this.spreadStartTime);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.childLights.clear();
        for (long v : tag.getLongArray("PlacedLights")) this.childLights.add(v);
        this.cachedStage = tag.getInt("CachedStage");
        this.ticks = tag.getInt("Ticks");
        this.scanComplete = tag.getBoolean("ScanComplete");
        this.consecutiveFailures = tag.getInt("ConsecutiveFailures");
        this.spreadStartTime = tag.getLong("SpreadStartTime");
    }
}