package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class WorldTimeModule extends HudModule {
    public WorldTimeModule() {
        super("World Time", "Shows the current in-game time", 4, 88);
    }

    @Override
    public String getText() {
        if (MC.level == null) return "World: --:--";
        long time = Math.floorMod(MC.level.getDefaultClockTime(), 24000L);
        int hours = (int) ((time / 1000 + 6) % 24);
        int minutes = (int) ((time % 1000) * 60 / 1000);
        return String.format(java.util.Locale.ROOT, "World: %02d:%02d", hours, minutes);
    }
}
