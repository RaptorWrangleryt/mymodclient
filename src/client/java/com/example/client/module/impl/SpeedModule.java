package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class SpeedModule extends HudModule {
    public SpeedModule() {
        super("Speed", "Shows your horizontal speed in blocks per second", 4, 40);
    }

    @Override
    public String getText() {
        if (MC.player == null) return "";
        double blocksPerSecond = MC.player.getDeltaMovement().horizontalDistance() * 20.0;
        return String.format("Speed: %.1f b/s", blocksPerSecond);
    }
}
