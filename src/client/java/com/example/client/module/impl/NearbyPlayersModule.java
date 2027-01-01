package com.example.client.module.impl;

import com.example.client.module.HudModule;
import net.minecraft.world.entity.player.Player;

/** Shows how many other players are close enough to matter in a fight. */
public class NearbyPlayersModule extends HudModule {
    public NearbyPlayersModule() {
        super("Nearby Players", "Counts other players within 48 blocks", 8, 230);
    }

    @Override
    public String getText() {
        if (MC.level == null || MC.player == null) return "Nearby: --";

        int count = 0;
        for (Player player : MC.level.players()) {
            if (player != MC.player && !player.isSpectator()
                    && player.distanceTo(MC.player) <= 48.0f) {
                count++;
            }
        }
        return "Nearby: " + count;
    }
}
