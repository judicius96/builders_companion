package com.builderscompanion.bcadditions;

import com.builderscompanion.bcadditions.registry.BCAdditionsRecipes;
import com.builderscompanion.bcadditions.registry.BCAdditionsTags;
import com.builderscompanion.bcadditions.soul.recipe.ModRecipeSerializers;
import com.mojang.logging.LogUtils;
import net.minecraft.tags.TagKey;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Builders Companion: Additions
 *
 * Adds additional content that didn't fit elsewhere.
 *
 * Current Content:
 * - Rose Quartz Geode (Biomes O' Plenty integration)
 * - Glow Crystals (growth chain + projector block)
 *
 * @version 1.0.0
 */
@Mod(BCAdditions.MODID)
public class BCAdditions {
    TagKey<?> unused = BCAdditionsTags.EntityTypes.TETHERED_SPIRIT_SOURCES;

    public static final String MODID = "bc_additions";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BCAdditions() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Registries
        com.builderscompanion.bcadditions.registry.BCAdditionsBlocks.BLOCKS.register(modEventBus);
        com.builderscompanion.bcadditions.registry.BCAdditionsBlocks.ITEMS.register(modEventBus);
        com.builderscompanion.bcadditions.registry.BCAdditionsItems.ITEMS.register(modEventBus);
        com.builderscompanion.bcadditions.registry.BCAdditionsBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        com.builderscompanion.bcadditions.registry.BCAdditionsEnchantments.register(modEventBus);
        BCAdditionsRecipes.register(modEventBus);
        com.builderscompanion.bcadditions.registry.BCAdditionsEntities.ENTITY_TYPES.register(modEventBus);
        com.builderscompanion.bcadditions.registry.BCAdditionsLootModifiers.register(modEventBus);
        ModRecipeSerializers.register(modEventBus);


        // Config + setup
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                com.builderscompanion.bcadditions.config.BCAdditionsConfig.COMMON_SPEC
        );
        modEventBus.addListener(this::commonSetup);

        LOGGER.info("Builders Companion: Additions initializing...");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            com.builderscompanion.bcadditions.boprosequartz.BopRoseQuartz.resolveOrSkip();
            com.builderscompanion.bcadditions.world.BCAdditionsCauldronInteractions.register();
            com.builderscompanion.bcadditions.boprosequartz.BopRoseQuartz.resolveOrSkip();

            if (com.builderscompanion.bcadditions.boprosequartz.BopRoseQuartz.ready()) {
                LOGGER.info("RoseQuartz integration ready: BoP buds/clusters resolved.");
            } else {
                LOGGER.info("RoseQuartz integration not ready: feature will remain inert.");
            }
        });

        LOGGER.info("BC Additions: Common setup scheduled");
    }
}
