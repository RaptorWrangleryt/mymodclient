
package com.example.client;

public final class ClientTheme {

    private ClientTheme() {}

    // Permanent dark backgrounds
    public static final int BACKGROUND = 0xF0101724;
    public static final int PANEL = 0xF01C2A3D;
    public static final int PANEL_LIGHT = 0xF0273A52;

    // Customizable accent colors
    public static int ACCENT = 0xFF258BFF;
    public static int ACCENT_LIGHT = 0xFF60B5FF;
    public static int ACCENT_DARK = 0xFF1558B0;

    // Text
    public static final int TEXT = 0xFFFFFFFF;
    public static final int TEXT_MUTED = 0xFF9DB0C8;

    // Module states
    public static int ENABLED = ACCENT;
    public static final int DISABLED = 0xFF526176;

    // Borders and effects
    public static int BORDER = 0xFF344B68;
    public static final int SHADOW = 0x90000000;

    public static void setAccent(int color) {
        ACCENT = color;
        ACCENT_LIGHT = lighten(color, 0.35f);
        ACCENT_DARK = darken(color, 0.45f);
        ENABLED = color;
        BORDER = darken(color, 0.25f);
    }

    private static int lighten(int color, float amount) {
        int r = (color >> 16) & 255;
        int g = (color >> 8) & 255;
        int b = color & 255;

        r += (int) ((255 - r) * amount);
        g += (int) ((255 - g) * amount);
        b += (int) ((255 - b) * amount);

        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int darken(int color, float amount) {
        int r = (int) (((color >> 16) & 255) * (1 - amount));
        int g = (int) (((color >> 8) & 255) * (1 - amount));
        int b = (int) ((color & 255) * (1 - amount));

        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
