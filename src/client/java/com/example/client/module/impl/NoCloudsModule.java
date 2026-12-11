package com.example.client.module.impl;

import com.example.client.module.PerformanceModule;
import net.minecraft.client.CloudStatus;

public class NoCloudsModule extends PerformanceModule {
    private CloudStatus previous;

    public NoCloudsModule() {
        super("No Clouds", "Turns clouds off");
    }

    @Override
    protected void apply() {
        previous = MC.options.cloudStatus().get();
        MC.options.cloudStatus().set(CloudStatus.OFF);
    }

    @Override
    protected void restore() {
        if (previous != null) MC.options.cloudStatus().set(previous);
    }
}
