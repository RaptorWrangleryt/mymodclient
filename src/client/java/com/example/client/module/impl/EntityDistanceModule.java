package com.example.client.module.impl;

import com.example.client.module.PerformanceModule;

public class EntityDistanceModule extends PerformanceModule {
    private double previous;

    public EntityDistanceModule() {
        super("Entity Distance", "Draws entities only at half the normal distance");
    }

    @Override
    protected void apply() {
        previous = MC.options.entityDistanceScaling().get();
        MC.options.entityDistanceScaling().set(Math.min(previous, 0.5));
    }

    @Override
    protected void restore() {
        MC.options.entityDistanceScaling().set(previous);
    }
}
