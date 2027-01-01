
package com.example.client;

import com.example.client.module.ModuleManager;
import com.example.client.module.impl.KeysModule;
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

    private static boolean wasLeftDown = false;
    private static boolean wasRightDown = false;

    public static ModuleManager modules() {
        return modules;
    }

    @Override
    public void onInitializeClient() {

        modules = new ModuleManager();

        HudLayoutConfig.load();

        KeyMapping.Category category =
                KeyMapping.Category.register(
                        Identifier.fromNamespaceAndPath(MOD_ID, "main")
                );

        openMenuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "key." + MOD_ID + ".open_menu",
                        keyboardType(),
                        InputConstants.KEY_RSHIFT,
                        category
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            modules.tick();

            if (client.player == null) {
                wasLeftDown = false;
                wasRightDown = false;

            } else {

                boolean leftDown = client.options.keyAttack.isDown();
                boolean rightDown = client.options.keyUse.isDown();

                if (leftDown && !wasLeftDown) {
                    registerLeftClick();
                }

                if (rightDown && !wasRightDown) {
                    registerRightClick();
                }

                wasLeftDown = leftDown;
                wasRightDown = rightDown;
            }

            while (openMenuKey.consumeClick()) {
                if (client.player != null) {
                    client.gui.setScreen(new ClickGuiScreen());
                }
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            HudLayoutConfig.save();
            modules.shutdown();
        });

        HudRenderer.register();

        // AppleSkin hunger and saturation overlay
        AppleSkinRenderer.register();

        // Shulker box inventory preview
        ShulkerPreviewRenderer.register();
    }

    private static InputConstants.Type keyboardType() {
        // Minecraft renamed this enum constant between supported versions.
        try {
            return (InputConstants.Type) InputConstants.Type.class.getField("KEYBOARD").get(null);
        } catch (ReflectiveOperationException ignored) {
            try {
                return (InputConstants.Type) InputConstants.Type.class.getField("KEYSYM").get(null);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("No supported keyboard input type found", e);
            }
        }
    }

    private static void registerLeftClick() {
        for (var module : modules.getModules()) {
            if (module instanceof KeysModule keys) {
                keys.registerLeftClick();
                return;
            }
        }
    }

    private static void registerRightClick() {
        for (var module : modules.getModules()) {
            if (module instanceof KeysModule keys) {
                keys.registerRightClick();
                return;
            }
        }
    }
}
