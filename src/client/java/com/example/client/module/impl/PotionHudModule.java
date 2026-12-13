package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class PotionHudModule extends HudModule {

    public PotionHudModule() {
        super("Potion HUD", "Displays active potion effects and durations", 4, 150);
        setEnabled(true);
    }

    @Override
    public String getText() {
        return "POTIONS";
    }
}