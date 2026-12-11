package com.example.client;

import com.example.client.module.HudModule;
import com.example.client.module.Module;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class HudRenderer {
    private HudRenderer() {}

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MyModClient.MOD_ID, "hud"),
                (graphics, deltaTracker) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.options.hideGui) return;

                    for (Module m : MyModClient.modules().getModules()) {
                        if (m.isEnabled() && m instanceof HudModule hud) {
                            // NOTE: the exact text-drawing method name on the graphics
                            // object (GuiGraphicsExtractor) may differ slightly in 26.2.
                            // Check autocomplete in your IDE if this line doesn't compile.
                            graphics.text(mc.font, hud.getText(), hud.getX(), hud.getY(), 0xFFFFFFFF);
                        }
                    }
                }
        );
    }
}
