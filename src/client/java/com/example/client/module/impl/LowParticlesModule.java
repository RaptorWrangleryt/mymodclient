
package com.example.client.module.impl;

import com.example.client.module.PerformanceModule;
import net.minecraft.server.level.ParticleStatus;

public class LowParticlesModule extends PerformanceModule {
    private ParticleStatus previous;

    public LowParticlesModule() {
        super("Low Particles", "Shows the minimum amount of particles");
    }

    @Override
    protected void apply() {
        previous = MC.options.particles().get();
        MC.options.particles().set(ParticleStatus.MINIMAL);
    }

    @Override
    protected void restore() {
        if (previous != null) {
            MC.options.particles().set(previous);
        }
    }
}
