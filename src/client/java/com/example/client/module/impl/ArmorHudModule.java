
package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class ArmorHudModule extends HudModule {

    public ArmorHudModule() {
        super("Armor HUD", "Displays armor icons and durability", 8, 150);
    }

    @Override
    public String getText() {
        return "";
    }
}
