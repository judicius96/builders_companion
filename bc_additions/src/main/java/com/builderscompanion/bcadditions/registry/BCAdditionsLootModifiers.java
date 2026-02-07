package com.builderscompanion.bcadditions.registry;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.loot.TokenOfSolPiglinBarterModifier;
import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class BCAdditionsLootModifiers {

    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, BCAdditions.MODID);

    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> TOKEN_OF_SOL_PIGLIN_BARTER =
            LOOT_MODIFIERS.register("token_of_sol_piglin_barter", () -> TokenOfSolPiglinBarterModifier.CODEC);

    public static void register(IEventBus bus) {
        LOOT_MODIFIERS.register(bus);
    }
}
