
package com.example.client;

import com.example.client.module.impl.ArmorHudModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class ArmorHudRenderer {

    private ArmorHudRenderer() {}

    public static void render(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || MyModClient.modules() == null) {
            return;
        }

        boolean enabled = false;

        for (var module : MyModClient.modules().getModules()) {
            if (module instanceof ArmorHudModule && module.isEnabled()) {
                enabled = true;
                break;
            }
        }

        if (!enabled) {
            return;
        }

        // Position immediately to the left of the hotbar
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        int x = screenWidth / 2 - 176;
        int y = screenHeight - 19;

        EquipmentSlot[] slots = {
                EquipmentSlot.HEAD,
                EquipmentSlot.CHEST,
                EquipmentSlot.LEGS,
                EquipmentSlot.FEET
        };

        // Draw armor icons horizontally
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = mc.player.getItemBySlot(slots[i]);

            if (stack.isEmpty()) {
                continue;
            }

            int itemX = x + i * 20;

            graphics.item(stack, itemX, y);
            graphics.itemDecorations(mc.font, stack, itemX, y);
        }
    }
}
