package com.builderscompanion.core.registry.tintedliquids;

import com.builderscompanion.core.item.tintedliquids.TintedIceBlockItem;
import com.builderscompanion.core.item.tintedliquids.TintedWaterBucketItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class TintedLiquidsItems {

    // ===== Deferred Register =====

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, "bc_core");

    // ===== Items =====

    public static final RegistryObject<Item> TINTED_WATER_BUCKET = ITEMS.register(
            "tinted_water_bucket",
            () -> new TintedWaterBucketItem(
                    new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)
            )
    );

    public static final RegistryObject<Item> TINTED_ICE = ITEMS.register(
            "tinted_ice",
            () -> new TintedIceBlockItem(
                    TintedLiquidsRegistry.TINTED_ICE_BLOCK.get(),
                    new Item.Properties()
            )
    );

    private TintedLiquidsItems() {}
}