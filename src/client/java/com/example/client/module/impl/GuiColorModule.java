
package com.example.client.module.impl;

import com.example.client.ClientTheme;
import com.example.client.module.Module;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class GuiColorModule extends Module {

    private static final String[] COLOR_NAMES = {
            "Electric Blue",
            "Purple",
            "Red",
            "Green",
            "Cyan",
            "Pink",
            "Orange"
    };

    private static final int[] COLORS = {
            0xFF258BFF,
            0xFF9B59FF,
            0xFFFF4545,
            0xFF35D07F,
            0xFF00D5E8,
            0xFFFF62B0,
            0xFFFF9B35
    };

    private static int selectedColor = 0;

    private static final Path CONFIG_FILE =
            FabricLoader.getInstance()
                    .getConfigDir()
                    .resolve("mymodclient-gui.properties");

    public GuiColorModule() {
        super("GUI Color", "Click to cycle GUI accent colors");

        loadColor();
        setEnabled(true);
        applyColor();
    }

    @Override
    public String getName() {
        return "GUI Color: " + COLOR_NAMES[selectedColor];
    }

    @Override
    public void toggle() {
        selectedColor = (selectedColor + 1) % COLORS.length;
        applyColor();
        saveColor();
    }

    private void applyColor() {
        ClientTheme.setAccent(COLORS[selectedColor]);
    }

    private void loadColor() {
        Properties properties = new Properties();

        try {
            if (Files.exists(CONFIG_FILE)) {
                try (InputStream input = Files.newInputStream(CONFIG_FILE)) {
                    properties.load(input);
                }

                int savedColor = Integer.parseInt(
                        properties.getProperty("selectedColor", "0")
                );

                if (savedColor >= 0 && savedColor < COLORS.length) {
                    selectedColor = savedColor;
                }
            }
        } catch (Exception ignored) {
            selectedColor = 0;
        }
    }

    private void saveColor() {
        Properties properties = new Properties();
        properties.setProperty(
                "selectedColor",
                String.valueOf(selectedColor)
        );

        try {
            Files.createDirectories(CONFIG_FILE.getParent());

            try (OutputStream output = Files.newOutputStream(CONFIG_FILE)) {
                properties.store(output, "RaptorClient GUI Color");
            }
        } catch (Exception ignored) {
            // The current color still works even if saving fails.
        }
    }
}
