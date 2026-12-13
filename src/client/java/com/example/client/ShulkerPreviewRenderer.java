
package com.example.client;

import com.example.client.module.Module;
import com.example.client.module.impl.ShulkerPreviewModule;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.List;

public final class ShulkerPreviewRenderer {

    private static final int SLOT_SIZE = 18;
    private static final int COLUMNS = 9;
    private static final int ROWS = 3;

    private static final int PANEL_WIDTH = 172;
    private static final int PANEL_HEIGHT = 84;

    private static final int BLUE = 0xFF168BFF;
    private static final int PANEL = 0xF0181D2B;
    private static final int SLOT_BACKGROUND = 0xFF30394A;

    private ShulkerPreviewRenderer() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof AbstractContainerScreen<?> containerScreen) {
                ScreenEvents.afterExtract(screen).register(
                        (currentScreen, graphics, mouseX, mouseY, tickDelta) ->
                                render(containerScreen, graphics, mouseX, mouseY)
                );
            }
        });
    }

    private static boolean isEnabled() {
        if (MyModClient.modules() == null) {
            return false;
        }

        for (Module module : MyModClient.modules().getModules()) {
            if (module instanceof ShulkerPreviewModule) {
                return module.isEnabled();
            }
        }

        return false;
    }

    private static boolean isRecipeBookVisible(InventoryScreen screen) {
        for (var child : screen.children()) {
            if (child instanceof RecipeBookComponent<?> recipeBook) {
                return recipeBook.isVisible();
            }
        }

        return false;
    }

    private static void render(
            AbstractContainerScreen<?> screen,
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY
    ) {
        if (!isEnabled()) {
            return;
        }

        if (!(screen instanceof InventoryScreen inventoryScreen)) {
            return;
        }

        int left = (screen.width - 176) / 2;
        int top = (screen.height - 166) / 2;

        if (screen.width >= 379 && isRecipeBookVisible(inventoryScreen)) {
            left = 177 + (screen.width - 176 - 200) / 2;
        }

        Slot hovered = null;

        for (Slot slot : screen.getMenu().slots) {
            int slotX = left + slot.x;
            int slotY = top + slot.y;

            if (mouseX >= slotX && mouseX < slotX + 16
                    && mouseY >= slotY && mouseY < slotY + 16) {
                hovered = slot;
                break;
            }
        }

        if (hovered == null) {
            return;
        }

        ItemStack stack = hovered.getItem();

        if (stack.isEmpty()) {
            return;
        }

        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);

        if (contents == null) {
            return;
        }

        NonNullList<ItemStack> items =
                NonNullList.withSize(27, ItemStack.EMPTY);

        contents.copyInto(items);

        int panelX = mouseX + 14;
        int panelY = mouseY + 14;

        if (panelX + PANEL_WIDTH > graphics.guiWidth()) {
            panelX = mouseX - PANEL_WIDTH - 14;
        }

        if (panelY + PANEL_HEIGHT > graphics.guiHeight()) {
            panelY = graphics.guiHeight() - PANEL_HEIGHT - 4;
        }

        panelX = Math.max(4, panelX);
        panelY = Math.max(4, panelY);

        drawPanel(graphics, panelX, panelY, items);
    }

    private static void drawPanel(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            List<ItemStack> items
    ) {
        graphics.fill(
                x - 1, y - 1,
                x + PANEL_WIDTH + 1,
                y + PANEL_HEIGHT + 1,
                BLUE
        );

        graphics.fill(
                x, y,
                x + PANEL_WIDTH,
                y + PANEL_HEIGHT,
                PANEL
        );

        Minecraft mc = Minecraft.getInstance();

        graphics.text(
                mc.font,
                "Shulker Contents",
                x + 7,
                y + 5,
                0xFFFFFFFF
        );

        int startX = x + 4;
        int startY = y + 20;

        for (int i = 0; i < ROWS * COLUMNS; i++) {
            int column = i % COLUMNS;
            int row = i / COLUMNS;

            int slotX = startX + column * SLOT_SIZE;
            int slotY = startY + row * SLOT_SIZE;

            graphics.fill(
                    slotX,
                    slotY,
                    slotX + 16,
                    slotY + 16,
                    SLOT_BACKGROUND
            );

            ItemStack item = items.get(i);

            if (!item.isEmpty()) {
                graphics.item(item, slotX, slotY);
                graphics.itemDecorations(
                        mc.font,
                        item,
                        slotX,
                        slotY
                );
            }
        }
    }
}
