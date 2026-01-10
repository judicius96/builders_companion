package com.builderscompanion.bcadditions.registry;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import com.builderscompanion.additions.item.TokenOfSolItem;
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
            () -> BCAdditionsConfig.COMMON.enableTokenOfSol.get()
                    ? new TokenOfSolItem(
                    new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON),
                    REQUIRE_SUNLIGHT,
                    CONSUME_ON_USE
            )
                    : new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> ILLAGER_HUMERUS = ITEMS.register("illager_humerus",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> ILLAGER_SKULL = ITEMS.register("illager_skull",
            () -> new Item(new Item.Properties()));

    // Optional: add to a creative tab (adjust tab to your pack’s preference)
    @SubscribeEvent
    public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {

            // Only show the token if enabled (so we don't display the placeholder item)
            if (BCAdditionsConfig.COMMON.enableTokenOfSol.get()) {
                e.accept(TOKEN_OF_SOL.get());
            }

            e.accept(ILLAGER_HUMERUS.get());
            e.accept(ILLAGER_SKULL.get());
        }
    }

    private BCAdditionsItems() {}
}
