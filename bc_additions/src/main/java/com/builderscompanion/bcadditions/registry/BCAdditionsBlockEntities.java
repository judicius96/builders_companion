package com.builderscompanion.bcadditions.registry;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.blockentity.GlowCrystalBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BCAdditionsBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BCAdditions.MODID);

    public static final RegistryObject<BlockEntityType<GlowCrystalBlockEntity>> GLOW_CRYSTAL_BE =
            BLOCK_ENTITIES.register("glow_crystal",
                    () -> BlockEntityType.Builder.of(
                            GlowCrystalBlockEntity::new,
                            BCAdditionsBlocks.GLOW_CRYSTAL_GROWTH.get()
                    ).build(null)
            );

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }

    private BCAdditionsBlockEntities() {}
}
