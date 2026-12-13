
package com.example.client;

import com.example.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class ClickGuiScreen extends Screen {

    private int panelLeft, panelTop, panelWidth, panelHeight;
    private int buttonWidth, buttonHeight, gap;
    private int startX, startY, rowStep;
    private int rowsPerColumn, columns;
    private int footerY;

    private float animation = 0.0f;
    private boolean closing = false;

    private final List<Button> animatedButtons = new ArrayList<>();
    private final List<Integer> buttonBaseY = new ArrayList<>();

    public ClickGuiScreen() {
        super(Component.literal("RaptorClient"));
    }

    @Override
    protected void init() {
        animatedButtons.clear();
        buttonBaseY.clear();

        List<Module> modules = MyModClient.modules().getModules();

        panelWidth = Math.min(1100, Math.max(1, width - 32));
        panelHeight = Math.max(1, height - 32);

        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;

        gap = 10;

        int headerHeight = 62;
        int footerHeight = 52;

        int contentTop = panelTop + headerHeight + 22;
        footerY = panelTop + panelHeight - footerHeight;

        int contentHeight = Math.max(12, footerY - contentTop - 12);

        rowsPerColumn = Math.max(
                1,
                Math.min(7, contentHeight / 34)
        );

        rowsPerColumn = Math.min(
                rowsPerColumn,
                Math.max(1, modules.size())
        );

        columns = Math.max(
                1,
                (modules.size() + rowsPerColumn - 1) / rowsPerColumn
        );

        int availableWidth = Math.max(1, panelWidth - 48);

        buttonWidth = Math.max(
                1,
                (availableWidth - (columns - 1) * gap) / columns
        );

        rowStep = Math.max(1, contentHeight / rowsPerColumn);
        buttonHeight = Math.max(1, Math.min(29, rowStep - 4));

        int totalWidth = columns * buttonWidth
                + (columns - 1) * gap;

        startX = panelLeft + (panelWidth - totalWidth) / 2;
        startY = contentTop;

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);

            int column = i / rowsPerColumn;
            int row = i % rowsPerColumn;

            int x = startX + column * (buttonWidth + gap);
            int y = startY + row * rowStep;

            Button button = Button.builder(
                    label(module),
                    b -> {
                        if (!closing) {
                            module.toggle();
                            b.setMessage(label(module));
                        }
                    }
            ).bounds(x, y, buttonWidth, buttonHeight).build();

            addRenderableWidget(button);
            animatedButtons.add(button);
            buttonBaseY.add(y);
        }

        int footerButtonWidth = Math.max(
                1,
                Math.min(170, (panelWidth - 48) / 2)
        );

        int footerGap = 12;
        int footerTotal = footerButtonWidth * 2 + footerGap;
        int footerStartX = panelLeft
                + (panelWidth - footerTotal) / 2;

        int footerButtonHeight = Math.max(
                1,
                Math.min(30, footerHeight - 10)
        );

        Button hudButton = Button.builder(
                Component.literal("HUD EDITOR"),
                b -> {
                    if (!closing) {
                        Minecraft.getInstance().gui.setScreen(
                                new HudEditorScreen()
                        );
                    }
                }
        ).bounds(
                footerStartX,
                footerY + 6,
                footerButtonWidth,
                footerButtonHeight
        ).build();

        addRenderableWidget(hudButton);
        animatedButtons.add(hudButton);
        buttonBaseY.add(footerY + 6);

        Button doneButton = Button.builder(
                Component.literal("DONE"),
                b -> closing = true
        ).bounds(
                footerStartX + footerButtonWidth + footerGap,
                footerY + 6,
                footerButtonWidth,
                footerButtonHeight
        ).build();

        addRenderableWidget(doneButton);
        animatedButtons.add(doneButton);
        buttonBaseY.add(footerY + 6);
    }

    @Override
    public void tick() {
        if (closing) {
            animation = Math.max(0.0f, animation - 0.10f);

            if (animation <= 0.0f) {
                super.onClose();
            }
        } else {
            animation = Math.min(1.0f, animation + 0.10f);
        }

        int slide = (int) ((1.0f - animation) * 18);

        for (int i = 0; i < animatedButtons.size(); i++) {
            Button button = animatedButtons.get(i);
            button.setY(buttonBaseY.get(i) + slide);
            button.visible = !closing;
        }
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        Minecraft mc = Minecraft.getInstance();

        int slide = (int) ((1.0f - animation) * 18);

        // Soft dark background
        graphics.fill(
                0, 0, width, height,
                0xB0081424
        );

        // Soft electric-blue panel glow
        roundedFill(
                graphics,
                panelLeft - 3,
                panelTop - 3 + slide,
                panelWidth + 6,
                panelHeight + 6,
                10,
                0x30258BFF
        );

        // Main rounded glass panel
        roundedFill(
                graphics,
                panelLeft,
                panelTop + slide,
                panelWidth,
                panelHeight,
                10,
                0xF0182638
        );

        // Top accent
        roundedFill(
                graphics,
                panelLeft + 2,
                panelTop + 2 + slide,
                panelWidth - 4,
                3,
                2,
                ClientTheme.ACCENT
        );

        // Rounded header
        roundedFill(
                graphics,
                panelLeft + 9,
                panelTop + 10 + slide,
                panelWidth - 18,
                45,
                7,
                0xFF22364D
        );

        roundedFill(
                graphics,
                panelLeft + 14,
                panelTop + 17 + slide,
                3,
                30,
                2,
                ClientTheme.ACCENT
        );

        // Branding
        graphics.text(
                mc.font,
                "RAPTOR CLIENT",
                panelLeft + 25,
                panelTop + 18 + slide,
                ClientTheme.ACCENT_LIGHT
        );

        graphics.text(
                mc.font,
                "CRYSTAL PVP  /  VERSION 26.2",
                panelLeft + 25,
                panelTop + 35 + slide,
                ClientTheme.TEXT_MUTED
        );

        // Active module count
        int enabled = 0;

        for (Module module : MyModClient.modules().getModules()) {
            if (module.isEnabled()) {
                enabled++;
            }
        }

        String countText = enabled + " ACTIVE";
        int countWidth = mc.font.width(countText);

        roundedFill(
                graphics,
                panelLeft + panelWidth - countWidth - 36,
                panelTop + 18 + slide,
                countWidth + 20,
                19,
                8,
                0xFF173D59
        );

        graphics.text(
                mc.font,
                countText,
                panelLeft + panelWidth - countWidth - 26,
                panelTop + 24 + slide,
                ClientTheme.ACCENT_LIGHT
        );

        // Section title
        graphics.text(
                mc.font,
                "MODULES",
                panelLeft + 15,
                panelTop + 70 + slide,
                ClientTheme.ACCENT_LIGHT
        );

        roundedFill(
                graphics,
                panelLeft + 78,
                panelTop + 74 + slide,
                panelWidth - 94,
                1,
                1,
                ClientTheme.BORDER
        );

        // Module cards
        List<Module> modules = MyModClient.modules().getModules();

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);

            int column = i / rowsPerColumn;
            int row = i % rowsPerColumn;

            int x = startX + column * (buttonWidth + gap);
            int y = startY + row * rowStep + slide;

            drawStyledButton(
                    graphics,
                    module.getName(),
                    x, y,
                    buttonWidth, buttonHeight,
                    mouseX, mouseY,
                    module.isEnabled()
            );
        }

        // Footer separator
        roundedFill(
                graphics,
                panelLeft + 12,
                footerY + slide,
                panelWidth - 24,
                1,
                1,
                ClientTheme.BORDER
        );

        int footerButtonWidth = Math.max(
                1,
                Math.min(170, (panelWidth - 48) / 2)
        );

        int footerStartX = panelLeft
                + (panelWidth - (footerButtonWidth * 2 + 12)) / 2;

        int footerButtonHeight = Math.max(
                1,
                Math.min(30, panelTop + panelHeight - footerY - 10)
        );

        drawStyledButton(
                graphics,
                "HUD EDITOR",
                footerStartX,
                footerY + 6 + slide,
                footerButtonWidth,
                footerButtonHeight,
                mouseX,
                mouseY,
                true
        );

        drawStyledButton(
                graphics,
                "DONE",
                footerStartX + footerButtonWidth + 12,
                footerY + 6 + slide,
                footerButtonWidth,
                footerButtonHeight,
                mouseX,
                mouseY,
                false
        );
    }

    private void drawStyledButton(
            GuiGraphicsExtractor graphics,
            String text,
            int x, int y,
            int width, int height,
            int mouseX, int mouseY,
            boolean enabled
    ) {
        boolean hovered = mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + height;

        int background = hovered
                ? 0xFF29415D
                : enabled ? 0xFF1B3048 : 0xFF202C3D;

        int border = hovered
                ? ClientTheme.ACCENT_LIGHT
                : enabled ? ClientTheme.ACCENT : ClientTheme.BORDER;

        // Soft hover glow
        if (hovered) {
            roundedFill(
                    graphics,
                    x - 2, y - 2,
                    width + 4, height + 4,
                    9,
                    0x40258BFF
            );
        }

        // Rounded card border
        roundedFill(
                graphics,
                x, y,
                width, height,
                7,
                border
        );

        // Rounded card interior
        if (width > 4 && height > 4) {
            roundedFill(
                    graphics,
                    x + 1, y + 1,
                    width - 2, height - 2,
                    6,
                    background
            );
        }

        // Small active indicator
        if (enabled && width > 12 && height > 10) {
            roundedFill(
                    graphics,
                    x + 7,
                    y + 7,
                    3,
                    height - 14,
                    2,
                    ClientTheme.ACCENT_LIGHT
            );
        }

        String status = enabled ? "ON" : "OFF";
        int statusWidth = Minecraft.getInstance().font.width(status);

        int availableTextWidth = Math.max(
                1,
                width - statusWidth - 30
        );

        String displayText = fitText(text, availableTextWidth);

        int textY = y + Math.max(0, (height - 8) / 2);

        graphics.text(
                Minecraft.getInstance().font,
                displayText,
                x + 16,
                textY,
                enabled ? ClientTheme.TEXT : ClientTheme.TEXT_MUTED
        );

        // Rounded status pill
        roundedFill(
                graphics,
                x + width - statusWidth - 14,
                y + Math.max(1, (height - 17) / 2),
                statusWidth + 8,
                17,
                8,
                enabled ? 0xFF174B66 : 0xFF303D50
        );

        graphics.text(
                Minecraft.getInstance().font,
                status,
                x + width - statusWidth - 10,
                textY,
                enabled ? ClientTheme.ACCENT_LIGHT : ClientTheme.TEXT_MUTED
        );
    }

    private static void roundedFill(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int width,
            int height,
            int radius,
            int color
    ) {
        if (width <= 0 || height <= 0) {
            return;
        }

        int r = Math.max(
                0,
                Math.min(radius, Math.min(width / 2, height / 2))
        );

        for (int row = 0; row < height; row++) {
            int inset = 0;

            if (r > 0 && row < r) {
                int dy = r - row;
                inset = r - (int) Math.sqrt(r * r - dy * dy);
            } else if (r > 0 && row >= height - r) {
                int dy = row - (height - r - 1);
                inset = r - (int) Math.sqrt(r * r - dy * dy);
            }

            if (width - inset * 2 > 0) {
                graphics.fill(
                        x + inset,
                        y + row,
                        x + width - inset,
                        y + row + 1,
                        color
                );
            }
        }
    }

    private String fitText(String text, int maxWidth) {
        var font = Minecraft.getInstance().font;

        if (font.width(text) <= maxWidth) {
            return text;
        }

        String result = text;

        while (!result.isEmpty()
                && font.width(result + "...") > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }

        return result.isEmpty() ? "" : result + "...";
    }

    private static Component label(Module module) {
        return Component.literal(
                (module.isEnabled() ? "●  " : "○  ")
                        + module.getName()
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
