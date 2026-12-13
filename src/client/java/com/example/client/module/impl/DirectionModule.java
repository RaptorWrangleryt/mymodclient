package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class DirectionModule extends HudModule {
    // Minecraft yaw: 0 = south, 90 = west, 180 = north, 270 = east
    private static final String[] NAMES = {"South", "West", "North", "East"};

    public DirectionModule() {
        super("Direction", "Shows which way you are facing", 4, 52);
    }

    @Override
    public String getText() {
        if (MC.player == null) return "";
        float yaw = MC.player.getYRot();
        float normalized = ((yaw % 360f) + 360f) % 360f;
        int index = ((int) ((normalized + 45f) / 90f)) % 4;
        return "Facing: " + NAMES[index];
    }
}
