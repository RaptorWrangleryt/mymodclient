package com.example.client;

import com.example.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final String[] CATEGORIES = {
            "All", "HUD", "Visual", "Combat Info", "Performance",
            "Inventory", "World", "Utilities"
    };

    private String selectedCategory;
    private int panelLeft, panelTop, panelWidth, panelHeight;
    private int sidebarWidth, contentLeft, contentTop, contentWidth, footerY;
    private int rowHeight = 48;
    private int maxRows = 1;
    private int scrollOffset;
    private List<Module> visibleModules = new ArrayList<>();

    public ClickGuiScreen() { this("All"); }

    private ClickGuiScreen(String category) {
        super(Component.literal("RaptorClient"));
        this.selectedCategory = category;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(1000, Math.max(320, width - 24));
        panelHeight = Math.min(650, Math.max(280, height - 24));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;
        sidebarWidth = Math.max(112, Math.min(164, panelWidth / 5));
        contentLeft = panelLeft + sidebarWidth + 22;
        contentWidth = panelLeft + panelWidth - contentLeft - 20;
        contentTop = panelTop + 137;
        footerY = panelTop + panelHeight - 54;
        maxRows = Math.max(1, (footerY - contentTop - 10) / rowHeight);
        refreshModules();

        // Invisible Screen widgets provide reliable full-area hitboxes.
        // The custom renderer remains responsible for the visible appearance.
        int categoryY = panelTop + 111;
        for (String category : CATEGORIES) {
            final String target = category;
            addRenderableWidget(Button.builder(Component.empty(),
                    b -> Minecraft.getInstance().gui.setScreen(new ClickGuiScreen(target)))
                    .bounds(panelLeft + 18, categoryY - 3, sidebarWidth - 12, 25).build());
            categoryY += 28;
        }

        for (int i = 0; i < Math.min(maxRows, visibleModules.size()); i++) {
            final int slot = i;
            addRenderableWidget(Button.builder(Component.empty(), b -> {
                int index = slot + scrollOffset;
                if (index >= 0 && index < visibleModules.size()) visibleModules.get(index).toggle();
            }).bounds(contentLeft, contentTop + i * rowHeight, contentWidth, 41).build());
        }

        addRenderableWidget(Button.builder(Component.empty(),
                b -> Minecraft.getInstance().gui.setScreen(new HudEditorScreen()))
                .bounds(panelLeft + 18, footerY + 12, 132, 27).build());
        addRenderableWidget(Button.builder(Component.empty(), b -> onClose())
                .bounds(panelLeft + panelWidth - 112, footerY + 12, 94, 27).build());
    }

    private void refreshModules() {
        visibleModules = new ArrayList<>();
        for (Module module : MyModClient.modules().getModules()) {
            if (selectedCategory.equals("All") || module.getCategory().equals(selectedCategory)) {
                visibleModules.add(module);
            }
        }
        scrollOffset = Math.max(0, Math.min(scrollOffset,
                Math.max(0, visibleModules.size() - maxRows)));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Minecraft mc = Minecraft.getInstance();
        g.fill(0, 0, width, height, 0xB800070B);

        // Main window and header
        rounded(g, panelLeft - 2, panelTop - 2, panelWidth + 4, panelHeight + 4, 13, 0xFF263D63);
        rounded(g, panelLeft, panelTop, panelWidth, panelHeight, 11, 0xFF10171B);
        rounded(g, panelLeft + 1, panelTop + 1, panelWidth - 2, 4, 2, ClientTheme.ACCENT);
        rounded(g, panelLeft + 12, panelTop + 13, panelWidth - 24, 52, 10, 0xFF182329);
        rounded(g, panelLeft + 20, panelTop + 22, 27, 27, 8, 0xFF244F91);
        g.text(mc.font, "R", panelLeft + 29, panelTop + 31, 0xFFD9E9FF);
        rounded(g, panelLeft + 22, panelTop + 23, 4, 32, 2, ClientTheme.ACCENT);

        g.text(mc.font, "RAPTOR", panelLeft + 54, panelTop + 22, 0xFFF0FAF7);
        g.text(mc.font, "CLIENT", panelLeft + 54 + mc.font.width("RAPTOR") + 5,
                panelTop + 22, ClientTheme.ACCENT_LIGHT);
        g.text(mc.font, "MODULE CONTROL  /  FABRIC", panelLeft + 54, panelTop + 41, 0xFF82949A);

        int enabled = 0;
        for (Module module : MyModClient.modules().getModules()) if (module.isEnabled()) enabled++;
        String status = enabled + " ACTIVE  /  " + MyModClient.modules().getModules().size() + " MODULES";
        int statusWidth = mc.font.width(status);
        int statusX = panelLeft + panelWidth - statusWidth - 34;
        rounded(g, statusX - 10, panelTop + 28, statusWidth + 20, 22, 8, 0xFF1C3458);
        g.text(mc.font, status, statusX, panelTop + 35, 0xFF9CC7FF);

        // Sidebar
        rounded(g, panelLeft + 12, panelTop + 76, sidebarWidth, panelHeight - 142, 8, 0xFF151F24);
        g.text(mc.font, "LIBRARY", panelLeft + 23, panelTop + 91, 0xFF71858B);
        int categoryY = panelTop + 111;
        for (String category : CATEGORIES) {
            boolean selected = selectedCategory.equals(category);
            boolean hovered = mouseX >= panelLeft + 18 && mouseX <= panelLeft + sidebarWidth + 5
                    && mouseY >= categoryY - 3 && mouseY <= categoryY + 22;
            if (selected) {
                rounded(g, panelLeft + 18, categoryY - 3, sidebarWidth - 12, 25, 5, 0xFF203B68);
                rounded(g, panelLeft + 18, categoryY + 2, 3, 15, 1, ClientTheme.ACCENT);
            } else if (hovered) {
                rounded(g, panelLeft + 18, categoryY - 3, sidebarWidth - 12, 25, 5, 0xFF202D40);
            }
            g.text(mc.font, category, panelLeft + 29, categoryY + 5,
                    selected ? ClientTheme.ACCENT_LIGHT : 0xFFB5C2C5);
            categoryY += 28;
        }

        // Content title and list
        g.text(mc.font, selectedCategory.toUpperCase(), contentLeft, panelTop + 87, 0xFFEAF4F1);
        String subtitle = selectedCategory.equals("All")
                ? "Browse and configure your client modules"
                : "Modules in this category";
        g.text(mc.font, subtitle, contentLeft, panelTop + 104, 0xFF82949A);
        String count = visibleModules.size() + " ITEMS";
        g.text(mc.font, count, panelLeft + panelWidth - mc.font.width(count) - 22,
                panelTop + 104, 0xFF71858B);
        g.fill(contentLeft, panelTop + 122, panelLeft + panelWidth - 20,
                panelTop + 123, 0xFF29383D);

        int shown = Math.min(maxRows, Math.max(0, visibleModules.size() - scrollOffset));
        for (int i = 0; i < shown; i++) {
            Module module = visibleModules.get(i + scrollOffset);
            int y = contentTop + i * rowHeight;
            boolean hovered = mouseX >= contentLeft && mouseX <= contentLeft + contentWidth
                    && mouseY >= y && mouseY <= y + 41;
            int background = module.isEnabled() ? 0xFF1B2B45 : 0xFF182126;
            if (hovered) background = module.isEnabled() ? 0xFF263D60 : 0xFF202D33;
            rounded(g, contentLeft, y, contentWidth, 41, 9, background);
            rounded(g, contentLeft + 9, y + 8, 25, 25, 7, module.isEnabled() ? 0xFF244F91 : 0xFF26343A);
            String moduleGlyph = module.getName().substring(0, 1).toUpperCase();
            g.text(mc.font, moduleGlyph, contentLeft + 18 - mc.font.width(moduleGlyph) / 2, y + 16,
                    module.isEnabled() ? 0xFFD9E9FF : 0xFF9BA9AD);
            if (module.isEnabled()) {
                rounded(g, contentLeft, y + 8, 3, 25, 1, ClientTheme.ACCENT);
            }
            g.text(mc.font, fit(module.getName(), Math.max(40, contentWidth - 130)),
                    contentLeft + 43, y + 7, 0xFFEAF3F0);
            g.text(mc.font, fit(module.getDescription(), Math.max(40, contentWidth - 130)),
                    contentLeft + 43, y + 23, 0xFF8B9DA1);

            int pillW = 55;
            int pillX = contentLeft + contentWidth - pillW - 10;
            int pillY = y + 10;
            rounded(g, pillX, pillY, pillW, 21, 7,
                    module.isEnabled() ? 0xFF244F91 : 0xFF303B40);
            g.text(mc.font, module.isEnabled() ? "ON" : "OFF",
                    pillX + (pillW - mc.font.width(module.isEnabled() ? "ON" : "OFF")) / 2,
                    pillY + 6, module.isEnabled() ? 0xFFB5D4FF : 0xFF9BA9AD);
        }

        if (visibleModules.isEmpty()) {
            g.text(mc.font, "No modules in this category yet.", contentLeft + 4,
                    contentTop + 12, 0xFF82949A);
        }

        if (visibleModules.size() > maxRows) {
            String range = (scrollOffset + 1) + "-" + (scrollOffset + shown)
                    + " OF " + visibleModules.size() + "  ·  SCROLL";
            g.text(mc.font, range, contentLeft, footerY - 17, 0xFF82949A);
            int trackX = panelLeft + panelWidth - 22;
            int trackTop = contentTop;
            int trackHeight = Math.max(30, footerY - contentTop - 5);
            g.fill(trackX, trackTop, trackX + 3, trackTop + trackHeight, 0xFF26343A);
            int thumbHeight = Math.max(18, trackHeight * maxRows / visibleModules.size());
            int thumbY = trackTop + (trackHeight - thumbHeight) * scrollOffset
                    / Math.max(1, visibleModules.size() - maxRows);
            rounded(g, trackX - 1, thumbY, 5, thumbHeight, 2, ClientTheme.ACCENT);
        }

        // Footer
        g.fill(panelLeft + 12, footerY, panelLeft + panelWidth - 12, footerY + 1, 0xFF29383D);
        drawAction(g, mc, panelLeft + 18, footerY + 12, 132, 27, "HUD EDITOR",
                mouseX, mouseY, true);
        g.text(mc.font, "RIGHT SHIFT  ·  OPEN MENU", panelLeft + 166,
                footerY + 22, 0xFF687B80);
        drawAction(g, mc, panelLeft + panelWidth - 112, footerY + 12, 94, 27,
                "CLOSE", mouseX, mouseY, false);
    }

    private static void drawAction(GuiGraphicsExtractor g, Minecraft mc, int x, int y,
                                   int w, int h, String label, int mouseX, int mouseY, boolean primary) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        int color = primary
                ? (hover ? 0xFF326FC0 : 0xFF244F91)
                : (hover ? 0xFF34444A : 0xFF26343A);
        rounded(g, x, y, w, h, 6, color);
        g.text(mc.font, label, x + (w - mc.font.width(label)) / 2,
                y + (h - 8) / 2, primary ? 0xFFD9E9FF : 0xFFD4DEDF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);

        // Dispatch to full-size invisible widgets first so the entire drawn control
        // surface, not just its label or toggle pill, responds to a click.
        if (super.mouseClicked(event, doubleClick)) return true;

        double x = event.x(), y = event.y();

        int categoryY = panelTop + 111;
        for (String category : CATEGORIES) {
            if (x >= panelLeft + 18 && x <= panelLeft + sidebarWidth + 5
                    && y >= categoryY - 3 && y <= categoryY + 22) {
                if (!selectedCategory.equals(category)) {
                    selectedCategory = category;
                    scrollOffset = 0;
                    refreshModules();
                }
                return true;
            }
            categoryY += 28;
        }

        if (x >= contentLeft && x <= contentLeft + contentWidth
                && y >= contentTop && y <= footerY - 5) {
            int row = (int) ((y - contentTop) / rowHeight) + scrollOffset;
            if (row >= 0 && row < visibleModules.size()) {
                visibleModules.get(row).toggle();
                return true;
            }
        }

        if (y >= footerY + 8 && y <= footerY + 44) {
            if (x >= panelLeft + 18 && x <= panelLeft + 150) {
                Minecraft.getInstance().gui.setScreen(new HudEditorScreen());
                return true;
            }
            if (x >= panelLeft + panelWidth - 112 && x <= panelLeft + panelWidth - 18) {
                onClose();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY,
                                 double horizontalAmount, double verticalAmount) {
        if (mouseX >= contentLeft && mouseX <= panelLeft + panelWidth - 12
                && mouseY >= contentTop && mouseY <= footerY - 5 && verticalAmount != 0) {
            scrollOffset = Math.max(0, Math.min(scrollOffset - (int) Math.signum(verticalAmount),
                    Math.max(0, visibleModules.size() - maxRows)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private static String fit(String value, int maxWidth) {
        var font = Minecraft.getInstance().font;
        if (font.width(value) <= maxWidth) return value;
        String s = value;
        while (!s.isEmpty() && font.width(s + "...") > maxWidth) s = s.substring(0, s.length() - 1);
        return s.isEmpty() ? "" : s + "...";
    }

    // Pixel-rounded corners: smooth silhouette, still crisp at Minecraft GUI scale.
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
