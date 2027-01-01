package com.example.client.module;

import net.minecraft.client.Minecraft;

/** Base class for every feature in the client. */
public abstract class Module {
    protected static final Minecraft MC = Minecraft.getInstance();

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
                 "Keys", "Array List", "Potion HUD", "Ping", "AppleSkin",
                 "Biome", "World Time", "Weather", "Held Item Durability",
                 "Food Level" -> "HUD";
            case "Armor HUD", "Durability Alert" -> "Inventory";
            case "Fullbright", "No Clouds", "Shulker Preview" -> "Visual";
            case "Crystal Tracking" -> "Combat Info";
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
