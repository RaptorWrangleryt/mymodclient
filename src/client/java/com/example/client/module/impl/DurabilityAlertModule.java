package com.example.client.module.impl;

import com.example.client.module.Module;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;

/** Warns once when the held tool or weapon is close to breaking. */
public class DurabilityAlertModule extends Module {
    private boolean warned;
    private Item lastItem;

    public DurabilityAlertModule() {
        super("Durability Alert", "Warns when your held item has 10% durability left");
    }

    @Override
    public void onTick() {
        if (MC.player == null) {
            warned = false;
            lastItem = null;
            return;
        }
        ItemStack stack = MC.player.getMainHandItem();
        Item item = stack.getItem();
        if (item != lastItem) {
            lastItem = item;
            warned = false;
        }
        if (!stack.isDamageableItem()) return;

        int remaining = stack.getMaxDamage() - stack.getDamageValue();
        int threshold = Math.max(1, stack.getMaxDamage() / 10);
        if (remaining <= threshold && !warned) {
            MC.player.displayClientMessage(Component.literal("§c[Raptor] " + stack.getHoverName().getString() + " is almost broken!"), true);
            warned = true;
        } else if (remaining > threshold) {
            warned = false;
        }
    }

    @Override
    protected void onDisable() {
        warned = false;
        lastItem = null;
    }
}
