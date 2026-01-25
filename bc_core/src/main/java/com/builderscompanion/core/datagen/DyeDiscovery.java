package com.builderscompanion.core.datagen;

import com.builderscompanion.core.util.BCLogger;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Discovers all dye items and their colors from all mods.
 *
 * <p>Discovers vanilla DyeItem instances and, if Dyenamics is present,
 * also discovers Dyenamics dye items (via reflection so bc_core has no hard dependency).
 *
 * @since 1.0.0
 */
public class DyeDiscovery {

    // Dyenamics class names as strings so bc_core compiles without Dyenamics present
    private static final String DYENAMICS_DYE_ITEM_CLASS =
            "cy.jdkdigital.dyenamics.common.items.DyenamicDyeItem";
    private static final String DYENAMICS_DYE_COLOR_CLASS =
            "cy.jdkdigital.dyenamics.core.util.DyenamicDyeColor";

    /**
     * Discovers all dye items and returns a map of item ID to color hex value.
     *
     * @return map of dye item IDs to hex color values
     */
    public static Map<String, Integer> discoverDyes() {
        BCLogger.info("Discovering dye colors...");

        Map<String, Integer> dyes = new TreeMap<>();
        boolean dyenamicsLoaded = ModList.get().isLoaded("dyenamics");

        // Preload Dyenamics reflection handles once (if present)
        DyenamicsReflect dyRef = dyenamicsLoaded ? DyenamicsReflect.tryCreate() : null;
        if (dyenamicsLoaded && dyRef == null) {
            BCLogger.warn("Dyenamics is loaded, but reflection setup failed. Skipping Dyenamics dye discovery.");
        }

        // Iterate through all registered items
        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            String itemId = ForgeRegistries.ITEMS.getKey(item).toString();
            Integer colorValue = null;

            // Vanilla DyeItem
            if (item instanceof DyeItem dyeItem) {
                DyeColor dyeColor = dyeItem.getDyeColor();
                colorValue = dyeColor.getFireworkColor();
            }
            // Dyenamics dye items (only if present and reflection initialized)
            else if (dyRef != null && dyRef.isDyenamicsDyeItem(item)) {
                Integer dyenamicsColor = dyRef.tryGetDyenamicsColorValue(item);
                if (dyenamicsColor != null) {
                    colorValue = dyenamicsColor;
                }
            }

            if (colorValue != null) {
                dyes.put(itemId, colorValue);
                BCLogger.debug("Found dye: {} with color #{}", itemId, String.format("%06X", colorValue));
            }
        }

        BCLogger.info("Discovered {} dye colors", dyes.size());
        writeDyesFile(dyes);
        return dyes;
    }

    /**
     * Writes the discovered dyes to a reference file.
     *
     * @param dyes map of dye item IDs to color values
     */
    private static void writeDyesFile(Map<String, Integer> dyes) {
        List<String> dyeLines = new ArrayList<>();
        dyeLines.add("# AUTO-GENERATED: All Discovered Dye Colors");
        dyeLines.add("# Reference this when configuring portal colors");
        dyeLines.add("# Format: item_id | hex_color");
        dyeLines.add("# Generated: " + java.time.LocalDateTime.now());
        dyeLines.add("");

        for (Map.Entry<String, Integer> entry : dyes.entrySet()) {
            String hexColor = String.format("#%06X", entry.getValue() & 0xFFFFFF);
            dyeLines.add(String.format("%s | %s", entry.getKey(), hexColor));
        }

        try {
            Path outputPath = Paths.get("config", "builderscompanion", "discovered_dyes.txt");
            Files.createDirectories(outputPath.getParent());
            Files.deleteIfExists(outputPath);
            Files.write(outputPath, dyeLines);

            BCLogger.info("Written {} dye colors to config/builderscompanion/discovered_dyes.txt", dyes.size());

        } catch (IOException e) {
            BCLogger.error("Failed to write discovered dyes file: {}", e.getMessage());
        }
    }

    /**
     * Small reflection helper so we never reference Dyenamics symbols at compile time.
     */
    private static final class DyenamicsReflect {
        private final Class<?> dyenamicDyeItemClass;
        private final Class<?> dyenamicDyeColorClass;
        private final Method dyenamicDyeColor_getColor;   // static getColor(Item) -> DyenamicDyeColor?
        private final Method dyenamicDyeColor_getColorValue; // instance getColorValue() -> int

        private DyenamicsReflect(Class<?> dyeItemClass,
                                 Class<?> dyeColorClass,
                                 Method getColorMethod,
                                 Method getColorValueMethod) {
            this.dyenamicDyeItemClass = dyeItemClass;
            this.dyenamicDyeColorClass = dyeColorClass;
            this.dyenamicDyeColor_getColor = getColorMethod;
            this.dyenamicDyeColor_getColorValue = getColorValueMethod;
        }

        static DyenamicsReflect tryCreate() {
            try {
                Class<?> dyeItemClass = Class.forName(DYENAMICS_DYE_ITEM_CLASS);
                Class<?> dyeColorClass = Class.forName(DYENAMICS_DYE_COLOR_CLASS);

                // DyenamicDyeColor.getColor(Item)
                Method getColorMethod = dyeColorClass.getMethod("getColor", Item.class);

                // DyenamicDyeColor#getColorValue()
                Method getColorValueMethod = dyeColorClass.getMethod("getColorValue");

                return new DyenamicsReflect(dyeItemClass, dyeColorClass, getColorMethod, getColorValueMethod);
            } catch (Throwable t) {
                BCLogger.debug("Dyenamics reflection init failed: {}", t.toString());
                return null;
            }
        }

        boolean isDyenamicsDyeItem(Item item) {
            // Works even if the class is from another classloader, because we're in the same game loader.
            return dyenamicDyeItemClass.isInstance(item);
        }

        Integer tryGetDyenamicsColorValue(Item item) {
            try {
                Object dyeColorObj = dyenamicDyeColor_getColor.invoke(null, item);
                if (dyeColorObj == null) return null;

                // Safety: ensure returned object is the expected type
                if (!dyenamicDyeColorClass.isInstance(dyeColorObj)) return null;

                Object value = dyenamicDyeColor_getColorValue.invoke(dyeColorObj);
                if (value instanceof Integer i) return i;

                // Some APIs might return primitive int boxed differently; handle Number
                if (value instanceof Number n) return n.intValue();

                return null;
            } catch (Throwable t) {
                // Don’t spam logs per item; keep it quiet unless you want debug noise
                return null;
            }
        }
    }
}
