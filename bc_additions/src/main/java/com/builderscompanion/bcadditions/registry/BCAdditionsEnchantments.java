package com.builderscompanion.bcadditions.registry;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.enchantment.BuddingTouchEnchantment;
import com.builderscompanion.bcadditions.enchantment.OriginHarvestEnchantment;
import com.builderscompanion.bcadditions.enchantment.SilkTouchIIEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class BCAdditionsEnchantments {
    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, BCAdditions.MODID);

    public static final RegistryObject<Enchantment> BUDDING_TOUCH =
            ENCHANTMENTS.register("budding_touch", BuddingTouchEnchantment::new);

    public static final RegistryObject<Enchantment> SILK_TOUCH_II =
            ENCHANTMENTS.register("silk_touch_ii", SilkTouchIIEnchantment::new);

    public static final RegistryObject<Enchantment> ORIGIN_HARVEST = ENCHANTMENTS.register("origin_harvest",
            OriginHarvestEnchantment::new);

    public static void register(IEventBus bus) {
        ENCHANTMENTS.register(bus);
    }
}