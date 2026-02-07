package com.builderscompanion.bcadditions.soul.recipe;

import com.builderscompanion.bcadditions.BCAdditions;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipeSerializers {

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, BCAdditions.MODID);

    public static final RegistryObject<RecipeSerializer<SoulAnchorBindRecipe>> SOUL_ANCHOR_BIND =
            SERIALIZERS.register("soul_anchor_bind",  SoulAnchorBindRecipeSerializer::new);

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }
}
