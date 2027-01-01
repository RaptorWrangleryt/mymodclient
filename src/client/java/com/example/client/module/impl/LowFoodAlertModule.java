package com.example.client.module.impl;

import com.example.client.module.Module;
import net.minecraft.network.chat.Component;

/** Shows a one-time warning when the hunger bar is nearly empty. */
public class LowFoodAlertModule extends Module {
    private boolean warned;

    public LowFoodAlertModule() {
        super("Low Food Alert", "Warns you when hunger drops to 3 drumsticks");
    }

    @Override
    public void onTick() {
        if (MC.player == null) {
            warned = false;
            return;
        }
        int food = MC.player.getFoodData().getFoodLevel();
        if (food <= 6 && !warned) {
            MC.player.displayClientMessage(Component.literal("§6[Raptor] Hunger is low!"), true);
            warned = true;
        } else if (food > 8) {
            warned = false;
        }
    }

    @Override
    protected void onDisable() {
        warned = false;
    }
}
