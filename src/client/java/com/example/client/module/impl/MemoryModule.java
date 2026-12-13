package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class MemoryModule extends HudModule {
    public MemoryModule() {
        super("Memory", "Shows how much RAM the game is using", 4, 64);
    }

    @Override
    public String getText() {
        Runtime rt = Runtime.getRuntime();
        long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long maxMb = rt.maxMemory() / (1024 * 1024);
        return "RAM: " + usedMb + " / " + maxMb + " MB";
    }
}
