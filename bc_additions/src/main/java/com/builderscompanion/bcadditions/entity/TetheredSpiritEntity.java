package com.builderscompanion.bcadditions.entity;

import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import com.builderscompanion.bcadditions.registry.BCAdditionsItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.player.Player;

public class TetheredSpiritEntity extends FlyingMob {

    // ---------------- Sync data ----------------

    private static final EntityDataAccessor<Boolean> FREED =
            SynchedEntityData.defineId(TetheredSpiritEntity.class, EntityDataSerializers.BOOLEAN);

    // ---------------- Tuning ----------------

    // Fade-out duration after being freed
    private static final int FADE_TICKS = 40;

    // Hard lifespan cap (ticks) even if player ignores it
    private static final int MAX_LIFE = 200;

    // Hitbox size
    private static final EntityDimensions HITBOX = EntityDimensions.scalable(0.6F, 0.9F);

    // Orbit tuning
    private static final double ORBIT_RADIUS = 0.35;
    private static final double ORBIT_SPEED = 0.08;
    private static final double BOB_SPEED = 0.15;
    private static final double BOB_HEIGHT = 0.05;

    // ---------------- State ----------------

    private int freedAge = 0;

    // Anchor point (death location)
    private double anchorX;
    private double anchorY;
    private double anchorZ;

    private double orbitAngle = 0.0;

    public TetheredSpiritEntity(EntityType<? extends FlyingMob> type, Level level) {
        super(type, level);

        // Always floats
        this.setNoGravity(true);

        // Tangible BEFORE freed, intangible AFTER freed (we enforce in tick)
        this.noPhysics = false;

        this.setSilent(true);
        this.xpReward = 0;

        // Make it easy to see at night
        this.setGlowingTag(true);

        // No drifting
        this.setDeltaMovement(0, 0, 0);

        this.refreshDimensions();
    }

    // Call this after spawn to lock orbit to death location
    public void setAnchor(double x, double y, double z) {
        this.anchorX = x;
        this.anchorY = y;
        this.anchorZ = z;
    }

    @Override
    public void setPos(double x, double y, double z) {
        super.setPos(x, y, z);

        // Initialize anchor on first setPos (if not already set)
        if (anchorX == 0.0 && anchorY == 0.0 && anchorZ == 0.0) {
            this.anchorX = x;
            this.anchorY = y;
            this.anchorZ = z;
        }
    }

    public boolean isFreed() {
        return this.entityData.get(FREED);
    }

    private void setFreed(boolean freed) {
        this.entityData.set(FREED, freed);
    }

    /**
     * 0..1 alpha for renderer (1 = fully visible).
     * If you are using this in a renderer, call entity.getRenderAlpha().
     */
    public float getRenderAlpha() {
        if (!isFreed()) return 1.0f;
        float t = freedAge / (float) FADE_TICKS;
        return Mth.clamp(1.0f - t, 0.0f, 1.0f);
    }

