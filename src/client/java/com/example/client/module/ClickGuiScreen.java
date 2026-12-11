package com.example.client;

import com.example.client.module.Module;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Simple menu: one button per module, click to toggle it on or off. */
public class ClickGuiScreen extends Screen {
    private static final int ROWS_PER_COLUMN = 8;

    public ClickGuiScreen() {
        super(Component.literal("My Mod Client"));
    }

    @Override
    protected void init() {
        int buttonWidth = 150;
        int buttonHeight = 20;
        int gap = 4;

        List<Module> modules = MyModClient.modules().getModules();
        int columns = (modules.size() + ROWS_PER_COLUMN - 1) / ROWS_PER_COLUMN;
        int totalWidth = columns * buttonWidth + (columns - 1) * gap;
        int startX = this.width / 2 - totalWidth / 2;
        int startY = 40;

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int column = i / ROWS_PER_COLUMN;
            int row = i % ROWS_PER_COLUMN;
            int x = startX + column * (buttonWidth + gap);
            int y = startY + row * (buttonHeight + gap);

            this.addRenderableWidget(Button.builder(label(module), b -> {
                        module.toggle();
                        b.setMessage(label(module));
                    })
                    .bounds(x, y, buttonWidth, buttonHeight)
                    .build());
        }

        int rows = Math.min(modules.size(), ROWS_PER_COLUMN);
        int doneY = startY + rows * (buttonHeight + gap) + 10;
        this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
                .bounds(this.width / 2 - 100, doneY, 200, buttonHeight)
                .build());
    }

    private static Component label(Module module) {
        return Component.literal(module.getName() + ": " + (module.isEnabled() ? "ON" : "OFF"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
