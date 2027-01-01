package com.example.client.module.impl;

import com.example.client.module.HudModule;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

/** Shows the distance to the closest loaded end crystal. */
public class CrystalRangeModule extends HudModule {
    public CrystalRangeModule() {
        super("Crystal Range", "Shows distance to the nearest loaded End Crystal", 8, 270);
    }

    @Override
    public String getText() {
        if (MC.level == null || MC.player == null) return "Crystal: --";

        double nearest = Double.MAX_VALUE;
        for (Entity entity : MC.level.entitiesForRendering()) {
            if (entity instanceof EndCrystal crystal && crystal.isAlive()) {
                nearest = Math.min(nearest, crystal.distanceTo(MC.player));
            }
        }

        return nearest == Double.MAX_VALUE
                ? "Crystal: --"
                : String.format(java.util.Locale.ROOT, "Crystal: %.1fm", nearest);
    }
}
