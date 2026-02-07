package com.builderscompanion.bcadditions.loot;

import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import com.builderscompanion.bcadditions.registry.BCAdditionsItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition; // ✅ correct
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

public class TokenOfSolPiglinBarterModifier extends LootModifier {

    public static final Codec<TokenOfSolPiglinBarterModifier> CODEC =
            RecordCodecBuilder.create(inst -> codecStart(inst).apply(inst, TokenOfSolPiglinBarterModifier::new));

    public TokenOfSolPiglinBarterModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (!BCAdditionsConfig.COMMON.enableTokenOfSol.get()) return generatedLoot;

        generatedLoot.add(new ItemStack(BCAdditionsItems.TOKEN_OF_SOL.get()));
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
