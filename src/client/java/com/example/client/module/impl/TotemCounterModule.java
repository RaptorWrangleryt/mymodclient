
package com.example.client.module.impl;

import com.example.client.module.HudModule;
import net.minecraft.world.item.Items;

public class TotemCounterModule extends HudModule {

    public TotemCounterModule() {
        super("Totem Counter", "Shows your remaining totems", 8, 110);
    }

    @Override
    public String getText() {
        if (MC.player == null) {
            return "Totems: 0";
        }

        int count = 0;

        for (int i = 0; i < MC.player.getInventory().getContainerSize(); i++) {
            if (MC.player.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)) {
                count += MC.player.getInventory().getItem(i).getCount();
            }
        }

        return "Totems: " + count;
    }
}
