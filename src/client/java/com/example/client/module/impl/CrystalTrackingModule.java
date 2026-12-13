
package com.example.client.module.impl;

import com.example.client.module.Module;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class CrystalTrackingModule extends Module {

    private static final Set<EndCrystal> CRYSTALS = new HashSet<>();

    private static final Set<EndCrystal> READ_ONLY_CRYSTALS =
            Collections.unmodifiableSet(CRYSTALS);

    private static boolean tracking = false;

    private ClientLevel trackedLevel;

    public CrystalTrackingModule() {
        super("Crystal Tracking", "Efficiently tracks loaded End Crystals");

        ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (tracking
                    && world == MC.level
                    && entity instanceof EndCrystal crystal) {
                CRYSTALS.add(crystal);
            }
        });

        ClientEntityEvents.ENTITY_UNLOAD.register((entity, world) -> {
            if (entity instanceof EndCrystal crystal) {
                CRYSTALS.remove(crystal);
            }
        });
    }

    @Override
    protected void onEnable() {
        tracking = true;
        refreshTracking();
    }

    @Override
    public void onTick() {
        if (MC.level != trackedLevel) {
            refreshTracking();
        }
    }

    private void refreshTracking() {
        CRYSTALS.clear();
        trackedLevel = MC.level;

        if (trackedLevel == null) {
            return;
        }

        for (Entity entity : trackedLevel.entitiesForRendering()) {
            if (entity instanceof EndCrystal crystal) {
                CRYSTALS.add(crystal);
            }
        }
    }

    @Override
    protected void onDisable() {
        tracking = false;
        CRYSTALS.clear();
        trackedLevel = null;
    }

    public static boolean isTracking() {
        return tracking;
    }

    public static Set<EndCrystal> getCrystals() {
        return READ_ONLY_CRYSTALS;
    }

    public static int getCrystalCount() {
        return CRYSTALS.size();
    }
}
