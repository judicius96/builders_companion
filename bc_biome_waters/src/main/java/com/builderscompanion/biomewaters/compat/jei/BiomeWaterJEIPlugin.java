package com.builderscompanion.biomewaters.compat.jei;

import com.builderscompanion.core.api.TintedLiquidProviderRegistry;
import com.builderscompanion.core.registry.tintedliquids.TintedLiquidsRegistry;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

@JeiPlugin
public class BiomeWaterJEIPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation("biome_waters", "jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        int registered = 0;

        for (int typeId = 0; typeId < 108; typeId++) {
            Fluid fluid = TintedLiquidsRegistry.STILL_FLUIDS[typeId];
            if (fluid == null) {
                System.out.println("TypeId " + typeId + ": fluid is null");
                continue;
            }

            List<Component> tooltipLines = TintedLiquidProviderRegistry.getTooltipLines(typeId);

            if (tooltipLines == null || tooltipLines.isEmpty()) {
                System.out.println("TypeId " + typeId + ": no tooltip lines");
                continue;
            }

            //System.out.println("TypeId " + typeId + ": registering with " + tooltipLines.size() + " lines");

            FluidStack fluidStack = new FluidStack(fluid, 1000);
            registration.addIngredientInfo(
                    fluidStack,
                    ForgeTypes.FLUID_STACK,
                    tooltipLines.toArray(new Component[0])
            );
            registered++;
        }

        System.out.println("BiomeWaters JEI: Registered tooltips for " + registered + " fluids");
    }
}