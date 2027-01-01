package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class BiomeModule extends HudModule {
    public BiomeModule() {
        super("Biome", "Shows the name of your current biome", 4, 76);
    }

    @Override
    public String getText() {
        if (MC.player == null || MC.level == null) return "Biome: --";
        String name = MC.level.getBiome(MC.player.blockPosition())
                .unwrapKey()
                .map(key -> key.location().toString())
                .orElse("unknown");
        return "Biome: " + name;
    }
}
