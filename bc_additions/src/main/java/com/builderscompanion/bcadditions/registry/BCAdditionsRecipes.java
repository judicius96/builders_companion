package com.builderscompanion.bcadditions.registry;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.recipe.WardingEffigyRecipe;
import com.builderscompanion.bcadditions.recipe.WardingEffigyRecipeSerializer;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class BCAdditionsRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, BCAdditions.MODID);

    public static final RegistryObject<RecipeSerializer<WardingEffigyRecipe>> WARDING_EFFIGY_SERIALIZER =
            SERIALIZERS.register("warding_effigy", WardingEffigyRecipeSerializer::new);

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }
}