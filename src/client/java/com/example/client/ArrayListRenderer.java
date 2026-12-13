package com.example.client;

import com.example.client.module.Module;
import com.example.client.module.impl.ArrayListModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class ArrayListRenderer {

    private static final Map<Module, Float> animations = new HashMap<>();

    private ArrayListRenderer() {}

    public static void render(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();

        boolean enabled = false;

        for (Module module : MyModClient.modules().getModules()) {
            if (module instanceof ArrayListModule && module.isEnabled()) {
                enabled = true;
                break;
            }
        }

        if (!enabled) {
            animations.clear();
            return;
        }

        for (Module module : MyModClient.modules().getModules()) {
            if (module.isEnabled()
                    && !(module instanceof ArrayListModule)) {
                animations.putIfAbsent(module, 0.0f);
            }
        }

        List<Module> visibleModules = new ArrayList<>();

        Iterator<Map.Entry<Module, Float>> iterator =
                animations.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<Module, Float> entry = iterator.next();

            Module module = entry.getKey();
            float progress = entry.getValue();

            float target = module.isEnabled() ? 1.0f : 0.0f;

            progress += (target - progress) * 0.25f;

            if (Math.abs(target - progress) < 0.015f) {
                progress = target;
            }

            entry.setValue(progress);

            if (!module.isEnabled() && progress <= 0.0f) {
                iterator.remove();
                continue;
            }

            visibleModules.add(module);
        }

        visibleModules.sort(
                Comparator.comparingInt(
                        (Module m) -> mc.font.width(m.getName())
                ).reversed()
        );

        int screenWidth = mc.getWindow().getGuiScaledWidth();

        int rightMargin = 8;
        int top = 8;
        int rowHeight = 13;

        for (Module module : visibleModules) {
            String name = module.getName();

            int textWidth = mc.font.width(name);
            float progress = animations.get(module);

            int slideOffset = (int) ((1.0f - progress) * 35);

            int right = screenWidth - rightMargin + slideOffset;
            int left = right - textWidth - 9;

            graphics.fill(
                    left, top + 2,
                    left + 2, top + 11,
                    ClientTheme.ACCENT
            );

            graphics.text(
                    mc.font,
                    name,
                    left + 6,
                    top + 2,
                    ClientTheme.TEXT
            );

            top += rowHeight;
        }
    }
}