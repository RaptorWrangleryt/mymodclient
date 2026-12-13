
package com.example.client;

import com.example.client.module.impl.AppleSkinModule;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public final class AppleSkinRenderer {

    private AppleSkinRenderer() {}

    private static final Identifier FOOD_EMPTY =
            Identifier.fromNamespaceAndPath("minecraft", "hud/food_empty");
    private static final Identifier FOOD_FULL =
            Identifier.fromNamespaceAndPath("minecraft", "hud/food_full");
    private static final Identifier FOOD_HALF =
            Identifier.fromNamespaceAndPath("minecraft", "hud/food_half");

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.FOOD_BAR,
                Identifier.fromNamespaceAndPath(
                        MyModClient.MOD_ID,
                        "appleskin"
                ),
                (graphics, deltaTracker) -> render(graphics)
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || MyModClient.modules() == null) {
            return;
        }

        boolean enabled = false;

        for (var module : MyModClient.modules().getModules()) {
            if (module instanceof AppleSkinModule appleSkin) {
                enabled = appleSkin.isEnabled();
                break;
            }
        }

        if (!enabled) {
            return;
        }

        int right = graphics.guiWidth() / 2 + 91;
        int foodY = graphics.guiHeight() - 39;

        // Actual saturation row, above the normal hunger bar.
        float saturation = mc.player.getFoodData().getSaturationLevel();
        drawFoodRow(graphics, right, foodY - 10, saturation);

        // Predicted hunger when holding edible food.
        ItemStack held = mc.player.getMainHandItem();
        FoodProperties food = held.get(DataComponents.FOOD);

        if (food == null) {
            held = mc.player.getOffhandItem();
            food = held.get(DataComponents.FOOD);
        }

        if (food == null) {
            return;
        }

        int currentFood = mc.player.getFoodData().getFoodLevel();
        int predictedFood = Math.min(
                20,
                currentFood + food.nutrition()
        );

        if (predictedFood > currentFood) {
            drawHungerPreview(
                    graphics,
                    right,
                    foodY,
                    currentFood,
                    predictedFood
            );
        }
    }

    private static void drawFoodRow(
            GuiGraphicsExtractor graphics,
            int right,
            int y,
            float amount
    ) {
        int points = Math.max(0, Math.min(20, Math.round(amount)));

        for (int i = 0; i < 10; i++) {
            int x = right - i * 8 - 9;

            graphics.blitSprite(
                    RenderPipelines.GUI_TEXTURED,
                    FOOD_EMPTY,
                    x, y, 9, 9
            );

            int remaining = points - i * 2;

            if (remaining >= 2) {
                graphics.blitSprite(
                        RenderPipelines.GUI_TEXTURED,
                        FOOD_FULL,
                        x, y, 9, 9
                );
            } else if (remaining == 1) {
                graphics.blitSprite(
                        RenderPipelines.GUI_TEXTURED,
                        FOOD_HALF,
                        x, y, 9, 9
                );
            }
        }
    }

    private static void drawHungerPreview(
            GuiGraphicsExtractor graphics,
            int right,
            int y,
            int current,
            int predicted
    ) {
        for (int i = 0; i < 10; i++) {
            int before = Math.max(0, Math.min(2, current - i * 2));
            int after = Math.max(0, Math.min(2, predicted - i * 2));

            if (after <= before) {
                continue;
            }

            int x = right - i * 8 - 9;

            Identifier sprite = after == 2 ? FOOD_FULL : FOOD_HALF;

            graphics.blitSprite(
                    RenderPipelines.GUI_TEXTURED,
                    sprite,
                    x, y, 9, 9,
                    0xAAFFFFFF
            );
        }
    }
}
