package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class FpsModule extends HudModule {
    public FpsModule() {
        super("FPS", "Shows your frame rate", 4, 4);
    }

    @Override
    public String getText() {
        return MC.getFps() + " FPS";
    }
}
