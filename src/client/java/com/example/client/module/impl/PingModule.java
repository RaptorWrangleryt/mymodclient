
package com.example.client.module.impl;

import com.example.client.module.HudModule;
import net.minecraft.client.multiplayer.PlayerInfo;

public class PingModule extends HudModule {

    public PingModule() {
        super("Ping", "Displays your current server ping", 4, 190);
        setEnabled(true);
    }

    @Override
    public String getText() {
        if (MC.player == null || MC.getConnection() == null) {
            return "Ping: --";
        }

        PlayerInfo info = MC.getConnection().getPlayerInfo(MC.player.getUUID());

        if (info == null) {
            return "Ping: --";
        }

        return "Ping: " + info.getLatency() + " ms";
    }
}
