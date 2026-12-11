package com.example.client;

import com.example.client.module.ModuleManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class MyModClient implements ClientModInitializer {
    public static final String MOD_ID = "mymodclient";

    private static ModuleManager modules;
    private static KeyMapping openMenuKey;

    public static ModuleManager modules() { return modules; }

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key." + MOD_ID + ".open_menu",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_RSHIFT,
                category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            modules.tick();
            while (openMenuKey.consumeClick()) {
                if (client.player != null) {
                    client.gui.setScreen(new ClickGuiScreen());
                }
            }
        });

        // Put video settings back to normal before the game closes
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> modules.shutdown());

        HudRenderer.register();
    }
}
