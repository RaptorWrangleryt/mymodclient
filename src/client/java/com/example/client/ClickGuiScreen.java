package com.example.client;

import com.example.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final String[] CATEGORIES = {
            "All", "HUD", "Visual", "Combat Info", "Performance",
            "Inventory", "World", "Utilities"
    };

    private final String selectedCategory;
    private int panelLeft, panelTop, panelWidth, panelHeight;
    private int contentLeft, contentTop, contentWidth, rowHeight;
    private int footerY;
    private int animation;
    private boolean closing;
    private final List<Button> animatedButtons = new ArrayList<>();
    private final List<Integer> baseY = new ArrayList<>();

    public ClickGuiScreen() {
        this("All");
    }

    private ClickGuiScreen(String category) {
        super(Component.literal("RaptorClient"));
        this.selectedCategory = category;
    }

    @Override
    protected void init() {
        animatedButtons.clear();
        baseY.clear();

        panelWidth = Math.min(1050, Math.max(360, width - 36));
        panelHeight = Math.min(650, Math.max(300, height - 36));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;

        int header = 68;
        int footer = 48;
        int sidebarWidth = Math.max(112, Math.min(158, panelWidth / 5));
        contentLeft = panelLeft + sidebarWidth + 18;
        contentTop = panelTop + header + 38;
        contentWidth = panelLeft + panelWidth - contentLeft - 18;
        footerY = panelTop + panelHeight - footer;
        rowHeight = 43;

        // Sidebar category navigation
        int categoryY = panelTop + 116;
        for (String category : CATEGORIES) {
            final String target = category;
            Button categoryButton = Button.builder(
                    Component.literal((selectedCategory.equals(category) ? "▌ " : "  ") + category),
                    b -> Minecraft.getInstance().gui.setScreen(new ClickGuiScreen(target))
            ).bounds(panelLeft + 12, categoryY, sidebarWidth - 20, 25).build();
            addRenderableWidget(categoryButton);
            animatedButtons.add(categoryButton);
            baseY.add(categoryY);
            categoryY += 29;
        }

        // Filter the module browser by the selected category.
        List<Module> visible = new ArrayList<>();
        for (Module module : MyModClient.modules().getModules()) {
            if (selectedCategory.equals("All") || module.getCategory().equals(selectedCategory)) {
                visible.add(module);
            }
        }

        int maxRows = Math.max(1, (footerY - contentTop - 8) / rowHeight);
        int shown = Math.min(visible.size(), maxRows);
        for (int i = 0; i < shown; i++) {
            Module module = visible.get(i);
            int y = contentTop + i * rowHeight;
            int toggleWidth = 76;
            int toggleX = contentLeft + contentWidth - toggleWidth;
            Button toggle = Button.builder(
                    Component.literal(module.isEnabled() ? "ON" : "OFF"),
                    b -> {
                        if (!closing) {
                            module.toggle();
                            b.setMessage(Component.literal(module.isEnabled() ? "ON" : "OFF"));
                        }
                    }
            ).bounds(toggleX, y + 5, toggleWidth, 27).build();
            addRenderableWidget(toggle);
            animatedButtons.add(toggle);
            baseY.add(y + 5);
        }

        Button hud = Button.builder(Component.literal("HUD EDITOR"),
                b -> Minecraft.getInstance().gui.setScreen(new HudEditorScreen()))
                .bounds(panelLeft + 16, footerY + 8, 132, 27).build();
        addRenderableWidget(hud);
        animatedButtons.add(hud);
        baseY.add(footerY + 8);

        Button done = Button.builder(Component.literal("DONE"), b -> closing = true)
                .bounds(panelLeft + panelWidth - 116, footerY + 8, 100, 27).build();
        addRenderableWidget(done);
        animatedButtons.add(done);
        baseY.add(footerY + 8);
    }

    @Override
    public void tick() {
        if (closing) {
            animation = Math.max(0, animation - 12);
            if (animation == 0) super.onClose();
        } else {
            animation = Math.min(100, animation + 12);
        }
        int slide = (100 - animation) / 5;
        for (int i = 0; i < animatedButtons.size(); i++) {
            animatedButtons.get(i).setY(baseY.get(i) + slide);
            animatedButtons.get(i).visible = !closing;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Minecraft mc = Minecraft.getInstance();
        int slide = (100 - animation) / 5;
        g.fill(0, 0, width, height, 0xA800080D);
        rounded(g, panelLeft - 3, panelTop - 3 + slide, panelWidth + 6, panelHeight + 6, 12, 0x3025DDBB);
        rounded(g, panelLeft, panelTop + slide, panelWidth, panelHeight, 10, 0xF0101519);
        rounded(g, panelLeft + 1, panelTop + 1 + slide, panelWidth - 2, 3, 2, ClientTheme.ACCENT);

        // Header and brand
        rounded(g, panelLeft + 10, panelTop + 12 + slide, panelWidth - 20, 43, 7, 0xFF171F24);
        rounded(g, panelLeft + 17, panelTop + 19 + slide, 4, 28, 2, ClientTheme.ACCENT);
        g.text(mc.font, "RAPTORCLIENT", panelLeft + 30, panelTop + 19 + slide, 0xFFEAFBF7);
        g.text(mc.font, "UTILITY CLIENT  /  MODULE CONTROL", panelLeft + 30, panelTop + 36 + slide, 0xFF829994);

        int enabled = 0;
        for (Module m : MyModClient.modules().getModules()) if (m.isEnabled()) enabled++;
        String count = enabled + " ON";
        int cw = mc.font.width(count);
        rounded(g, panelLeft + panelWidth - cw - 38, panelTop + 22 + slide, cw + 22, 21, 7, 0xFF17483F);
        g.text(mc.font, count, panelLeft + panelWidth - cw - 27, panelTop + 28 + slide, 0xFF55E5C2);

        // Sidebar
        g.fill(panelLeft + 10, panelTop + 66 + slide, panelLeft + 10 + Math.max(112, Math.min(158, panelWidth / 5)), footerY - 8 + slide, 0xFF121A1F);
        g.text(mc.font, "BROWSE", panelLeft + 18, panelTop + 88 + slide, 0xFF6E8982);
        g.fill(panelLeft + 18, panelTop + 104 + slide, panelLeft + 130, panelTop + 105 + slide, 0xFF293B38);

        // Content header
        g.text(mc.font, selectedCategory.toUpperCase(), contentLeft, panelTop + 80 + slide, ClientTheme.ACCENT_LIGHT);
        String sub = selectedCategory.equals("All") ? "Every available feature" : "Features in this category";
        g.text(mc.font, sub, contentLeft, panelTop + 96 + slide, 0xFF829994);
        g.fill(contentLeft, panelTop + 113 + slide, panelLeft + panelWidth - 16, panelTop + 114 + slide, 0xFF293B38);

        List<Module> visible = new ArrayList<>();
        for (Module module : MyModClient.modules().getModules()) {
            if (selectedCategory.equals("All") || module.getCategory().equals(selectedCategory)) visible.add(module);
        }
        int maxRows = Math.max(1, (footerY - contentTop - 8) / rowHeight);
        int shown = Math.min(visible.size(), maxRows);
        for (int i = 0; i < shown; i++) {
            Module module = visible.get(i);
            int y = contentTop + i * rowHeight + slide;
            int rowW = contentWidth;
            int color = module.isEnabled() ? 0xFF18332F : 0xFF171F24;
            rounded(g, contentLeft, y, rowW, 37, 5, color);
            if (module.isEnabled()) g.fill(contentLeft, y + 6, contentLeft + 3, y + 31, ClientTheme.ACCENT);
            String name = module.getName();
            g.text(mc.font, fit(name, Math.max(30, rowW - 180)), contentLeft + 12, y + 6, 0xFFE4F0ED);
            g.text(mc.font, fit(module.getDescription(), Math.max(30, rowW - 180)), contentLeft + 12, y + 21, 0xFF829994);
        }
        if (visible.size() > shown) {
            g.text(mc.font, (visible.size() - shown) + " more modules — increase GUI resolution to view all",
                    contentLeft, footerY - 17 + slide, 0xFF829994);
        }

        g.fill(panelLeft + 12, footerY + slide, panelLeft + panelWidth - 12, footerY + 1 + slide, 0xFF293B38);
        g.text(mc.font, "RIGHT SHIFT  •  OPEN MENU", panelLeft + 165, footerY + 17 + slide, 0xFF60736E);
    }

    private static String fit(String value, int maxWidth) {
        var font = Minecraft.getInstance().font;
        if (font.width(value) <= maxWidth) return value;
        String s = value;
        while (!s.isEmpty() && font.width(s + "...") > maxWidth) s = s.substring(0, s.length() - 1);
        return s.isEmpty() ? "" : s + "...";
    }

    private static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        int radius = Math.max(0, Math.min(r, Math.min(w / 2, h / 2)));
        for (int row = 0; row < h; row++) {
            int inset = 0;
            if (radius > 0 && row < radius) {
                int dy = radius - row;
                inset = radius - (int) Math.sqrt(radius * radius - dy * dy);
            } else if (radius > 0 && row >= h - radius) {
                int dy = row - (h - radius - 1);
                inset = radius - (int) Math.sqrt(radius * radius - dy * dy);
            }
            if (w - inset * 2 > 0) g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    @Override public boolean isPauseScreen() { return false; }
}
