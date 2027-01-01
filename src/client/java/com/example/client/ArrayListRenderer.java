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

    public static int getEditorWidth() {
        Minecraft mc = Minecraft.getInstance();
        int width = 0;
        for (Module module : MyModClient.modules().getModules()) {
            if (module.isEnabled() && !(module instanceof ArrayListModule)) {
                width = Math.max(width, mc.font.width(module.getName()) + 9);
            }
        }
        return Math.max(1, width);
    }

    public static int getEditorHeight() {
        int count = 0;
        for (Module module : MyModClient.modules().getModules()) {
            if (module.isEnabled() && !(module instanceof ArrayListModule)) count++;
        }
        return Math.max(1, count) * 13;
    }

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

        int rowHeight = 13;
        int contentWidth = 0;
        for (Module module : visibleModules) {
            contentWidth = Math.max(contentWidth, mc.font.width(module.getName()) + 9);
        }

        ArrayListModule arrayList = null;
        for (Module module : MyModClient.modules().getModules()) {
            if (module instanceof ArrayListModule candidate) {
                arrayList = candidate;
                break;
            }
        }
        if (arrayList == null) return;

        // -1 is the uninitialized position: preserve the original top-right
        // placement once, then let the HUD editor own the coordinates.
        if (arrayList.getX() < 0) {
            arrayList.setPosition(Math.max(0,
                    mc.getWindow().getGuiScaledWidth() - contentWidth - 8), 8);
        }

        int leftEdge = arrayList.getX();
        int top = arrayList.getY();

        for (Module module : visibleModules) {
            String name = module.getName();

            int textWidth = mc.font.width(name);
            float progress = animations.get(module);

            int slideOffset = (int) ((1.0f - progress) * 35);

            int right = leftEdge + contentWidth + slideOffset;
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