package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class WeatherModule extends HudModule {
    public WeatherModule() {
        super("Weather", "Shows current world weather conditions", 4, 100);
    }

    @Override
    public String getText() {
        if (MC.level == null) return "Weather: --";
        if (MC.level.isThundering()) return "Weather: Thunder";
        if (MC.level.isRaining()) return "Weather: Rain";
        return "Weather: Clear";
    }
}
