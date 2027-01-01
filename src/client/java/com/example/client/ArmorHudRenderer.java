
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

        ArmorHudModule armorHud = null;
        for (var module : MyModClient.modules().getModules()) {
            if (module instanceof ArmorHudModule hud && hud.isEnabled()) {
                armorHud = hud;
                break;
            }
        }
        if (armorHud == null) return;

        // The HUD editor controls these saved coordinates.
        int x = armorHud.getX();
        int y = armorHud.getY();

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
