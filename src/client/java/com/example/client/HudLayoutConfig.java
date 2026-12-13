
package com.example.client;

import com.example.client.module.HudModule;
import com.example.client.module.Module;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class HudLayoutConfig {

    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("mymodclient-hud.properties");

    private HudLayoutConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) return;

        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);

            for (Module module : MyModClient.modules().getModules()) {
                if (module instanceof HudModule hud) {
                    String key = hud.getName();

                    int x = Integer.parseInt(properties.getProperty(
                            key + ".x",
                            String.valueOf(hud.getX())
                    ));

                    int y = Integer.parseInt(properties.getProperty(
                            key + ".y",
                            String.valueOf(hud.getY())
                    ));

                    hud.setPosition(x, y);

                    String enabled = properties.getProperty(
                            key + ".enabled"
                    );

                    if (enabled != null) {
                        hud.setEnabled(Boolean.parseBoolean(enabled));
                    }
                }
            }

        } catch (IOException | NumberFormatException e) {
            System.err.println("Could not load HUD settings: " + e.getMessage());
        }
    }

    public static void save() {
        Properties properties = new Properties();

        for (Module module : MyModClient.modules().getModules()) {
            if (module instanceof HudModule hud) {
                String key = hud.getName();

                properties.setProperty(
                        key + ".x",
                        String.valueOf(hud.getX())
                );

                properties.setProperty(
                        key + ".y",
                        String.valueOf(hud.getY())
                );

                properties.setProperty(
                        key + ".enabled",
                        String.valueOf(hud.isEnabled())
                );
            }
        }

        try {
            Files.createDirectories(FILE.getParent());

            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "My Mod Client HUD Layout");
            }

        } catch (IOException e) {
            System.err.println("Could not save HUD settings: " + e.getMessage());
        }
    }
}
