package com.example.client.module;

/** A module that draws one line of text on the HUD. */
public abstract class HudModule extends Module {
    private int x, y;

    protected HudModule(String name, String description, int x, int y) {
        super(name, description);
        this.x = x;
        this.y = y;
        setEnabled(true);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }

    public abstract String getText();
}
