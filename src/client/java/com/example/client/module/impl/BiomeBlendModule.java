package com.example.client.module.impl;

import com.example.client.module.PerformanceModule;

public class BiomeBlendModule extends PerformanceModule {
    private int previous;

    public BiomeBlendModule() {
        super("Biome Blend Off", "Turns off biome colour blending");
    }

    @Override
    protected void apply() {
        previous = MC.options.biomeBlendRadius().get();
        MC.options.biomeBlendRadius().set(0);
    }

    @Override
    protected void restore() {
        MC.options.biomeBlendRadius().set(previous);
    }
}
