package com.builderscompanion.core.registry.tintedliquids;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class TintedLiquidsBlockEntity {

    // ===== Deferred Register =====

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "bc_core");

    // ===== Registry Entries =====

    public static final RegistryObject<BlockEntityType<TintedWaterCauldronBlockEntity>> TINTED_WATER_CAULDRON_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("tinted_water_cauldron",
                    () -> BlockEntityType.Builder
                            .of(TintedWaterCauldronBlockEntity::new,
                                    TintedLiquidsRegistry.TINTED_CAULDRON_BLOCK.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<TintedIceBlockEntity>> TINTED_ICE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("tinted_ice",
                    () -> BlockEntityType.Builder
                            .of(TintedIceBlockEntity::new,
                                    TintedLiquidsRegistry.TINTED_ICE_BLOCK.get())
                            .build(null));

    // ===== Base Block Entity =====

    // Shared base storing typeId as NBT - inherited by cauldron and ice
    private static abstract class TintedBlockEntity extends BlockEntity {

        private static final String TAG_TYPE_ID = "type_id";
        private int typeId = -1;

        protected TintedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        public int getTypeId() { return typeId; }

        public void setTypeId(int typeId) {
            this.typeId = typeId;
            setChanged();
        }

        public boolean hasTypeId() {
            return typeId >= 0 && typeId < TintedIdRanges.MAX_TYPE_ID;
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.putInt(TAG_TYPE_ID, typeId);
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            typeId = tag.getInt(TAG_TYPE_ID);
        }

        //===== Client Sync =====

        // Called when the chunk is first sent to the client
        @Override
        public CompoundTag getUpdateTag() {
            CompoundTag tag = new CompoundTag();
            tag.putInt(TAG_TYPE_ID, typeId);
            return tag;
        }

        // Called when the block entity data packet is received by the client
        @Override
        public void handleUpdateTag(CompoundTag tag) {
            typeId = tag.getInt(TAG_TYPE_ID);
        }

        // Sends a block entity update packet when setChanged() is called
        @Override
        public ClientboundBlockEntityDataPacket getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }

        // Applies the packet on the client side
        @Override
        public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
            CompoundTag tag = pkt.getTag();
            if (tag != null) {
                typeId = tag.getInt(TAG_TYPE_ID);
                if (level != null) {
                    level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                }
            }
        }
    }
    // ===== Concrete Block Entities =====

    public static class TintedWaterCauldronBlockEntity extends TintedBlockEntity {
        public TintedWaterCauldronBlockEntity(BlockPos pos, BlockState state) {
            super(TINTED_WATER_CAULDRON_BLOCK_ENTITY.get(), pos, state);
        }
    }

    public static class TintedIceBlockEntity extends TintedBlockEntity {
        public TintedIceBlockEntity(BlockPos pos, BlockState state) {
            super(TINTED_ICE_BLOCK_ENTITY.get(), pos, state);
        }
    }
}