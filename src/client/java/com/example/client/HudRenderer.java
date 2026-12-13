
package com.example.client;

import com.example.client.module.HudModule;
import com.example.client.module.Module;
import com.example.client.module.impl.KeysModule;
import com.example.client.module.impl.PotionHudModule;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;

public final class HudRenderer {

    private HudRenderer() {}

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MyModClient.MOD_ID, "hud"),
                (graphics, deltaTracker) -> {
                    Minecraft mc = Minecraft.getInstance();

                    for (Module m : MyModClient.modules().getModules()) {
                        if (m.isEnabled() && m instanceof HudModule hud) {

                            if (m instanceof KeysModule) {
                                renderKeys(graphics, mc, hud);

                            } else if (m instanceof PotionHudModule) {
                                renderPotions(graphics, mc, hud);

                            } else {
                                graphics.text(
                                        mc.font,
                                        hud.getText(),
                                        hud.getX(),
                                        hud.getY(),
                                        ClientTheme.TEXT
                                );
                            }
                        }
                    }

                    ArrayListRenderer.render(graphics);
                    ArmorHudRenderer.render(graphics);
                }
        );
    }

    private static void renderKeys(
            net.minecraft.client.gui.GuiGraphicsExtractor graphics,
            Minecraft mc,
            HudModule hud
    ) {
        int x = hud.getX();
        int y = hud.getY();

        boolean w = mc.options.keyUp.isDown();
        boolean a = mc.options.keyLeft.isDown();
        boolean s = mc.options.keyDown.isDown();
        boolean d = mc.options.keyRight.isDown();

        String[] lines = hud.getText().split("\n", 2);
        String cps = lines.length > 1 ? lines[1] : "";

        int leftCps = getCps(cps, "LMB:");
        int rightCps = getCps(cps, "RMB:");

        int width = 66;
        int height = 57;

        graphics.fill(
                x - 4, y - 3,
                x + width, y + height,
                ClientTheme.PANEL
        );

        graphics.fill(
                x - 4, y - 3,
                x - 2, y + height,
                ClientTheme.ACCENT
        );

        drawKey(graphics, mc, "W", x + 23, y, w);
        drawKey(graphics, mc, "A", x, y + 19, a);
        drawKey(graphics, mc, "S", x + 23, y + 19, s);
        drawKey(graphics, mc, "D", x + 46, y + 19, d);

        graphics.fill(
                x, y + 39,
                x + 31, y + 53,
                ClientTheme.PANEL_LIGHT
        );

        graphics.fill(
                x + 34, y + 39,
                x + 65, y + 53,
                ClientTheme.PANEL_LIGHT
        );

        graphics.text(
                mc.font,
                "L " + leftCps,
                x + 3,
                y + 42,
                mc.options.keyAttack.isDown()
                        ? ClientTheme.ACCENT_LIGHT
                        : ClientTheme.TEXT
        );

        graphics.text(
                mc.font,
                "R " + rightCps,
                x + 37,
                y + 42,
                mc.options.keyUse.isDown()
                        ? ClientTheme.ACCENT_LIGHT
                        : ClientTheme.TEXT
        );
    }

    private static void drawKey(
            net.minecraft.client.gui.GuiGraphicsExtractor graphics,
            Minecraft mc,
            String key,
            int x,
            int y,
            boolean pressed
    ) {
        int background = pressed
                ? ClientTheme.ACCENT
                : ClientTheme.PANEL_LIGHT;

        graphics.fill(
                x, y,
                x + 18, y + 16,
                pressed ? ClientTheme.ACCENT_LIGHT : ClientTheme.BORDER
        );

        graphics.fill(
                x + 1, y + 1,
                x + 17, y + 15,
                background
        );

        int textWidth = mc.font.width(key);

        graphics.text(
                mc.font,
                key,
                x + (18 - textWidth) / 2,
                y + 4,
                ClientTheme.TEXT
        );
    }

    private static int getCps(String text, String label) {
        try {
            int start = text.indexOf(label);

            if (start < 0) {
                return 0;
            }

            start += label.length();

            while (start < text.length()
                    && text.charAt(start) == ' ') {
                start++;
            }

            int end = start;

            while (end < text.length()
                    && Character.isDigit(text.charAt(end))) {
                end++;
            }

            return Integer.parseInt(text.substring(start, end));

        } catch (Exception ignored) {
            return 0;
        }
    }

    private static void renderPotions(
            net.minecraft.client.gui.GuiGraphicsExtractor graphics,
            Minecraft mc,
            HudModule hud
    ) {
        int x = hud.getX();
        int y = hud.getY();

        if (MC_PLAYER_UNAVAILABLE(mc)) {
            return;
        }

        var effects = mc.player.getActiveEffects();

        int width = mc.font.width("POTIONS") + 12;

        for (MobEffectInstance effect : effects) {
            String name = effect.getEffect().value()
                    .getDisplayName().getString();

            String level = toRoman(effect.getAmplifier() + 1);
            String timer = formatDuration(effect.getDuration());

            int rowWidth = 10 + 5
                    + mc.font.width(name + " " + level)
                    + 8
                    + mc.font.width(timer);

            width = Math.max(width, rowWidth);
        }

        if (effects.isEmpty()) {
            width = Math.max(width, mc.font.width("No active effects") + 12);
        }

        int height = 18 + Math.max(1, effects.size()) * 14;

        // Main background
        graphics.fill(
                x - 4, y - 4,
                x + width + 5, y + height,
                ClientTheme.PANEL
        );

        // Accent border
        graphics.fill(
                x - 4, y - 4,
                x - 2, y + height,
                ClientTheme.ACCENT
        );

        // Header
        graphics.text(
                mc.font,
                "POTIONS",
                x,
                y,
                ClientTheme.ACCENT_LIGHT
        );

        graphics.fill(
                x,
                y + 12,
                x + width - 2,
                y + 13,
                ClientTheme.BORDER
        );

        if (effects.isEmpty()) {
            graphics.text(
                    mc.font,
                    "No active effects",
                    x,
                    y + 19,
                    ClientTheme.TEXT_MUTED
            );
            return;
        }

        int rowY = y + 18;

        for (MobEffectInstance effect : effects) {
            String name = effect.getEffect().value()
                    .getDisplayName().getString();

            int levelNumber = effect.getAmplifier() + 1;
            String level = toRoman(levelNumber);
            String timer = formatDuration(effect.getDuration());

            int effectColor =
                    0xFF000000 | effect.getEffect().value().getColor();

            int timerWidth = mc.font.width(timer);

            // Colored effect indicator
            graphics.fill(
                    x,
                    rowY + 2,
                    x + 10,
                    rowY + 12,
                    effectColor
            );

            // Small highlight inside the indicator
            graphics.fill(
                    x + 2,
                    rowY + 4,
                    x + 4,
                    rowY + 6,
                    0xFFFFFFFF
            );

            // Colored effect name
            graphics.text(
                    mc.font,
                    name,
                    x + 15,
                    rowY + 2,
                    effectColor
            );

            // Effect level
            int levelX = x + 15 + mc.font.width(name) + 4;

            graphics.text(
                    mc.font,
                    level,
                    levelX,
                    rowY + 2,
                    ClientTheme.ACCENT_LIGHT
            );

            // Duration aligned to the right
            graphics.text(
                    mc.font,
                    timer,
                    x + width - timerWidth,
                    rowY + 2,
                    ClientTheme.TEXT
            );

            rowY += 14;
        }
    }

    private static boolean MC_PLAYER_UNAVAILABLE(Minecraft mc) {
        return mc.player == null;
    }

    private static String formatDuration(int ticks) {
        int seconds = ticks / 20;

        return String.format(
                "%d:%02d",
                seconds / 60,
                seconds % 60
        );
    }

    private static String toRoman(int number) {
        return switch (number) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            case 7 -> "VII";
            case 8 -> "VIII";
            case 9 -> "IX";
            case 10 -> "X";
            default -> String.valueOf(number);
        };
    }
}
