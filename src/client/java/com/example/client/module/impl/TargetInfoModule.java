package com.example.client.module.impl;

import com.example.client.module.HudModule;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Displays basic information about the player currently under the crosshair. */
public class TargetInfoModule extends HudModule {
    public TargetInfoModule() {
        super("Target Info", "Shows name, health and armor of the player you look at", 8, 250);
    }

    @Override
    public String getText() {
        if (MC.player == null) return "Target: --";

        Entity pointed = MC.crosshairPickEntity;
        if (!(pointed instanceof Player target) || target == MC.player || !target.isAlive()) {
            return "Target: --";
        }

        int health = Math.round(target.getHealth() + target.getAbsorptionAmount());
        return target.getName().getString() + "  " + health + " HP  "
                + target.getArmorValue() + " ARM";
    }
}
