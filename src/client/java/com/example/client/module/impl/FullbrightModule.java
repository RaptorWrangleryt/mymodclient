
package com.example.client.module.impl;

import com.example.client.module.PerformanceModule;

public class FullbrightModule extends PerformanceModule {

    private double previous;

    public FullbrightModule() {
        super("Fullbright", "Makes dark areas bright without Night Vision");
    }

    @Override
    protected void apply() {
        previous = MC.options.gamma().get();
        MC.options.gamma().set(15.0);
    }

    @Override
    protected void restore() {
        MC.options.gamma().set(previous);
    }
}
