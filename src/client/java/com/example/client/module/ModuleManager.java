package com.example.client.module;

import com.example.client.module.impl.BiomeBlendModule;
import com.example.client.module.impl.ClockModule;
import com.example.client.module.impl.CoordsModule;
import com.example.client.module.impl.DirectionModule;
import com.example.client.module.impl.EntityDistanceModule;
import com.example.client.module.impl.FpsModule;
import com.example.client.module.impl.KeysModule;
import com.example.client.module.impl.LowParticlesModule;
import com.example.client.module.impl.LowRenderDistanceModule;
import com.example.client.module.impl.MemoryModule;
import com.example.client.module.impl.NoCloudsModule;
import com.example.client.module.impl.SpeedModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // HUD modules
        register(new FpsModule());
        register(new CoordsModule());
        register(new ClockModule());
        register(new SpeedModule());
        register(new DirectionModule());
        register(new MemoryModule());
        register(new KeysModule());

        // Performance modules (off by default)
        register(new LowRenderDistanceModule());
        register(new LowParticlesModule());
        register(new NoCloudsModule());
        register(new EntityDistanceModule());
        register(new BiomeBlendModule());
    }

    private void register(Module m) { modules.add(m); }

    public List<Module> getModules() { return Collections.unmodifiableList(modules); }

    public void tick() {
        for (Module m : modules) {
            if (m.isEnabled()) m.onTick();
        }
    }

    /** Puts every changed video setting back before the game closes. */
    public void shutdown() {
        for (Module m : modules) {
            if (m instanceof PerformanceModule && m.isEnabled()) m.setEnabled(false);
        }
    }
}
