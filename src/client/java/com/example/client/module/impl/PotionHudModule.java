package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class PotionHudModule extends HudModule {

    public PotionHudModule() {
        super("Effect Timer", "Clean active-effect list with readable countdown timers", 4, 150);
        setEnabled(true);
    }

    @Override
    public String getText() {
        return "EFFECT TIMER";
    }
}