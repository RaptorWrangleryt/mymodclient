package com.example.client.module.impl;

import com.example.client.module.HudModule;
import net.minecraft.client.Minecraft;

import java.util.Locale;

public class CoordsModule extends HudModule {
    public CoordsModule() {
        super("Coordinates", "Shows your current coordinates", 4, 40);
    }

    @Override
    public String getText() {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null) {
            return "XYZ: unavailable";
        }

        return String.format(Locale.ROOT, "XYZ: %.1f %.1f %.1f",
                mc.player.getX(),
                mc.player.getY(),
                mc.player.getZ());
    }
}