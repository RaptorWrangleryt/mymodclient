
package com.example.client.module.impl;

import com.example.client.module.HudModule;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

public class CrystalCounterModule extends HudModule {

    public CrystalCounterModule() {
        super("Crystal Counter", "Counts nearby End Crystals", 8, 130);
    }

    @Override
    public String getText() {
        if (MC.level == null || MC.player == null) {
            return "Crystals: 0";
        }

        int count = 0;

        if (CrystalTrackingModule.isTracking()) {
            for (EndCrystal crystal : CrystalTrackingModule.getCrystals()) {
                if (crystal.isAlive()
                        && crystal.distanceTo(MC.player) <= 32.0) {
                    count++;
                }
            }
        } else {
            for (var entity : MC.level.entitiesForRendering()) {
                if (entity instanceof EndCrystal crystal
                        && crystal.distanceTo(MC.player) <= 32.0) {
                    count++;
                }
            }
        }

        return "Crystals: " + count;
    }
}
