package com.builderscompanion.bcadditions.recipe;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class WardingEffigyRecipeSerializer implements RecipeSerializer<WardingEffigyRecipe> {

    @Override
    public WardingEffigyRecipe fromJson(ResourceLocation id, JsonObject json) {
        CraftingBookCategory category = CraftingBookCategory.CODEC.byName(
                json.get("category").getAsString(), CraftingBookCategory.MISC
        );
        return new WardingEffigyRecipe(id, category);
    }

    @Override
    public WardingEffigyRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
        return new WardingEffigyRecipe(id, category);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, WardingEffigyRecipe recipe) {
        buffer.writeEnum(recipe.category());
    }
}