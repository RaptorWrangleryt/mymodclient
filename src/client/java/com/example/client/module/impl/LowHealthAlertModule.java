package com.example.client.module.impl;

import com.example.client.module.Module;
import net.minecraft.network.chat.Component;

/** Shows a one-time warning when health becomes critical. */
public class LowHealthAlertModule extends Module {
    private boolean warned;

    public LowHealthAlertModule() {
        super("Low Health Alert", "Warns you when health drops below 6 hearts");
    }

    @Override
    public void onTick() {
        if (MC.player == null) {
            warned = false;
            return;
        }
        if (MC.player.getHealth() <= 6.0F && !warned) {
            MC.player.displayClientMessage(Component.literal("§c[Raptor] Low health!"), true);
            warned = true;
        } else if (MC.player.getHealth() > 8.0F) {
            warned = false;
        }
    }

    @Override
    protected void onDisable() {
        warned = false;
    }
}
