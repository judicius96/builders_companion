package com.builderscompanion.core.datagen;

import com.builderscompanion.core.util.BCLogger;

import java.io.*;
import java.util.*;

public class FluidLangGenerator {

    public static void main(String[] args) throws IOException {
        System.out.println("Starting FluidLangGenerator...");

        StringBuilder json = new StringBuilder("{\n");
        Map<Integer, String> allNames = new LinkedHashMap<>();

        BCLogger.info("Processing biome waters...");
        processBiomeWaters(allNames);
        BCLogger.info("Biome waters done. Total entries: " + allNames.size());

        BCLogger.info("Processing dye waters...");
        processDyeWaters(allNames);
        BCLogger.info("Dye waters done. Total entries: " + allNames.size());

        // Generate JSON
        boolean first = true;
        for (Map.Entry<Integer, String> entry : allNames.entrySet()) {
            int typeId = entry.getKey();
            String displayName = entry.getValue();
            String key = String.format("fluid_type.bc_core.tinted_water_%03d", typeId);

            if (!first) json.append(",\n");
            json.append(String.format("  \"%s\": \"%s\"", key, displayName));
            first = false;
        }

        json.append("\n}");

        BCLogger.info("Writing to file...");
        String outputPath = "bc_core/src/main/resources/assets/bc_core/lang/en_us.json";
        FileWriter writer = new FileWriter(outputPath);
        writer.write(json.toString());
        writer.close();

        BCLogger.info("Generated " + outputPath + " with " + allNames.size() + " fluid entries");
        BCLogger.info("File written to: " + new File(outputPath).getAbsolutePath());
    }

    private static void processBiomeWaters(Map<Integer, String> allNames) throws IOException {
        InputStream stream = FluidLangGenerator.class.getResourceAsStream("/data/bc_core/water_colors/registered_colors.txt");
        if (stream == null) {
            System.err.println("Could not find registered_colors.txt");
            return;
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
        Map<Integer, String> rgbToName = new LinkedHashMap<>();

        reader.readLine(); // Skip header
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;

            String[] parts = line.split("\\|");
            if (parts.length < 3) continue;

            String sourceId = parts[0].trim();
            String hexColor = parts[1].trim();
            String category = parts[2].trim();

            // Skip vanilla water
            if ("0x3F76E4".equals(hexColor)) continue;

            int rgb = Integer.parseInt(hexColor.replace("0x", ""), 16);

            // Only take FIRST entry for each unique RGB
            if (!rgbToName.containsKey(rgb)) {
                String biomeName = formatBiomeName(sourceId);
                rgbToName.put(rgb, biomeName);
            }
        }
        reader.close();

        // Assign typeIds 0-107
        int typeId = 0;
        for (String name : rgbToName.values()) {
            allNames.put(typeId, name + " Water");
            typeId++;
            if (typeId >= 108) break; // Stop at dye range
        }

        BCLogger.info("Processed " + typeId + " biome waters");
    }

    private static void processDyeWaters(Map<Integer, String> allNames) throws IOException {
        InputStream stream = FluidLangGenerator.class.getResourceAsStream("/data/bc_core/water_colors/dye_colors.txt");
        if (stream == null) {
            System.err.println("Could not find dye_colors.txt");
            return;
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
        Map<Integer, String> rgbToName = new LinkedHashMap<>();

        reader.readLine(); // Skip header
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;

            String[] parts = line.split("\\|");
            if (parts.length < 3) continue;

            String sourceId = parts[0].trim();
            String hexColor = parts[1].trim();
            String category = parts[2].trim();

            if (!"dye".equals(category)) continue;

            int rgb = Integer.parseInt(hexColor.replace("0x", ""), 16);
            String dyeName = formatDyeName(extractPath(sourceId));
            rgbToName.putIfAbsent(rgb, dyeName);
        }
        reader.close();

        // Generate all 4 variants for each dye
        int dyeIndex = 0;
        for (String name : rgbToName.values()) {
            int baseTypeId = 108 + (dyeIndex * 4);

            for (int variant = 0; variant < 4; variant++) {
                int typeId = baseTypeId + variant;
                String prefix = getVariantPrefix(variant);
                allNames.put(typeId, prefix + name + " Water");
            }

            dyeIndex++;
        }

        BCLogger.info("Processed " + (dyeIndex * 4) + " dye waters");
    }

    private static String formatBiomeName(String biomeId) {
        // "minecraft:plains" -> "Plains"
        // "biomesoplenty:cherry_blossom_grove" -> "Cherry Blossom Grove"
        String path = extractPath(biomeId);
        String[] words = path.split("_");
        StringBuilder builder = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) continue;
            if (builder.length() > 0) builder.append(" ");
            builder.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) builder.append(word.substring(1));
        }
        return builder.toString();
    }

    private static String extractPath(String id) {
        int idx = id.indexOf(':');
        return (idx >= 0 && idx + 1 < id.length()) ? id.substring(idx + 1) : id;
    }

    private static String formatDyeName(String name) {
        String withoutDye = name.replace("_dye", "");
        String[] words = withoutDye.split("_");
        StringBuilder builder = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) continue;
            if (builder.length() > 0) builder.append(" ");
            builder.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) builder.append(word.substring(1));
        }
        return builder.toString();
    }

    private static String getVariantPrefix(int variant) {
        return switch (variant) {
            case 1 -> "Infused ";
            case 2 -> "Radiant ";
            case 3 -> "Infused Radiant ";
            default -> "";
        };
    }
}