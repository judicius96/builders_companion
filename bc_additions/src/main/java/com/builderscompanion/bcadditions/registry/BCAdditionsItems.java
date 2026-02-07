package com.builderscompanion.bcadditions.registry;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import com.builderscompanion.bcadditions.item.TokenOfSolItem;
import com.builderscompanion.bcadditions.item.EctoplasmItem;
import com.builderscompanion.bcadditions.item.LotusSeedItem;
import com.builderscompanion.bcadditions.item.SpectralAnchorItem;
import com.builderscompanion.bcadditions.item.SpectralIngotItem;
import com.builderscompanion.bcadditions.item.SpectralSwordItem;
import com.builderscompanion.bcadditions.item.LotusBlossomItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = BCAdditions.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class BCAdditionsItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BCAdditions.MODID);

    // Toggle these two booleans to get the behavior you want.
    private static final boolean REQUIRE_SUNLIGHT = true;
    private static final boolean CONSUME_ON_USE = true;

    public static final RegistryObject<Item> TOKEN_OF_SOL = ITEMS.register("token_of_sol",
            () -> new TokenOfSolItem(
                    new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON),
                    REQUIRE_SUNLIGHT,
                    CONSUME_ON_USE
            )
    );

    public static final RegistryObject<Item> LOTUSBLOSSOM =
            ITEMS.register("lotusblossom",
                    () -> new LotusBlossomItem(
                            new Item.Properties()
                                    .stacksTo(16)
                                    .rarity(Rarity.UNCOMMON)
                                    .food(BCAdditionsFoods.LOTUS_BLOSSOM)
                    )
            );

    public static final RegistryObject<Item> ECTOPLASM =
            ITEMS.register("ectoplasm",
                    () -> new EctoplasmItem(
                            new Item.Properties()
                                .stacksTo(16)
                                .rarity(Rarity.RARE)
                    )
            );

    public static final RegistryObject<Item> LOTUSSEEDS =
            ITEMS.register("lotusseeds",
                    () -> new LotusSeedItem(
                            new Item.Properties()
                                    .stacksTo(64)
                                    .rarity(Rarity.EPIC)
                            , () -> BCAdditionsBlocks.LOTUS.get().defaultBlockState()));


    public static final RegistryObject<Item> ILLAGER_HUMERUS = ITEMS.register("illager_humerus",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> SPECTRALINGOT =
            ITEMS.register("spectralingot", () -> new SpectralIngotItem(new Item.Properties()));

    public static final RegistryObject<Item> SPECTRALANCHOR =
            ITEMS.register("spectralanchor",
                    () -> new SpectralAnchorItem(
                            new Item.Properties()
                                    .stacksTo(1)
                                    .rarity(Rarity.UNCOMMON)
                    )
            );

    public static final RegistryObject<Item> SPECTRALSWORD =
            ITEMS.register("spectralsword",
                    () -> new SpectralSwordItem(
                            ToolTiers.SPECTRAL,
                            3,
                            -2.1f,
                            new Item.Properties()
                                    .stacksTo(1)
                                    .rarity(Rarity.RARE)
                    )
            );



    // Optional: add to a creative tab (adjust tab to your pack’s preference)
    @SubscribeEvent
    public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent e) {

        // Tools & Utilities: utility/special items
        if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {

            if (BCAdditionsConfig.COMMON.enableTokenOfSol.get()) {
                e.accept(TOKEN_OF_SOL.get());
            }

            e.accept(SPECTRALANCHOR.get());
        }

        // Ingredients: crafting materials
        if (e.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            e.accept(ECTOPLASM.get());
            e.accept(SPECTRALINGOT.get());
            e.accept(ILLAGER_HUMERUS.get());
            e.accept(LOTUSSEEDS.get());
            e.accept(LOTUSBLOSSOM.get());
        }

        // Combat: weapons
        if (e.getTabKey() == CreativeModeTabs.COMBAT) {
            e.accept(SPECTRALSWORD.get());
        }
    }

    private BCAdditionsItems() {}
}
