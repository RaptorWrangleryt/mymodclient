
package com.example.client;

import com.example.client.module.HudModule;
import com.example.client.module.Module;
import com.example.client.module.impl.KeysModule;
import com.example.client.module.impl.PotionHudModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class HudEditorScreen extends Screen {

    private static final int SNAP_DISTANCE = 6;
    private static final int SNAP_GAP = 8;
    private static final int GRID_SIZE = 8;

    private HudModule draggedHud;
    private double dragOffsetX;
    private double dragOffsetY;

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int listTop;
    private int maxVisible = 1;
    private int scrollOffset;
    private final List<HudModule> hudModules = new ArrayList<>();
    private final List<Button> hudButtons = new ArrayList<>();

    private int snapLineX = -1;
    private int snapLineY = -1;

    private boolean gridEnabled = false;

    public HudEditorScreen() {
        super(Component.literal("HUD Editor"));
    }

    @Override
    protected void init() {
        hudModules.clear();
        hudButtons.clear();
        for (Module module : MyModClient.modules().getModules()) {
            if (module instanceof HudModule hud) hudModules.add(hud);
        }

        // Keep the controls docked to the right so they don't sit over the
        // usual left-side HUD positions while the user is trying to drag them.
        panelLeft = Math.max(16, width - panelWidth - 16);
        panelTop = 16;
        panelWidth = Math.min(270, Math.max(220, width - 32));
        panelHeight = Math.max(180, height - 32);
        listTop = panelTop + 82;
        int footerTop = panelTop + panelHeight - 54;
        maxVisible = Math.max(1, (footerTop - listTop - 8) / 25);
        scrollOffset = Math.max(0, Math.min(scrollOffset, Math.max(0, hudModules.size() - maxVisible)));

        int buttonX = panelLeft + 14;
        int buttonWidth = panelWidth - 28;
        for (int i = 0; i < hudModules.size(); i++) {
            HudModule element = hudModules.get(i);
            Button button = Button.builder(toggleLabel(element), b -> {
                element.toggle();
                b.setMessage(toggleLabel(element));
                HudLayoutConfig.save();
            }).bounds(buttonX, listTop + i * 25, buttonWidth, 21).build();
            addRenderableWidget(button);
            hudButtons.add(button);
        }

        Button grid = Button.builder(gridLabel(), b -> {
            gridEnabled = !gridEnabled;
            b.setMessage(gridLabel());
        }).bounds(buttonX, footerTop, buttonWidth, 20).build();
        addRenderableWidget(grid);

        Button done = Button.builder(Component.literal("DONE"), b -> onClose())
                .bounds(buttonX, footerTop + 25, buttonWidth, 20).build();
        addRenderableWidget(done);
        updateHudButtons();
    }

    private void updateHudButtons() {
        for (int i = 0; i < hudButtons.size(); i++) {
            boolean visible = i >= scrollOffset && i < scrollOffset + maxVisible;
            Button button = hudButtons.get(i);
            button.visible = visible;
            button.active = visible;
            button.setY(listTop + (i - scrollOffset) * 25);
        }
    }

    private Component gridLabel() {
        return Component.literal(
                "GRID: " + (gridEnabled ? "ON" : "OFF")
        );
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

        // Optional 8x8 alignment grid.
        if (gridEnabled) {
            for (int x = 0; x < this.width; x += GRID_SIZE) {
                graphics.fill(
                        x, 0,
                        x + 1, this.height,
                        0x403A9BFF
                );
            }

            for (int y = 0; y < this.height; y += GRID_SIZE) {
                graphics.fill(
                        0, y,
                        this.width, y + 1,
                        0x403A9BFF
                );
            }
        }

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

        graphics.fill(
                panelLeft + 2, panelTop + 5,
                panelLeft + panelWidth - 2, panelTop + 50,
                0xA0273A52
        );

        // Magnetic snapping guide lines.
        if (draggedHud != null) {
            if (snapLineX >= 0) {
                graphics.fill(
                        snapLineX, 0,
                        snapLineX + 1, this.height,
                        ClientTheme.ACCENT_LIGHT
                );
            }

            if (snapLineY >= 0) {
                graphics.fill(
                        0, snapLineY,
                        this.width, snapLineY + 1,
                        ClientTheme.ACCENT_LIGHT
                );
            }
        }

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
                "Drag a HUD item on the game view",
                panelLeft + 15,
                panelTop + 31,
                ClientTheme.TEXT_MUTED
        );

        graphics.text(
                Minecraft.getInstance().font,
                "Scroll this list to find more",
                panelLeft + 15,
                panelTop + 43,
                ClientTheme.TEXT_MUTED
        );
    }

    private static Component toggleLabel(HudModule hud) {
        return Component.literal(
                (hud.isEnabled() ? "[ON] " : "[OFF] ")
                        + hud.getName()
        );
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= panelLeft && mouseX <= panelLeft + panelWidth
                && mouseY >= listTop && mouseY < panelTop + panelHeight - 58
                && verticalAmount != 0) {
            int next = Math.max(0, Math.min(scrollOffset - (int) Math.signum(verticalAmount),
                    Math.max(0, hudModules.size() - maxVisible)));
            if (next != scrollOffset) {
                scrollOffset = next;
                updateHudButtons();
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(
            MouseButtonEvent event,
            boolean doubleClick
    ) {
        // Give real editor controls first chance to handle clicks. Otherwise a HUD
        // underneath an ON/OFF button can steal the click and make the toggle unusable.
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }

        if (event.button() == 0) {
            for (Module module : MyModClient.modules().getModules()) {
                if (module instanceof HudModule hud && hud.isEnabled()) {
                    int width = getHudWidth(hud);
                    int height = getHudHeight(hud);

                    boolean inside =
                            event.x() >= hud.getX() - 4
                            && event.x() <= hud.getX() + width + 5
                            && event.y() >= hud.getY() - 4
                            && event.y() <= hud.getY() + height;

                    if (inside) {
                        draggedHud = hud;
                        dragOffsetX = event.x() - hud.getX();
                        dragOffsetY = event.y() - hud.getY();
                        // Screen only forwards held-button movement after its drag
                        // state is enabled. Returning true alone skips that vanilla step.
                        setDragging(true);
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent event,
            double deltaX,
            double deltaY
    ) {
        if (event.button() == 0 && draggedHud != null) {
            int x = (int) (event.x() - dragOffsetX);
            int y = (int) (event.y() - dragOffsetY);

            snapLineX = -1;
            snapLineY = -1;

            int width = getHudWidth(draggedHud);
            int height = getHudHeight(draggedHud);

            x = Math.max(0, Math.min(x, this.width - width));
            y = Math.max(0, Math.min(y, this.height - height));

            // Screen edge and center snapping.
            int centerX = (this.width - width) / 2;
            int rightX = this.width - width;

            if (Math.abs(x) <= SNAP_DISTANCE) {
                x = 0;
                snapLineX = 0;
            } else if (Math.abs(x - centerX) <= SNAP_DISTANCE) {
                x = centerX;
                snapLineX = this.width / 2;
            } else if (Math.abs(x - rightX) <= SNAP_DISTANCE) {
                x = rightX;
                snapLineX = this.width;
            }

            int centerY = (this.height - height) / 2;
            int bottomY = this.height - height;

            if (Math.abs(y) <= SNAP_DISTANCE) {
                y = 0;
                snapLineY = 0;
            } else if (Math.abs(y - centerY) <= SNAP_DISTANCE) {
                y = centerY;
                snapLineY = this.height / 2;
            } else if (Math.abs(y - bottomY) <= SNAP_DISTANCE) {
                y = bottomY;
                snapLineY = this.height;
            }

            // Snap to other enabled HUD elements.
            for (Module module : MyModClient.modules().getModules()) {
                if (!(module instanceof HudModule other)
                        || other == draggedHud
                        || !other.isEnabled()) {
                    continue;
                }

                int otherX = other.getX();
                int otherY = other.getY();
                int otherWidth = getHudWidth(other);
                int otherHeight = getHudHeight(other);

                // Edge alignment.
                if (Math.abs(x - otherX) <= SNAP_DISTANCE) {
                    x = otherX;
                    snapLineX = x;
                } else if (Math.abs(x + width - otherX - otherWidth)
                        <= SNAP_DISTANCE) {
                    x = otherX + otherWidth - width;
                    snapLineX = x + width / 2;
                }

                if (Math.abs(y - otherY) <= SNAP_DISTANCE) {
                    y = otherY;
                    snapLineY = y;
                } else if (Math.abs(y + height - otherY - otherHeight)
                        <= SNAP_DISTANCE) {
                    y = otherY + otherHeight - height;
                    snapLineY = y + height / 2;
                }

                // 8-pixel horizontal spacing.
                int rightGapX = otherX + otherWidth + SNAP_GAP;
                int leftGapX = otherX - width - SNAP_GAP;

                if (Math.abs(x - rightGapX) <= SNAP_DISTANCE) {
                    x = rightGapX;
                    snapLineX = otherX + otherWidth;
                } else if (Math.abs(x - leftGapX) <= SNAP_DISTANCE) {
                    x = leftGapX;
                    snapLineX = otherX;
                }

                // 8-pixel vertical spacing.
                int bottomGapY = otherY + otherHeight + SNAP_GAP;
                int topGapY = otherY - height - SNAP_GAP;

                if (Math.abs(y - bottomGapY) <= SNAP_DISTANCE) {
                    y = bottomGapY;
                    snapLineY = otherY + otherHeight;
                } else if (Math.abs(y - topGapY) <= SNAP_DISTANCE) {
                    y = topGapY;
                    snapLineY = otherY;
                }
            }

            // Keep final position inside the screen.
            x = Math.max(0, Math.min(x, this.width - width));
            y = Math.max(0, Math.min(y, this.height - height));

            draggedHud.setPosition(x, y);
            return true;
        }

        return super.mouseDragged(event, deltaX, deltaY);
    }

    private static int getHudWidth(HudModule hud) {
        Minecraft mc = Minecraft.getInstance();

        if (hud instanceof PotionHudModule) {
            int width = mc.font.width("POTIONS") + 12;

            if (mc.player != null) {
                for (var effect : mc.player.getActiveEffects()) {
                    String name = effect.getEffect().value()
                            .getDisplayName().getString();

                    String level = toRoman(effect.getAmplifier() + 1);

                    String timer = String.format(
                            "%d:%02d",
                            effect.getDuration() / 1200,
                            (effect.getDuration() / 20) % 60
                    );

                    int rowWidth = 15
                            + mc.font.width(name + " " + level)
                            + 8
                            + mc.font.width(timer);

                    width = Math.max(width, rowWidth);
                }
            }

            return width + 9;
        }

        if (hud instanceof KeysModule) {
            return 70;
        }

        return mc.font.width(hud.getText()) + 8;
    }

    private static int getHudHeight(HudModule hud) {
        if (hud instanceof PotionHudModule) {
            int effects = Minecraft.getInstance().player == null
                    ? 0
                    : Minecraft.getInstance().player.getActiveEffects().size();

            return 22 + Math.max(1, effects) * 14;
        }

        if (hud instanceof KeysModule) {
            return 57;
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
