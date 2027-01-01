package com.example.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Base class for every feature in the client. */
public abstract class Module {
    protected static final Minecraft MC = Minecraft.getInstance();

    /**
     * Displays a client-side action-bar alert across the supported Minecraft versions.
     * Minecraft 26.3 renamed displayClientMessage(Component, boolean) to
     * sendOverlayMessage(Component), so resolve the available method at runtime.
     */
    protected static void showOverlayMessage(Component message) {
        if (MC.player == null) return;
        try {
            MC.player.getClass()
                .getMethod("sendOverlayMessage", Component.class)
                .invoke(MC.player, message);
        } catch (NoSuchMethodException olderVersion) {
            try {
                MC.player.getClass()
                    .getMethod("displayClientMessage", Component.class, boolean.class)
                    .invoke(MC.player, message, true);
            } catch (ReflectiveOperationException ignored) {
                // Keep an optional alert from crashing the client if mappings change again.
            }
        } catch (ReflectiveOperationException ignored) {
            // Keep an optional alert from crashing the client if mappings change again.
        }
    }

    private final String name;
    private final String description;
    private boolean enabled;

    protected Module(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isEnabled() { return enabled; }

    /** User-facing section used by the RaptorClient module browser. */
    public String getCategory() {
        if (name.startsWith("GUI Color")) return "Utilities";
        return switch (name) {
            case "FPS", "Totem Counter", "Crystal Counter",
                 "Coordinates", "Clock", "Speed", "Direction", "Memory",
                 "Keys", "Array List", "Potion HUD", "Effect Timer", "Ping", "AppleSkin",
                 "Biome", "World Time", "Weather", "Held Item Durability",
                 "Food Level" -> "HUD";
            case "Armor HUD", "Durability Alert" -> "Inventory";
            case "Fullbright", "No Clouds", "Shulker Preview" -> "Visual";
            case "Crystal Tracking", "Nearby Players", "Target Info", "Crystal Range" -> "Combat Info";
            case "Low Health Alert", "Low Food Alert" -> "Utilities";
            case "Low Render Distance", "Low Particles", "Entity Distance",
                 "Biome Blend" -> "Performance";
            default -> "World";
        };
    }

    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable(); else onDisable();
    }

    protected void onEnable() {}
    protected void onDisable() {}

    /** Called every client tick while enabled. */
    public void onTick() {}
}
