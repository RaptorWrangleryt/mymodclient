package com.example.client.module.impl;

import com.example.client.module.HudModule;
import net.minecraft.client.Minecraft;

public class FpsModule extends HudModule {
    public FpsModule() {
        super("FPS", "Shows your current frames per second", 4, 52);
    }

    @Override
    public String getText() {
        return Minecraft.getInstance().getFps() + " FPS";
    }
}