    // ---------------- Synched data ----------------

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FREED, false);
    }

    // ---------------- Hitbox / targetability ----------------

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return HITBOX;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
        // no-op
    }

    // ---------------- Behavior ----------------

    @Override
    public void tick() {
        super.tick();

        // Always float
        this.setNoGravity(true);

        // Tangible before freed, intangible after freed
        this.noPhysics = isFreed();

        // Orbit while tethered
        if (!isFreed()) {
            updateOrbit();
        }

        // Kill residual motion
        this.setDeltaMovement(0, 0, 0);

        // Fade/discard after freed
        if (isFreed()) {
            freedAge++;
            if (!this.level().isClientSide && freedAge >= FADE_TICKS) {
                this.discard();
                return;
            }
        }

        // Hard lifespan cap
        if (!this.level().isClientSide && this.tickCount >= MAX_LIFE) {
            this.discard();
        }
    }

    private void updateOrbit() {
        orbitAngle += ORBIT_SPEED;
        if (orbitAngle > Mth.TWO_PI) orbitAngle -= Mth.TWO_PI;

        double x = anchorX + Math.cos(orbitAngle) * ORBIT_RADIUS;
        double z = anchorZ + Math.sin(orbitAngle) * ORBIT_RADIUS;
        double y = anchorY + Math.sin(this.tickCount * BOB_SPEED) * BOB_HEIGHT;

        this.setPos(x, y, z);
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    /**
     * One hit "frees" the spirit.
     * Tangibility isn't a concern beyond allowing it to be struck pre-freed.
     */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide) return true;

        if (isFreed()) {
            return true; // already freed, ignore
        }

        Entity attacker = source.getEntity();
        if (attacker instanceof LivingEntity living) {
            free(living);
        } else {
            // If something else hit it, still free it (optional behavior)
            free(null);
        }

        return true;
    }

    private void free(LivingEntity freer) {
        this.setFreed(true);
        this.freedAge = 0;
        this.setGlowingTag(false);

        // Sound effect
        this.level().playSound(
                null,
                this.blockPosition(),
                SoundEvents.SOUL_ESCAPE,
                SoundSource.HOSTILE,
                0.8f,
                1.1f + (this.random.nextFloat() * 0.2f)
        );

        // Drop ectoplasm
        if (!this.level().isClientSide && freer instanceof Player player) {
            dropEctoplasm((ServerLevel) this.level(), player);
        }
    }

    // ---------------- Ectoplasm Drops ------------
    private void dropEctoplasm(ServerLevel level, Player player) {
        if (!BCAdditionsConfig.COMMON.enableEctoplasmModule.get()) return;

        boolean spectral = player.getMainHandItem().is(BCAdditionsItems.SPECTRALSWORD.get());

        int drops = 0;
        if (spectral) {
            drops = 1; // guaranteed
            double b1 = BCAdditionsConfig.COMMON.spectralBonusChance1.get();
            double b2 = BCAdditionsConfig.COMMON.spectralBonusChance2.get();
            if (level.random.nextDouble() < b1) drops++;
            if (level.random.nextDouble() < b2) drops++;
        } else {
            double p = BCAdditionsConfig.COMMON.nonSpectralEctoplasmChance.get();
            if (level.random.nextDouble() < p) drops = 1;
        }

        if (drops <= 0) return;

        ItemStack ecto = new ItemStack(BCAdditionsItems.ECTOPLASM.get(), drops);
        ItemEntity item = new ItemEntity(level, this.getX(), this.getY() + 0.25, this.getZ(), ecto);
        level.addFreshEntity(item);
    }


    // ---------------- Persistence ----------------

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Freed", isFreed());
        tag.putInt("FreedAge", freedAge);

        tag.putDouble("AnchorX", anchorX);
        tag.putDouble("AnchorY", anchorY);
        tag.putDouble("AnchorZ", anchorZ);

        tag.putDouble("OrbitAngle", orbitAngle);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        setFreed(tag.getBoolean("Freed"));
        freedAge = tag.getInt("FreedAge");

        anchorX = tag.getDouble("AnchorX");
        anchorY = tag.getDouble("AnchorY");
        anchorZ = tag.getDouble("AnchorZ");

        orbitAngle = tag.getDouble("OrbitAngle");

        // Re-assert rules
        this.setNoGravity(true);
        this.noPhysics = isFreed();
        this.setGlowingTag(true);

        this.refreshDimensions();
    }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty,
            MobSpawnType reason,
            net.minecraft.world.entity.SpawnGroupData data,
            CompoundTag tag
    ) {
        var out = super.finalizeSpawn(level, difficulty, reason, data, tag);

        // Re-assert rules
        this.setNoGravity(true);
        this.noPhysics = isFreed();
        this.setGlowingTag(true);

        this.refreshDimensions();

        return out;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return true;
    }
}
