package com.example.client.module.impl;

import com.example.client.module.HudModule;
import net.minecraft.world.item.ItemStack;

public class HeldItemDurabilityModule extends HudModule {
    public HeldItemDurabilityModule() {
        super("Held Item Durability", "Shows remaining durability of your held item", 4, 112);
    }

    @Override
    public String getText() {
        if (MC.player == null) return "Durability: --";
        ItemStack stack = MC.player.getMainHandItem();
        if (stack.isEmpty()) return "Durability: --";
        if (!stack.isDamageableItem()) return stack.getHoverName().getString() + ": Unbreakable";
        int remaining = stack.getMaxDamage() - stack.getDamageValue();
        int percent = Math.round(remaining * 100.0f / stack.getMaxDamage());
        return "Durability: " + percent + "%";
    }
}
