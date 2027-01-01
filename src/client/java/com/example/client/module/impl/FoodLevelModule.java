package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class FoodLevelModule extends HudModule {
    public FoodLevelModule() {
        super("Food Level", "Shows your current hunger level", 4, 124);
    }

    @Override
    public String getText() {
        if (MC.player == null) return "Food: --";
        return "Food: " + MC.player.getFoodData().getFoodLevel() + "/20";
    }
}
