package com.builderscompanion.bcadditions.registry;

import com.builderscompanion.bcadditions.BCAdditions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public final class BCAdditionsTags {

    public static final class EntityTypes {
        public static final TagKey<EntityType<?>> TETHERED_SPIRIT_SOURCES =
                TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(BCAdditions.MODID, "tethered_spirit_sources"));
        private EntityTypes() {}
    }

    private BCAdditionsTags() {}
}
