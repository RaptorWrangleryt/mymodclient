package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class CoordsModule extends HudModule {
    public CoordsModule() {
        super("Coords", "Shows your block position", 4, 16);
    }

    @Override
    public String getText() {
        if (MC.player == null) return "";
        return String.format("XYZ: %d / %d / %d",
                MC.player.getBlockX(), MC.player.getBlockY(), MC.player.getBlockZ());
    }
}
