package com.example.client.module.impl;

import com.example.client.module.PerformanceModule;

public class LowRenderDistanceModule extends PerformanceModule {
    private int previous;

    public LowRenderDistanceModule() {
        super("Low Render Dist", "Caps render distance at 8 chunks");
    }

    @Override
    protected void apply() {
        previous = MC.options.renderDistance().get();
        MC.options.renderDistance().set(Math.min(previous, 8));
    }

    @Override
    protected void restore() {
        MC.options.renderDistance().set(previous);
    }
}
