package com.example.client.module;

import com.example.client.module.impl.CoordsModule;
import com.example.client.module.impl.FpsModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // Register new features here.
        register(new FpsModule());
        register(new CoordsModule());
    }

    private void register(Module m) { modules.add(m); }

    public List<Module> getModules() { return Collections.unmodifiableList(modules); }

    public void tick() {
        for (Module m : modules) {
            if (m.isEnabled()) m.onTick();
        }
    }
}
