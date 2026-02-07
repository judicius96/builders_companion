package com.builderscompanion.bcadditions.soul.recipe;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class SoulAnchorBindRecipeSerializer implements RecipeSerializer<SoulAnchorBindRecipe> {

    @Override
    public SoulAnchorBindRecipe fromJson(ResourceLocation id, JsonObject json) {
        CraftingBookCategory category = CraftingBookCategory.CODEC.byName(
                json.has("category") ? json.get("category").getAsString() : "misc",
                CraftingBookCategory.MISC
        );
        return new SoulAnchorBindRecipe(id, category);
    }

    @Override
    public SoulAnchorBindRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
        return new SoulAnchorBindRecipe(id, category);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, SoulAnchorBindRecipe recipe) {
        buffer.writeEnum(recipe.category());
    }
}