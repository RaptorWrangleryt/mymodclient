
package com.example.client;

import com.example.client.module.HudModule;
import com.example.client.module.Module;
import com.example.client.module.impl.KeysModule;
import com.example.client.module.impl.ArmorHudModule;
import com.example.client.module.impl.PotionHudModule;
import com.example.client.module.impl.ArrayListModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;


public class HudEditorScreen extends Screen {

    private static final int SNAP_DISTANCE = 6;
    private static final int SNAP_GAP = 8;

    private HudModule draggedHud;
    private double dragOffsetX;
    private double dragOffsetY;

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;

    private int snapLineX = -1;
    private int snapLineY = -1;


    public HudEditorScreen() {
        super(Component.literal("HUD Editor"));
    }

    @Override
    protected void init() {
        // Keep the instruction panel out of the default HUD positions.
        panelWidth = Math.min(220, Math.max(180, width - 32));
        panelLeft = Math.max(16, width - panelWidth - 16);
        panelTop = 16;
        panelHeight = 56;
    }

    // The HUD editor must keep the live world sharp so HUD elements remain easy to see and grab.
    @Override
    protected void extractBlurredBackground(GuiGraphicsExtractor graphics) {
        // Intentionally no-op: do not blur the game behind the editor.
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        // Very transparent overlay: Minecraft remains visible.
        graphics.fill(
                0, 0, this.width, this.height,
                0x28081424
        );

        // Translucent editor panel.
        graphics.fill(
                panelLeft, panelTop,
                panelLeft + panelWidth, panelTop + panelHeight,
                0xC01C2A3D
        );

        graphics.fill(
                panelLeft, panelTop,
                panelLeft + panelWidth, panelTop + 4,
                ClientTheme.ACCENT
        );

        super.extractRenderState(graphics, mouseX, mouseY, delta);

        graphics.text(
                Minecraft.getInstance().font,
                "HUD EDITOR",
                panelLeft + 15,
                panelTop + 15,
                ClientTheme.ACCENT_LIGHT
        );

        graphics.text(
                Minecraft.getInstance().font,
                "Click and drag any HUD element  ·  ESC to close",
                panelLeft + 15,
                panelTop + 34,
                ClientTheme.TEXT_MUTED
        );
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        // No editor buttons or toggle widgets: every left click is tested against
        // the visible HUDs first, including HUDs underneath the instruction panel.
        var modules = MyModClient.modules().getModules();
        for (int i = modules.size() - 1; i >= 0; i--) {
            Module module = modules.get(i);
            if (!(module instanceof HudModule hud) || !hud.isEnabled()) {
                continue;
            }

            int hudWidth = getHudWidth(hud);
            int hudHeight = getHudHeight(hud);
            double left = hud.getX() - 8;
            double top = hud.getY() - 8;
            double right = hud.getX() + hudWidth + 8;
            double bottom = hud.getY() + hudHeight + 8;

            if (event.x() >= left && event.x() <= right
                    && event.y() >= top && event.y() <= bottom) {
                draggedHud = hud;
                // Preserve the exact point grabbed so the HUD follows the cursor
                // without jumping to its top-left corner.
                dragOffsetX = event.x() - hud.getX();
                dragOffsetY = event.y() - hud.getY();
                snapLineX = -1;
                snapLineY = -1;
                setDragging(true);
                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        // Mouse movement is the reliable source of the live cursor position.
        // Do not depend on the drag callback's button-event coordinates.
        if (draggedHud != null) {
            moveDraggedHud(mouseX, mouseY);
        }
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent event,
            double deltaX,
            double deltaY
    ) {
        if (draggedHud != null) {
            // The MouseButtonEvent keeps the original press coordinates on some
            // Minecraft versions. Drag deltas are the changing cursor movement,
            // so accumulate them from the HUD's current position instead.
            int hudWidth = getHudWidth(draggedHud);
            int hudHeight = getHudHeight(draggedHud);
            int x = draggedHud.getX() + (int) Math.round(deltaX);
            int y = draggedHud.getY() + (int) Math.round(deltaY);
            x = Math.max(0, Math.min(x, Math.max(0, this.width - hudWidth)));
            y = Math.max(0, Math.min(y, Math.max(0, this.height - hudHeight)));
            draggedHud.setPosition(x, y);
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    private void moveDraggedHud(double mouseX, double mouseY) {
        int hudWidth = getHudWidth(draggedHud);
        int hudHeight = getHudHeight(draggedHud);

        int x = (int) Math.round(mouseX - dragOffsetX);
        int y = (int) Math.round(mouseY - dragOffsetY);

        x = Math.max(0, Math.min(x, Math.max(0, this.width - hudWidth)));
        y = Math.max(0, Math.min(y, Math.max(0, this.height - hudHeight)));

        draggedHud.setPosition(x, y);
    }

    private static int getHudWidth(HudModule hud) {
        Minecraft mc = Minecraft.getInstance();

        if (hud instanceof ArrayListModule) {
            return ArrayListRenderer.getEditorWidth();
        }

        if (hud instanceof PotionHudModule) {
            int width = 154;
            if (mc.player != null) {
                for (var effect : mc.player.getActiveEffects()) {
                    String name = effect.getEffect().value().getDisplayName().getString();
                    String level = toRoman(effect.getAmplifier() + 1);
                    String timer = String.format("%d:%02d",
                            (effect.getDuration() / 20) / 60,
                            (effect.getDuration() / 20) % 60);
                    width = Math.max(width, 18 + mc.font.width(name + " " + level)
                            + mc.font.width(timer) + 24);
                }
            }
            return width + 10;
        }

        if (hud instanceof KeysModule) {
            return 70;
        }
        if (hud instanceof ArmorHudModule) {
            return 80;
        }

        return mc.font.width(hud.getText()) + 8;
    }

    private static int getHudHeight(HudModule hud) {
        if (hud instanceof ArrayListModule) {
            return ArrayListRenderer.getEditorHeight();
        }

        if (hud instanceof PotionHudModule) {
            int effects = Minecraft.getInstance().player == null
                    ? 0
                    : Minecraft.getInstance().player.getActiveEffects().size();

            return 32 + Math.max(1, effects) * 25;
        }

        if (hud instanceof KeysModule) {
            return 57;
        }
        if (hud instanceof ArmorHudModule) {
            return 18;
        }

        return 16;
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

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0 && draggedHud != null) {
            draggedHud = null;
            snapLineX = -1;
            snapLineY = -1;
            setDragging(false);
            HudLayoutConfig.save();
            return true;
        }

        return super.mouseReleased(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
