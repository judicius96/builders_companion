package com.builderscompanion.bcadditions.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraftforge.common.ForgeMod;

import java.util.UUID;

public class SpectralPickaxeItem extends PickaxeItem {

    private static final UUID BLOCK_REACH_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567801");

    public SpectralPickaxeItem(Tier tier, int attackDamageBonus, float attackSpeed, Properties props) {
        super(tier, attackDamageBonus, attackSpeed, props);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (slot != EquipmentSlot.MAINHAND) {
            return super.getDefaultAttributeModifiers(slot);
        }

        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.putAll(super.getDefaultAttributeModifiers(slot));

        builder.put(ForgeMod.BLOCK_REACH.get(),
                new AttributeModifier(BLOCK_REACH_UUID, "spectral_block_reach", 3.0, AttributeModifier.Operation.ADDITION));

        return builder.build();
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
