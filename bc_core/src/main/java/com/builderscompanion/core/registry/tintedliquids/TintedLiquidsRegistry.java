package com.builderscompanion.core.registry.tintedliquids;

import com.builderscompanion.core.BCCore;
import com.builderscompanion.core.api.TintedLiquidProviderRegistry;
import com.builderscompanion.core.util.BCLogger;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;

import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TintedLiquidsRegistry {

    /* -------------------------------------------------------------------------
     * Deferred Registers
     * ------------------------------------------------------------------------- */

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, BCCore.MODID);

    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, BCCore.MODID);

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BCCore.MODID);

    /* -------------------------------------------------------------------------
     * Internal Registries
     * ------------------------------------------------------------------------- */

    private static final Map<Integer, RegistryObject<FluidType>> fluidTypeRegistry = new HashMap<>();
    private static final Map<Integer, RegistryObject<ForgeFlowingFluid>> stillFluidRegistry = new HashMap<>();
    private static final Map<Integer, RegistryObject<ForgeFlowingFluid>> flowingFluidRegistry = new HashMap<>();
    private static final Map<Integer, RegistryObject<LiquidBlock>> liquidBlockRegistry = new HashMap<>();

    /* -------------------------------------------------------------------------
     * Public Lookup Arrays
     * ------------------------------------------------------------------------- */

    public static final FluidType[] FLUID_TYPES_ARRAY =
            new FluidType[TintedIdRanges.MAX_TYPE_ID];

    public static final Fluid[] STILL_FLUIDS =
            new Fluid[TintedIdRanges.MAX_TYPE_ID];

    public static final Fluid[] FLOWING_FLUIDS =
            new Fluid[TintedIdRanges.MAX_TYPE_ID];

    public static final LiquidBlock[] LIQUID_BLOCKS =
            new LiquidBlock[TintedIdRanges.MAX_TYPE_ID];


    /* -------------------------------------------------------------------------
     * Dye Variant Helpers
     * ------------------------------------------------------------------------- */

    private static boolean isDyeType(int typeId) {
        return typeId >= TintedIdRanges.DYE_START && typeId < TintedIdRanges.DYE_END_EXCLUSIVE;
    }

    private static int dyeVariant(int typeId) {
        if (!isDyeType(typeId)) return 0;
        return (typeId - TintedIdRanges.DYE_START) & 3; // 0..3
    }

    private static boolean isInfused(int typeId) {
        int v = dyeVariant(typeId);
        return v == 1 || v == 3;
    }

    private static boolean isRadiant(int typeId) {
        int v = dyeVariant(typeId);
        return v == 2 || v == 3;
    }

    private static String getVariantPrefix(int typeId) {
        if (!isDyeType(typeId)) return "";
        return switch (dyeVariant(typeId)) {
            case 1 -> "Infused ";
            case 2 -> "Radiant ";
            case 3 -> "Infused Radiant ";
            default -> "";
        };
    }

    /* -------------------------------------------------------------------------
     * Pre-Registration Full ID Space)
     * ------------------------------------------------------------------------- */

    /**
     * Pre-registers ALL type IDs in the defined ranges.
     * This prevents "Registry Object not present" crashes.
     *
     * Biome range: 0 to BIOME_TINT_CAP-1 (includes headroom)
     * Dye range: DYE_START to DYE_END_EXCLUSIVE-1
     */
    public static void registerAllTypeIds() {
        BCLogger.info("Pre-registering tinted water ID ranges...");

        // Pre-register FULL biome capacity (including headroom slots)
        for (int typeId = 0; typeId < TintedIdRanges.BIOME_TINT_CAP; typeId++) {
            registerSingleType(typeId, 0x3F76E4); // Default blue water
        }
        BCLogger.info("  Pre-registered biome range: 0-{}", TintedIdRanges.BIOME_TINT_CAP - 1);

        // Pre-register FULL dye capacity
        for (int typeId = TintedIdRanges.DYE_START; typeId < TintedIdRanges.DYE_END_EXCLUSIVE; typeId++) {
            registerSingleType(typeId, 0x3F76E4); // Default blue water
        }
        BCLogger.info("  Pre-registered dye range: {}-{}", TintedIdRanges.DYE_START, TintedIdRanges.DYE_END_EXCLUSIVE - 1);

        BCLogger.info("Pre-registration complete. {} total type IDs registered.", fluidTypeRegistry.size());
    }

    /**
     * Register a single type ID with default properties.
     * Colors/names are looked up at runtime from the provider registry.
     */
    private static void registerSingleType(int typeId, int defaultRgb) {
        // Skip if already registered
        if (fluidTypeRegistry.containsKey(typeId)) {
            return;
        }

        final String idSuffix = String.format("%03d", typeId);

        /* ---------------- FluidType ---------------- */
        RegistryObject<FluidType> fluidType = FLUID_TYPES.register(
                "tinted_water_" + idSuffix,
                () -> new FluidType(FluidType.Properties.create()
                        .density(1000)
                        .viscosity(1000)) {

                    @Override
                    public Component getDescription() {
                        // Runtime lookup from provider registry
                        Component baseName = TintedLiquidProviderRegistry.getDisplayName(typeId);
                        if (baseName == null) {
                            return Component.literal("Tinted Water #" + typeId);
                        }

                        String prefix = getVariantPrefix(typeId);
                        if (prefix.isEmpty()) {
                            return baseName;
                        }
                        return Component.literal(prefix + baseName.getString());
                    }

                    @Override
                    public void initializeClient(java.util.function.Consumer<IClientFluidTypeExtensions> consumer) {
                        consumer.accept(new IClientFluidTypeExtensions() {

                            private final ResourceLocation STILL =
                                    new ResourceLocation(BCCore.MODID, "block/water_still");
                            private final ResourceLocation FLOWING =
                                    new ResourceLocation(BCCore.MODID, "block/water_flow");

                            private final ResourceLocation STILL_INFUSED =
                                    new ResourceLocation(BCCore.MODID, "block/water_still_infused");
                            private final ResourceLocation FLOWING_INFUSED =
                                    new ResourceLocation(BCCore.MODID, "block/water_flow_infused");

                            @Override
                            public ResourceLocation getStillTexture() {
                                return isInfused(typeId) ? STILL_INFUSED : STILL;
                            }

                            @Override
                            public ResourceLocation getFlowingTexture() {
                                return isInfused(typeId) ? FLOWING_INFUSED : FLOWING;
                            }

                            @Override
                            public int getTintColor() {
                                // Runtime lookup from provider registry
                                int rgb = TintedLiquidProviderRegistry.getRgbColor(typeId);
                                if (rgb == -1) rgb = defaultRgb; // Fallback to default blue
                                return -1;
                            }
                        });
                    }
                }
        );
        fluidTypeRegistry.put(typeId, fluidType);

        /* ---------------- Still / Flowing Fluids ---------------- */
        final RegistryObject<ForgeFlowingFluid>[] stillHolder = new RegistryObject[1];
        final RegistryObject<ForgeFlowingFluid>[] flowingHolder = new RegistryObject[1];

        /* ---------------- Liquid Block ---------------- */
        RegistryObject<LiquidBlock> liquidBlock = BLOCKS.register(
                "tinted_water_block_" + idSuffix,
                () -> new LiquidBlock(
                        () -> stillHolder[0].get(),
                        BlockBehaviour.Properties.copy(Blocks.WATER)
                                .mapColor(MapColor.WATER)
                                .replaceable()
                                .noCollission()
                                .strength(100.0F)
                                .noLootTable()
                                .liquid()
                                .lightLevel(state -> isRadiant(typeId) ? 12 : 0)
                )
        );
        liquidBlockRegistry.put(typeId, liquidBlock);

        /* ---------------- ForgeFlowingFluid.Properties ---------------- */
        ForgeFlowingFluid.Properties props = new ForgeFlowingFluid.Properties(
                fluidType,
                () -> stillHolder[0].get(),
                () -> flowingHolder[0].get()
        )
                .block(liquidBlock)
                .slopeFindDistance(4)
                .levelDecreasePerBlock(1)
                .tickRate(5)
                .explosionResistance(100.0F);

        /* ---------------- Still / Flowing Fluids (ACTUAL REGISTRATION) ---------------- */
        RegistryObject<ForgeFlowingFluid> still = FLUIDS.register(
                "tinted_water_still_" + idSuffix,
                () -> new TintedSource(props)
        );
        stillHolder[0] = still;
        stillFluidRegistry.put(typeId, still);

        RegistryObject<ForgeFlowingFluid> flowing = FLUIDS.register(
                "tinted_water_flowing_" + idSuffix,
                () -> new TintedFlowing(props)
        );
        flowingHolder[0] = flowing;
        flowingFluidRegistry.put(typeId, flowing);
    }

    /* -------------------------------------------------------------------------
     * Legacy Registration (DEPRECATED - kept for compatibility)
     * ------------------------------------------------------------------------- */

    public static class ColorRegistration {
        public final int typeId;
        public final int rgb;
        public final String category;

        public ColorRegistration(int typeId, int rgb, String category) {
            this.typeId = typeId;
            this.rgb = rgb;
            this.category = category;
        }
    }

    /**
     * @deprecated This method is kept for backward compatibility only.
     * The new system pre-registers all IDs via registerAllTypeIds().
     * This method is now a no-op and will be removed in a future version.
     */
    @Deprecated
    public static void registerColors(List<ColorRegistration> colors) {
        BCLogger.warn("registerColors() called but is deprecated!");
        BCLogger.warn("All IDs are now pre-registered via registerAllTypeIds().");
        BCLogger.warn("Colors/names are provided at runtime via TintedLiquidProviderRegistry.");
        BCLogger.info("Ignoring {} color registrations (already handled by pre-registration).", colors.size());
    }

    /* -------------------------------------------------------------------------
     * Array Population
     * ------------------------------------------------------------------------- */

    public static void populateArrays() {
        BCLogger.info("populateArrays() called. Registry sizes:");
        BCLogger.info("  fluidTypeRegistry: {}", fluidTypeRegistry.size());
        BCLogger.info("  stillFluidRegistry: {}", stillFluidRegistry.size());
        BCLogger.info("  flowingFluidRegistry: {}", flowingFluidRegistry.size());
        BCLogger.info("  liquidBlockRegistry: {}", liquidBlockRegistry.size());

        for (int i : fluidTypeRegistry.keySet()) {
            if (i < 0 || i >= TintedIdRanges.MAX_TYPE_ID) {
                BCLogger.error("TypeId {} out of bounds for arrays (0..{}). Skipping.",
                        i, TintedIdRanges.MAX_TYPE_ID - 1);
                continue;
            }
            FLUID_TYPES_ARRAY[i] = fluidTypeRegistry.get(i).get();
            STILL_FLUIDS[i] = stillFluidRegistry.get(i).get();
            FLOWING_FLUIDS[i] = flowingFluidRegistry.get(i).get();
            LIQUID_BLOCKS[i] = liquidBlockRegistry.get(i).get();
        }

        BCLogger.info("Populated fluid arrays for {} types", fluidTypeRegistry.size());
    }

    /* -------------------------------------------------------------------------
     * Custom Forge Fluids
     * ------------------------------------------------------------------------- */

    /**
     * Source variant.
     * For vanilla-like behavior, respect the water source conversion gamerule.
     */
    private static class TintedSource extends ForgeFlowingFluid.Source {
        public TintedSource(Properties properties) {
            super(properties);
        }

        @Override
        protected boolean canConvertToSource(Level level) {
            return level.getGameRules().getBoolean(GameRules.RULE_WATER_SOURCE_CONVERSION);
        }

        @Override
        public boolean canConvertToSource(FluidState state, Level level, BlockPos pos) {
            return canConvertToSource(level);
        }

        @Override
        protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
            // vanilla-style no-op for water
        }

        @Override
        protected boolean canBeReplacedWith(
                FluidState state,
                BlockGetter level,
                BlockPos pos,
                Fluid fluid,
                Direction direction
        ) {
            // Vanilla water behavior: can be replaced from below by NON-water.
            return direction == Direction.DOWN && !fluid.is(FluidTags.WATER);
        }
    }

    /**
     * Flowing variant.
     * Enables infinite source creation, controlled by the vanilla gamerule.
     */
    private static class TintedFlowing extends ForgeFlowingFluid.Flowing {
        public TintedFlowing(Properties properties) {
            super(properties);
        }

        @Override
        protected boolean canConvertToSource(Level level) {
            return level.getGameRules().getBoolean(GameRules.RULE_WATER_SOURCE_CONVERSION);
        }

        @Override
        public boolean canConvertToSource(FluidState state, Level level, BlockPos pos) {
            return canConvertToSource(level);
        }

        @Override
        protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
            // vanilla-style no-op for water
        }

        @Override
        protected boolean canBeReplacedWith(
                FluidState state,
                BlockGetter level,
                BlockPos pos,
                Fluid fluid,
                Direction direction
        ) {
            // Vanilla water behavior: can be replaced from below by NON-water.
            return direction == Direction.DOWN && !fluid.is(FluidTags.WATER);
        }
    }
}