package com.builderscompanion.bcadditions.registry;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.block.BuddingGlowCrystalBlock;
import com.builderscompanion.bcadditions.block.GlowCrystalBlock;
import com.builderscompanion.bcadditions.block.BuddingRoseQuartzBlock;
import com.builderscompanion.bcadditions.block.GlowCrystalLightBlock;
import com.builderscompanion.bcadditions.block.IllagerSkullBlock;
import com.builderscompanion.bcadditions.block.WardingCoreBlock;
import com.builderscompanion.bcadditions.block.WardingEffigyBlock;
import com.builderscompanion.bcadditions.item.IllagerSkullItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public final class BCAdditionsBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BCAdditions.MODID);

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BCAdditions.MODID);

    // ===== Glow Crystals =====

    // Projector / utility block (stacking 1–4 + projected lighting via BE)
    public static final RegistryObject<Block> GLOW_CRYSTAL_BLOCK = register(
            "glow_crystal_block",
            () -> new GlowCrystalBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_LIGHT_BLUE)
                            .strength(0.3F)
                            .sound(SoundType.AMETHYST)
                            .noOcclusion()
                            .lightLevel(state -> 15)
                            .pushReaction(PushReaction.DESTROY)
            )
    );

    // Growth source
    public static final RegistryObject<Block> BUDDING_GLOW_CRYSTAL = register(
            "budding_glow_crystal",
            () -> new BuddingGlowCrystalBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_LIGHT_BLUE)
                            .strength(1.5F)
                            .sound(SoundType.AMETHYST)
                            .randomTicks()
                            .requiresCorrectToolForDrops()
                            .lightLevel(state -> 10)
            )
    );

    // Bud stages + cluster (use vanilla AmethystClusterBlock; Forge 1.20.1 ctor is (int,int,Properties))
    public static final RegistryObject<Block> SMALL_GLOW_BUD = register(
            "small_glow_bud",
            () -> new AmethystClusterBlock(
                    4, 3,
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_LIGHT_BLUE)
                            .strength(1.0F)
                            .sound(SoundType.AMETHYST)
                            .noOcclusion()
                            .requiresCorrectToolForDrops()
            )
    );

    public static final RegistryObject<Block> MEDIUM_GLOW_BUD = register(
            "medium_glow_bud",
            () -> new AmethystClusterBlock(
                    5, 4,
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_LIGHT_BLUE)
                            .strength(1.0F)
                            .sound(SoundType.AMETHYST)
                            .noOcclusion()
                            .requiresCorrectToolForDrops()
            )
    );

    public static final RegistryObject<Block> LARGE_GLOW_BUD = register(
            "large_glow_bud",
            () -> new AmethystClusterBlock(
                    7, 5,
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_LIGHT_BLUE)
                            .strength(1.0F)
                            .sound(SoundType.AMETHYST)
                            .noOcclusion()
                            .requiresCorrectToolForDrops()
            )
    );

    public static final RegistryObject<Block> GLOW_CLUSTER = register(
            "glow_cluster",
            () -> new AmethystClusterBlock(
                    9, 7,
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_LIGHT_BLUE)
                            .strength(1.5F)
                            .sound(SoundType.AMETHYST_CLUSTER)
                            .noOcclusion()
                            .requiresCorrectToolForDrops()
            )
    );

    // Item: Glow Shard (the harvest)
    public static final RegistryObject<Item> GLOW_SHARD = ITEMS.register(
            "glow_shard",
            () -> new com.builderscompanion.bcadditions.item.GlowShardItem(new Item.Properties())
    );

    private static RegistryObject<Block> registerBlockOnly(String id, Supplier<Block> blockSupplier) {
        return BLOCKS.register(id, blockSupplier);
    }

    public static final RegistryObject<Block> GLOW_CRYSTAL_GROWTH = registerBlockOnly(
            "glow_crystal_growth",
            () -> new com.builderscompanion.bcadditions.block.GlowCrystalGrowthBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_YELLOW)
                            .noOcclusion()
                            .strength(0.3F)
                            .sound(SoundType.AMETHYST)
                            .lightLevel(s -> switch (s.getValue(
                                    com.builderscompanion.bcadditions.block.GlowCrystalGrowthBlock.STAGE)) {
                                case 4 -> 15;
                                case 3 -> 12;
                                case 2 -> 9;
                                default -> 6;
                            })
            )
    );

    //Glow Crystal Light
    public static final RegistryObject<Block> GLOW_CRYSTAL_LIGHT = register(
            "glow_crystal_light",
            () -> new GlowCrystalLightBlock(
                    BlockBehaviour.Properties.of()
                            .noCollission()
                            .noOcclusion()
                            .lightLevel(state -> 15)
                            .strength(0.0F)
                            .noLootTable()
                            .air()
            )
    );

    // ===== Rose Quartz =====

    public static final RegistryObject<Block> BUDDING_ROSE_QUARTZ = register(
            "budding_rose_quartz",
            () -> new BuddingRoseQuartzBlock(
                    BlockBehaviour.Properties.of()
                            .strength(1.5F)
                            .sound(SoundType.AMETHYST)
                            .randomTicks()
            )
    );

    // ===== Patrol Wards =====

    public static final RegistryObject<Block> WARDING_CORE = register(
            "warding_core",
            () -> new WardingCoreBlock(
                    BlockBehaviour.Properties.of()
                            .strength(2.0F)
                            .sound(SoundType.STONE)
            )
    );

    public static final RegistryObject<Block> WARDING_EFFIGY = register(
            "warding_effigy",
            () -> new WardingEffigyBlock(
                    BlockBehaviour.Properties.of()
                            .strength(1.0F)
                            .sound(SoundType.BONE_BLOCK)
                            .noOcclusion()
            )
    );

    public static final RegistryObject<Block> ILLAGER_SKULL = BLOCKS.register(
            "illager_skull",
            () -> new IllagerSkullBlock(
                    BlockBehaviour.Properties.of()
                            .strength(1.0F)
                            .sound(SoundType.BONE_BLOCK)
                            .noOcclusion()
            )
    );

    public static final RegistryObject<Item> ILLAGER_SKULL_ITEM = ITEMS.register(
            "illager_skull",
            () -> new IllagerSkullItem(
                    new Item.Properties().rarity(Rarity.UNCOMMON)
            )
    );

    // ===== Lotus =====

    public static final RegistryObject<Block> LOTUS = registerBlockOnly(
            "lotus",
            () -> new com.builderscompanion.bcadditions.block.LotusBlock(
                    BlockBehaviour.Properties.of()
                            .noCollission()
                            .randomTicks()
                            .instabreak()
                            .sound(SoundType.CROP)
            )
    );

    private static RegistryObject<Block> register(String id, Supplier<Block> blockSupplier) {
        RegistryObject<Block> reg = BLOCKS.register(id, blockSupplier);
        ITEMS.register(id, () -> new BlockItem(reg.get(), new Item.Properties()));
        return reg;
    }

    @Mod.EventBusSubscriber(modid = BCAdditions.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class CreativeTabHook {
        @SubscribeEvent
        public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent e) {
            if (e.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
                e.accept(WARDING_CORE.get().asItem());
                e.accept(WARDING_EFFIGY.get().asItem());
                e.accept(ILLAGER_SKULL.get().asItem());
            }
            if (e.getTabKey() == CreativeModeTabs.INGREDIENTS) {
                e.accept(GLOW_SHARD.get());
            }
            if (e.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
                e.accept(SMALL_GLOW_BUD.get());
                e.accept(MEDIUM_GLOW_BUD.get());
                e.accept(LARGE_GLOW_BUD.get());
                e.accept(GLOW_CLUSTER.get());
                e.accept(GLOW_CRYSTAL_BLOCK.get());
                e.accept(BUDDING_GLOW_CRYSTAL.get());
                e.accept(BUDDING_ROSE_QUARTZ.get());
            }
            if (e.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
                e.accept(GLOW_CRYSTAL_BLOCK.get());
            }
        }
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }

    private BCAdditionsBlocks() {}
}