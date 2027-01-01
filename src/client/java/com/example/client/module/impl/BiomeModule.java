package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class BiomeModule extends HudModule {
    public BiomeModule() {
        super("Biome", "Shows the name of your current biome", 4, 76);
    }

    @Override
    public String getText() {
        if (MC.player == null || MC.level == null) return "Biome: --";

        String key = MC.level.getBiome(MC.player.blockPosition())
                .unwrapKey()
                .map(Object::toString)
                .orElse("unknown");

        // ResourceKey.toString() differs slightly across mappings. Normalize its
        // display form without depending on a version-specific accessor.
        if (key.startsWith("ResourceKey[") && key.endsWith("]")) {
            key = key.substring("ResourceKey[".length(), key.length() - 1);
        }
        // ResourceKey.toString() can include both the registry and the value:
        // "minecraft:worldgen/biome / minecraft:plains". Keep only the value.
        int valueSeparator = key.lastIndexOf(" / ");
        if (valueSeparator >= 0) key = key.substring(valueSeparator + 3);
        int namespaceSeparator = key.indexOf(':');
        if (namespaceSeparator >= 0) {
            String namespace = key.substring(0, namespaceSeparator);
            String path = key.substring(namespaceSeparator + 1);
            key = namespace.equals("minecraft") ? path : namespace + " / " + path;
        }

        String[] words = key.replace('_', ' ').split(" ");
        StringBuilder readable = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) continue;
            if (!readable.isEmpty()) readable.append(' ');
            readable.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) readable.append(word.substring(1));
        }
        return "Biome: " + (readable.isEmpty() ? "Unknown" : readable);
    }
}
