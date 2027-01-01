
package com.example.client.module;

import com.example.client.module.impl.AppleSkinModule;
import com.example.client.module.impl.BiomeBlendModule;
import com.example.client.module.impl.ClockModule;
import com.example.client.module.impl.CoordsModule;
import com.example.client.module.impl.DirectionModule;
import com.example.client.module.impl.EntityDistanceModule;
import com.example.client.module.impl.FpsModule;
import com.example.client.module.impl.KeysModule;
import com.example.client.module.impl.LowParticlesModule;
import com.example.client.module.impl.LowRenderDistanceModule;
import com.example.client.module.impl.MemoryModule;
import com.example.client.module.impl.NoCloudsModule;
import com.example.client.module.impl.SpeedModule;
import com.example.client.module.impl.TotemCounterModule;
import com.example.client.module.impl.CrystalCounterModule;
import com.example.client.module.impl.ArmorHudModule;
import com.example.client.module.impl.ArrayListModule;
import com.example.client.module.impl.PotionHudModule;
import com.example.client.module.impl.PingModule;
import com.example.client.module.impl.GuiColorModule;
import com.example.client.module.impl.CrystalTrackingModule;
import com.example.client.module.impl.NearbyPlayersModule;
import com.example.client.module.impl.TargetInfoModule;
import com.example.client.module.impl.CrystalRangeModule;
import com.example.client.module.impl.FullbrightModule;
import com.example.client.module.impl.ShulkerPreviewModule;
import com.example.client.module.impl.BiomeModule;
import com.example.client.module.impl.WorldTimeModule;
import com.example.client.module.impl.WeatherModule;
import com.example.client.module.impl.HeldItemDurabilityModule;
import com.example.client.module.impl.FoodLevelModule;
import com.example.client.module.impl.LowHealthAlertModule;
import com.example.client.module.impl.LowFoodAlertModule;
import com.example.client.module.impl.DurabilityAlertModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {

    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {

        // HUD modules
        register(new FpsModule());
        register(new ArmorHudModule());
        register(new TotemCounterModule());
        register(new CrystalCounterModule());
        register(new CoordsModule());
        register(new ClockModule());
        register(new SpeedModule());
        register(new DirectionModule());
        register(new MemoryModule());
        register(new KeysModule());
        register(new ArrayListModule());
        register(new PotionHudModule());
        register(new PingModule());
        register(new AppleSkinModule());

        // Customization
        register(new GuiColorModule());

        // Performance modules
        register(new LowRenderDistanceModule());
        register(new LowParticlesModule());
        register(new NoCloudsModule());
        register(new EntityDistanceModule());
        register(new BiomeBlendModule());
        register(new CrystalTrackingModule());
        register(new NearbyPlayersModule());
        register(new TargetInfoModule());
        register(new CrystalRangeModule());
        register(new FullbrightModule());
        register(new ShulkerPreviewModule());

        // Extra quality-of-life HUD modules
        register(new BiomeModule());
        register(new WorldTimeModule());
        register(new WeatherModule());
        register(new HeldItemDurabilityModule());
        register(new FoodLevelModule());
        register(new LowHealthAlertModule());
        register(new LowFoodAlertModule());
        register(new DurabilityAlertModule());
    }

    private void register(Module m) {
        modules.add(m);
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public void tick() {
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onTick();
            }
        }
    }

    /** Restores changed video settings before the game closes. */
    public void shutdown() {
        for (Module m : modules) {
            if (m instanceof PerformanceModule && m.isEnabled()) {
                m.setEnabled(false);
            }
        }
    }
}
