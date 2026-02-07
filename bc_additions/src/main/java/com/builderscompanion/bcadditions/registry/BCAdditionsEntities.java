package com.builderscompanion.bcadditions.registry;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.entity.TetheredSpiritEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class BCAdditionsEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BCAdditions.MODID);

    public static final RegistryObject<EntityType<TetheredSpiritEntity>> TETHERED_SPIRIT =
            ENTITY_TYPES.register("tethered_spirit",
                    () -> EntityType.Builder.<TetheredSpiritEntity>of(TetheredSpiritEntity::new, MobCategory.MISC)
                            .sized(0.6F, 0.6F)
                            .clientTrackingRange(8)
                            .updateInterval(1)
                            .build("tethered_spirit")
            );

    private BCAdditionsEntities() {}

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent e) {
        e.put(TETHERED_SPIRIT.get(), Mob.createMobAttributes().build());
    }
}
