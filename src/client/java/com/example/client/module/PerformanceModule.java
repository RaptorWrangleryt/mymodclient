package com.example.client.module;

/**
 * A module that lowers a video setting while it is ON and puts the
 * original value back when it is turned OFF (or when the game closes).
 */
public abstract class PerformanceModule extends Module {
    protected PerformanceModule(String name, String description) {
        super(name, description);
    }

    @Override
    protected void onEnable() { apply(); }

    @Override
    protected void onDisable() { restore(); }

    protected abstract void apply();
    protected abstract void restore();
}
