package com.example.client;

import com.example.client.module.Module;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Simple menu: one button per module, click to toggle it on or off. */
public class ClickGuiScreen extends Screen {

    public ClickGuiScreen() {
        super(Component.literal("My Mod Client"));
    }

    @Override
    protected void init() {
        int buttonWidth = 200;
        int buttonHeight = 20;
        int gap = 4;
        int x = this.width / 2 - buttonWidth / 2;
        int y = 40;

        for (Module module : MyModClient.modules().getModules()) {
            Button button = Button.builder(label(module), b -> {
                        module.toggle();
                        b.setMessage(label(module));
                    })
                    .bounds(x, y, buttonWidth, buttonHeight)
                    .build();
            this.addRenderableWidget(button);
            y += buttonHeight + gap;
        }

        // Done button at the bottom
        this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
                .bounds(x, y + 10, buttonWidth, buttonHeight)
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
