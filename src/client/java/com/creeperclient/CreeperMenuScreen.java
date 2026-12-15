package com.creeperclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CreeperMenuScreen extends Screen {
    private static final int DESIGN_W = 1344;
    private static final int DESIGN_H = 756;

    private static final Identifier BACKDROP = Identifier.fromNamespaceAndPath(
            "creeper_client", "textures/gui/creeper_menu.png"
    );

    private static final int GREEN = 0xFF27C447;
    private static final int MUTED_GREEN = 0xFF6E9278;
    private static final int CARD = 0xE82A3A30;
    private static final int CARD_BORDER = 0xFF5B9866;
    private static final int DARK = 0xF018211D;
    private static final int WHITE = 0xFFF2F7F2;

    private static final List<ModuleCard> MODULES = createModules();

    private String selectedTab = "ALL";
    private int scrollOffset = 0;
    private ModuleCard selectedOptions = null;
    private String activeProfile = "Main";

    public CreeperMenuScreen() {
        super(Component.literal("CREEPER CLIENT"));
    }

    private static List<ModuleCard> createModules() {
        List<ModuleCard> list = new ArrayList<>();

        // The first six entries match the cards shown in the supplied reference.
        list.add(new ModuleCard("ReplayMod", "NEW", "R", true,
                "Replay utility card. Recording and timeline editing are planned."));
        list.add(new ModuleCard("FPS", "HUD", "F", true,
                "Shows the current frames per second."));
        list.add(new ModuleCard("CPS", "HUD", "C", false,
                "Shows clicks per second."));
        list.add(new ModuleCard("Toggle Sneak/Sprint", "MECHANIC", "S", true,
                "Toggles sneak or sprint behavior."));
        list.add(new ModuleCard("Zoom", "MECHANIC", "Z", true,
                "Zoom utility. The actual camera zoom is planned for a later module update."));
        list.add(new ModuleCard("Armor Status", "HUD", "A", true,
                "Displays equipped armor and durability."));

        list.add(new ModuleCard("Coordinates", "HUD", "XYZ", true,
                "Shows the player's X, Y and Z coordinates."));
        list.add(new ModuleCard("Direction", "HUD", "N", true,
                "Shows the player's compass direction."));
        list.add(new ModuleCard("Ping", "HUD", "P", true,
                "Shows the current server latency when available."));
        list.add(new ModuleCard("Clock", "HUD", "T", true,
                "Shows a small clock."));
        list.add(new ModuleCard("Potion Effects", "HUD", "+", true,
                "Shows active potion effects."));
        list.add(new ModuleCard("Keystrokes", "HUD", "WASD", true,
                "Shows movement keys pressed."));
        list.add(new ModuleCard("Freelook", "MECHANIC", "FL", false,
                "Camera freelook without turning the player's body."));
        list.add(new ModuleCard("Full Bright", "MECHANIC", "B", false,
                "Raises visibility in dark areas."));
        list.add(new ModuleCard("Bedwars", "SERVER", "BW", false,
                "Bedwars utility category."));
        list.add(new ModuleCard("Skyblock", "SERVER", "SB", false,
                "Skyblock utility category."));
        list.add(new ModuleCard("Rewind", "NEW", "<<", false,
                "Replay rewind controls are planned for a later module update."));
        return list;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        // The uploaded reference image is the exact visual base: logo, typography,
        // dark client panel, side Creepers and Minecraft landscape.
        float scale = Math.min((float) this.width / DESIGN_W, (float) this.height / DESIGN_H);
        float drawW = DESIGN_W * scale;
        float drawH = DESIGN_H * scale;
        float offsetX = (this.width - drawW) / 2.0f;
        float offsetY = (this.height - drawH) / 2.0f;

        graphics.blit(
                BACKDROP,
                Math.round(offsetX),
                Math.round(offsetY),
                Math.round(offsetX + drawW),
                Math.round(offsetY + drawH),
                0.0f, 1.0f, 0.0f, 1.0f
        );

        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(offsetX, offsetY);
        pose.scale(scale, scale);

        drawTabs(graphics);
        drawCardGrid(graphics);

        if (selectedOptions != null) {
            drawOptionsPopup(graphics, selectedOptions);
        }

        pose.popMatrix();
    }

    private void drawTabs(GuiGraphicsExtractor g) {
        drawTab(g, "ALL", 405, 247, 58, 27);
        drawTab(g, "NEW", 470, 247, 66, 27);
        drawTab(g, "HUD", 548, 247, 65, 27);
        drawTab(g, "SERVER", 621, 247, 95, 27);
        drawTab(g, "MECHANIC", 725, 247, 121, 27);

        // Search field retains the same dimensions and tone as the reference.
        g.fill(918, 248, 1143, 274, 0xFF34413F);
        g.outline(918, 248, 225, 26, 0xFF85938D);
        g.text(this.font, "⌕  Search modules", 932, 256, 0xFFCAD4CE, false);
    }

    private void drawTab(GuiGraphicsExtractor g, String tab, int x, int y, int w, int h) {
        boolean active = selectedTab.equals(tab);
        int color = active ? GREEN : 0xFF40505C;
        g.fill(x, y, x + w, y + h, color);
        g.outline(x, y, w, h, active ? 0xFF83E58F : 0xFF63717A);
        int textWidth = this.font.width(tab);
        g.text(this.font, tab, x + (w - textWidth) / 2, y + 8, WHITE, true);
    }

    private void drawCardGrid(GuiGraphicsExtractor g) {
        List<ModuleCard> visible = getVisibleModules();

        // Cover the six static sample cards in the reference so the actual
        // selected tab and module states can be rendered interactively.
        g.fill(394, 282, 1127, 712, 0xD914201A);

        int start = Math.min(scrollOffset, Math.max(0, visible.size() - 6));
        for (int slot = 0; slot < 6; slot++) {
            int index = start + slot;
            if (index >= visible.size()) {
                drawEmptyCard(g, slot);
                continue;
            }

            int col = slot % 3;
            int row = slot / 3;
            int x = 405 + col * 243;
            int y = 287 + row * 218;
            drawModuleCard(g, x, y, visible.get(index));
        }

        g.text(this.font,
                "CREEPER CLIENT  •  " + selectedTab + "  •  SCROLL TO BROWSE",
                405, 694, 0xFF9DB5A1, false);
    }

    private void drawModuleCard(GuiGraphicsExtractor g, int x, int y, ModuleCard module) {
        int w = 229;
        int h = 204;

        g.fill(x, y, x + w, y + h, CARD);
        g.outline(x, y, w, h, CARD_BORDER);

        // Pixel accents similar to the green corner pixels in the reference.
        g.fill(x + 8, y + 8, x + 16, y + 16, 0xFF35B94D);
        g.fill(x + 18, y + 8, x + 24, y + 14, 0xFF267C38);
        g.fill(x + 8, y + 18, x + 14, y + 24, 0xFF267C38);
        g.fill(x + w - 24, y + 8, x + w - 8, y + 24, GREEN);
        g.text(this.font, "C", x + w - 20, y + 11, 0xFF09210D, true);

        // White module glyph / initials.
        int iconWidth = this.font.width(module.icon);
        g.text(this.font, module.icon, x + (w - iconWidth) / 2, y + 42, WHITE, true);

        String name = module.name;
        if (this.font.width(name) > w - 18) {
            name = name.substring(0, Math.min(name.length(), 22));
        }
        int nameWidth = this.font.width(name);
        g.text(this.font, name, x + (w - nameWidth) / 2, y + 91, 0xFFF1F5F1, false);

        // OPTIONS strip and the tiny share/action mark.
        g.fill(x, y + 131, x + w, y + 167, 0xFF45564D);
        g.horizontalLine(x, x + w, y + 131, 0xFF7B8D82);
        g.text(this.font, "OPTIONS", x + 13, y + 143, WHITE, true);
        g.text(this.font, "↗", x + w - 23, y + 142, WHITE, false);

        // Enabled / disabled strip, like the green and magenta bars in the sample.
        int stateColor = module.enabled ? 0xFF24B94B : 0xFFB51E4D;
        g.fill(x, y + 168, x + w, y + h, stateColor);
        String state = module.enabled ? "ENABLED" : "DISABLED";
        int stateWidth = this.font.width(state);
        g.text(this.font, state, x + (w - stateWidth) / 2, y + 180, WHITE, true);
    }

    private void drawEmptyCard(GuiGraphicsExtractor g, int slot) {
        int col = slot % 3;
        int row = slot / 3;
        int x = 405 + col * 243;
        int y = 287 + row * 218;
        g.fill(x, y, x + 229, y + 204, 0xA6223029);
        g.outline(x, y, 229, 204, 0xFF405D48);
        g.text(this.font, "MORE MODULES", x + 62, y + 91, MUTED_GREEN, true);
    }

    private void drawOptionsPopup(GuiGraphicsExtractor g, ModuleCard module) {
        g.fill(0, 0, DESIGN_W, DESIGN_H, 0x99000000);

        int x = 390;
        int y = 270;
        int w = 564;
        int h = 220;

        g.fill(x, y, x + w, y + h, 0xF01B2620);
        g.outline(x, y, w, h, 0xFF55A962);
        g.fill(x, y, x + w, y + 38, 0xFF26372D);
        g.text(this.font, module.name + " OPTIONS", x + 18, y + 14, WHITE, true);
        g.text(this.font, "X", x + w - 24, y + 13, WHITE, true);

        g.text(this.font, module.description, x + 20, y + 68, 0xFFDCE7DE, false);
        g.text(this.font, "Module state: " + (module.enabled ? "ENABLED" : "DISABLED"),
                x + 20, y + 105, module.enabled ? 0xFF55E66C : 0xFFFF7A9A, true);

        g.fill(x + 18, y + 162, x + w - 18, y + 199, GREEN);
        String close = "CLOSE";
        g.text(this.font, close, x + (w - this.font.width(close)) / 2, y + 175, 0xFF08210C, true);
    }

    private List<ModuleCard> getVisibleModules() {
        List<ModuleCard> result = new ArrayList<>();
        for (ModuleCard module : MODULES) {
            boolean matches = switch (selectedTab) {
                case "HUD" -> module.category.equals("HUD");
                case "SERVER" -> module.category.equals("SERVER");
                case "MECHANIC" -> module.category.equals("MECHANIC");
                case "NEW" -> module.isNew;
                default -> true;
            };
            if (matches) {
                result.add(module);
            }
        }
        return result;
    }

    private float[] toDesign(double mouseX, double mouseY) {
        float scale = Math.min((float) this.width / DESIGN_W, (float) this.height / DESIGN_H);
        float offsetX = (this.width - DESIGN_W * scale) / 2.0f;
        float offsetY = (this.height - DESIGN_H * scale) / 2.0f;
        return new float[] {
                (float) ((mouseX - offsetX) / scale),
                (float) ((mouseY - offsetY) / scale)
        };
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        float[] point = toDesign(event.x(), event.y());
        float mx = point[0];
        float my = point[1];

        if (selectedOptions != null) {
            if (mx < 390 || mx > 954 || my < 270 || my > 490
                    || my >= 432 || (mx >= 920 && my <= 308)) {
                selectedOptions = null;
            }
            return true;
        }

        if (inside(mx, my, 1124, 185, 1152, 218)) {
            this.minecraft.gui.setScreen(null);
            return true;
        }

        if (inside(mx, my, 405, 247, 463, 275)) {
            changeTab("ALL");
            return true;
        }
        if (inside(mx, my, 470, 247, 536, 275)) {
            changeTab("NEW");
            return true;
        }
        if (inside(mx, my, 548, 247, 613, 275)) {
            changeTab("HUD");
            return true;
        }
        if (inside(mx, my, 621, 247, 716, 275)) {
            changeTab("SERVER");
            return true;
        }
        if (inside(mx, my, 725, 247, 846, 275)) {
            changeTab("MECHANIC");
            return true;
        }

        if (inside(mx, my, 405, 287, 1120, 711)) {
            int col = Math.min(2, Math.max(0, (int) ((mx - 405) / 243)));
            int row = my >= 505 ? 1 : 0;
            int slot = row * 3 + col;
            List<ModuleCard> visible = getVisibleModules();
            int index = scrollOffset + slot;

            if (index < visible.size()) {
                ModuleCard module = visible.get(index);
                int cardY = row == 0 ? 287 : 505;
                if (my >= cardY + 168) {
                    module.enabled = !module.enabled;
                } else if (my >= cardY + 131 && my < cardY + 168) {
                    selectedOptions = module;
                }
            }
            return true;
        }

        // The profile rows remain part of the image-based sidebar.
        if (inside(mx, my, 196, 278, 382, 310)) {
            activeProfile = "Main";
            return true;
        }
        if (inside(mx, my, 196, 311, 382, 348)) {
            activeProfile = "Latest Version PvP";
            return true;
        }
        if (inside(mx, my, 196, 349, 382, 382)) {
            activeProfile = "Lower Version PvP";
            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        float[] point = toDesign(mouseX, mouseY);
        if (inside(point[0], point[1], 394, 282, 1127, 712)) {
            int max = Math.max(0, getVisibleModules().size() - 6);
            scrollOffset = Math.max(0, Math.min(max, scrollOffset + (scrollY < 0 ? 3 : -3)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_ESCAPE) {
            if (selectedOptions != null) {
                selectedOptions = null;
            } else {
                this.minecraft.gui.setScreen(null);
            }
            return true;
        }
        return super.keyPressed(event);
    }

    private void changeTab(String tab) {
        selectedTab = tab;
        scrollOffset = 0;
    }

    private static boolean inside(float x, float y, int left, int top, int right, int bottom) {
        return x >= left && x <= right && y >= top && y <= bottom;
    }

    private static final class ModuleCard {
        final String name;
        final String category;
        final String icon;
        final boolean isNew;
        final String description;
        boolean enabled;

        ModuleCard(String name, String category, String icon, boolean enabled, String description) {
            this.name = name;
            this.category = category;
            this.icon = icon;
            this.enabled = enabled;
            this.description = description;
            this.isNew = category.equals("NEW");
        }
    }
}
