package com.eaglehub.gui;

import com.eaglehub.EagleHubClient;
import com.eaglehub.config.ConfigManager;
import com.eaglehub.module.Module;
import com.eaglehub.module.ModuleCategory;
import com.eaglehub.module.ModuleManager;
import com.eaglehub.module.Setting;
import com.eaglehub.theme.ThemeManager;
import com.eaglehub.theme.ThemePreset;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class EagleHubScreen extends Screen {
    private enum NavTab { MODULES, CROSSHAIR, STYLE, PRESETS, REPLAYS, SETTINGS }

    private NavTab activeTab = NavTab.MODULES;
    private ModuleCategory activeCategory = ModuleCategory.ALL;
    private boolean favoritesOnly = false;
    private boolean enabledOnly = false;
    private String searchQuery = "";
    private boolean searchFocused = false;

    private Module openDrawerModule = null;
    private float drawerAnim = 0f;
    private float scrollY = 0f;
    private long lastFrameNs = System.nanoTime();
    private float animTime = 0f;
    private Setting.Slider draggingSlider = null;
    private String draggingThemeSlider = null;
    private boolean recordReplays = false;

    public EagleHubScreen() {
        super(Text.literal("EagleHub"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - lastFrameNs) / 1_000_000_000f);
        lastFrameNs = now;
        animTime += dt;

        // Ambient dark dim + subtle aurora wash behind panel
        ctx.fill(0, 0, width, height, 0x66060B0F);

        int baseW = Math.min(width - 40, 740);
        int baseH = Math.min(height - 32, 430);
        int pw = Math.round(baseW * Math.min(1.15f, Math.max(0.80f, ThemeManager.menuSize)));
        int ph = Math.round(baseH * Math.min(1.12f, Math.max(0.80f, ThemeManager.menuSize)));
        pw = Math.min(width - 12, pw);
        ph = Math.min(height - 12, ph);
        int px = (width - pw) / 2;
        int py = (height - ph) / 2;

        // Main glass panel
        RenderUtils.fillRoundedRect(ctx, px, py, pw, ph, 14, ThemeManager.withAlpha(ThemeManager.panel, 0xE8));
        RenderUtils.drawBorder(ctx, px, py, pw, ph, ThemeManager.subtleBorder());

        // Update animations
        for (Module m : ModuleManager.getAll()) {
            m.updateAnimation(dt, ThemeManager.reducedMotion);
        }
        float drawerTarget = openDrawerModule != null ? 1f : 0f;
        if (ThemeManager.reducedMotion) {
            drawerAnim = drawerTarget;
        } else {
            drawerAnim += (drawerTarget - drawerAnim) * Math.min(1f, dt * 11f);
        }

        renderTopBar(ctx, px, py, pw, mouseX, mouseY);

        int contentY = py + 46;
        int contentH = ph - 54;
        switch (activeTab) {
            case MODULES -> renderModulesTab(ctx, px, contentY, pw, contentH, mouseX, mouseY);
            case CROSSHAIR -> renderCrosshairTab(ctx, px, contentY, pw, contentH);
            case STYLE -> renderStyleTab(ctx, px, contentY, pw, contentH, mouseX, mouseY);
            case PRESETS -> renderPresetsTab(ctx, px, contentY, pw, contentH);
            case REPLAYS -> renderReplaysTab(ctx, px, contentY, pw, contentH);
            case SETTINGS -> renderSettingsTab(ctx, px, contentY, pw, contentH);
        }
    }

    private void renderTopBar(DrawContext ctx, int px, int py, int pw, int mouseX, int mouseY) {
        // EagleHub brand slanted badge
        RenderUtils.fillRoundedRect(ctx, px + 14, py + 12, 24, 22, 6, ThemeManager.withAlpha(ThemeManager.accent, 0x28));
        ctx.drawTextWithShadow(textRenderer, "//", px + 20, py + 19, ThemeManager.accent);

        int tx = px + 46;
        String[] labels = {"Modules", "Aim", "Style", "Presets", "Replays", "Settings"};
        NavTab[] tabs = NavTab.values();
        for (int i = 0; i < tabs.length; i++) {
            boolean active = activeTab == tabs[i];
            int tw = active ? textRenderer.getWidth(labels[i]) + 22 : 28;
            if (active) {
                RenderUtils.fillRoundedRect(ctx, tx, py + 11, tw, 24, 12, 0xFFF8FAFC);
                ctx.drawText(textRenderer, labels[i], tx + 11, py + 19, 0xFF0E161C, false);
            } else {
                boolean hov = RenderUtils.hovered(mouseX, mouseY, tx, py + 11, tw, 24);
                if (hov) RenderUtils.fillRoundedRect(ctx, tx, py + 11, tw, 24, 12, ThemeManager.withAlpha(ThemeManager.text, 0x16));
                String shortLbl = labels[i].substring(0, 1);
                ctx.drawTextWithShadow(textRenderer, shortLbl, tx + 11, py + 19, ThemeManager.mutedText());
            }
            tx += tw + 5;
        }

        // Search input (Modules tab)
        int closeX = px + pw - 34;
        RenderUtils.fillRoundedRect(ctx, closeX, py + 11, 24, 24, 12, ThemeManager.withAlpha(ThemeManager.card, 0xCC));
        ctx.drawTextWithShadow(textRenderer, "X", closeX + 9, py + 19, ThemeManager.text);

        if (activeTab == NavTab.MODULES) {
            int sw = Math.min(160, Math.max(90, closeX - tx - 14));
            int sx = closeX - sw - 8;
            if (sx > tx) {
                RenderUtils.fillRoundedRect(ctx, sx, py + 11, sw, 24, 12, ThemeManager.withAlpha(ThemeManager.card, 0xD8));
                RenderUtils.drawBorder(ctx, sx, py + 11, sw, 24,
                        searchFocused ? ThemeManager.accent : ThemeManager.subtleBorder());
                String txt = searchQuery.isEmpty() ? "Search modules..." : searchQuery;
                ctx.drawText(textRenderer, txt, sx + 10, py + 19,
                        searchQuery.isEmpty() ? ThemeManager.mutedText() : ThemeManager.text, false);
            }
        }
    }

    private void renderModulesTab(DrawContext ctx, int px, int cy, int pw, int ch, int mouseX, int mouseY) {
        // Filter bar
        int fx = px + 14;
        ModuleCategory[] cats = ModuleCategory.values();
        for (ModuleCategory cat : cats) {
            String lbl = cat.getLabel() + " " + ModuleManager.countCategory(cat);
            int w = textRenderer.getWidth(lbl) + 18;
            boolean active = activeCategory == cat;
            RenderUtils.fillRoundedRect(ctx, fx, cy, w, 22, 11,
                    active ? ThemeManager.accent : ThemeManager.withAlpha(ThemeManager.card, 0xD8));
            ctx.drawText(textRenderer, lbl, fx + 9, cy + 7,
                    active ? 0xFF0E161C : ThemeManager.mutedText(), false);
            fx += w + 6;
        }

        // Enabled count badge
        String countText = "• " + ModuleManager.countEnabled(activeCategory) + " of " + ModuleManager.countCategory(activeCategory) + " on";
        ctx.drawTextWithShadow(textRenderer, countText, fx + 6, cy + 7, ThemeManager.mutedText());

        // Right filter buttons (Star, Enabled, Edit HUD)
        int editW = 60;
        int editX = px + pw - 14 - editW;
        RenderUtils.fillRoundedRect(ctx, editX, cy, editW, 22, 11, ThemeManager.withAlpha(ThemeManager.card, 0xEE));
        RenderUtils.drawBorder(ctx, editX, cy, editW, 22, ThemeManager.subtleBorder());
        ctx.drawText(textRenderer, "Edit HUD", editX + 10, cy + 7, ThemeManager.text, false);

        int enW = 54;
        int enX = editX - enW - 6;
        RenderUtils.fillRoundedRect(ctx, enX, cy, enW, 22, 11,
                enabledOnly ? ThemeManager.accent : ThemeManager.withAlpha(ThemeManager.card, 0xEE));
        ctx.drawText(textRenderer, "Enabled", enX + 9, cy + 7,
                enabledOnly ? 0xFF0E161C : ThemeManager.text, false);

        int starX = enX - 28;
        RenderUtils.fillRoundedRect(ctx, starX, cy, 22, 22, 11,
                favoritesOnly ? ThemeManager.accent : ThemeManager.withAlpha(ThemeManager.card, 0xEE));
        ctx.drawText(textRenderer, "*", starX + 8, cy + 7,
                favoritesOnly ? 0xFF0E161C : ThemeManager.text, false);

        // Card grid area
        int drawerW = openDrawerModule != null ? Math.round(230 * drawerAnim) : 0;
        int gridX = px + 14;
        int gridY = cy + 32;
        int gridW = pw - 28 - (drawerW > 0 ? drawerW + 10 : 0);
        int gridH = ch - 36;
        int cols = gridW < 420 ? 3 : 4;
        int gap = 8;
        int cardW = (gridW - gap * (cols - 1)) / cols;
        int cardH = 82;

        List<Module> list = ModuleManager.filter(activeCategory, searchQuery, favoritesOnly, enabledOnly);
        ctx.enableScissor(gridX - 2, gridY - 2, gridX + gridW + 2, gridY + gridH + 2);
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int col = i % cols;
            int row = i / cols;
            int x = gridX + col * (cardW + gap);
            int y = gridY + row * (cardH + gap) - Math.round(scrollY);
            if (y + cardH < gridY - 10 || y > gridY + gridH + 10) continue;

            renderModuleCard(ctx, m, x, y, cardW, cardH, mouseX, mouseY);
        }
        ctx.disableScissor();

        // Right-side settings drawer (slide + fade)
        if (openDrawerModule != null && drawerAnim > 0.02f) {
            int fullDW = 230;
            int dx = px + pw - 14 - Math.round(fullDW * drawerAnim);
            renderDrawer(ctx, openDrawerModule, dx, gridY, fullDW, gridH, mouseX, mouseY);
        }
    }

    private void renderModuleCard(DrawContext ctx, Module m, int x, int y, int w, int h, int mx, int my) {
        float anim = m.getToggleAnim();
        RenderUtils.fillRoundedRect(ctx, x, y, w, h, 10, ThemeManager.withAlpha(ThemeManager.card, 0xDF));
        RenderUtils.drawBorder(ctx, x, y, w, h, ThemeManager.subtleBorder());

        // Animated rotating multi-tone glow border for ON cards!
        if (anim > 0.01f) {
            RenderUtils.drawAnimatedGlowBorder(ctx, x, y, w, h, animTime, anim);
        }

        // Gear icon (top right)
        int gx = x + w - 20;
        int gy = y + 6;
        boolean drawerActive = openDrawerModule == m;
        RenderUtils.fillRoundedRect(ctx, gx, gy, 14, 14, 7,
                drawerActive ? ThemeManager.accent : ThemeManager.withAlpha(ThemeManager.text, 0x18));
        ctx.drawText(textRenderer, "o", gx + 4, gy + 3, drawerActive ? 0xFF0E161C : ThemeManager.mutedText(), false);

        // Center circular icon badge
        int ix = x + w / 2 - 12;
        int iy = y + 10;
        int iconBg = RenderUtils.lerpColor(ThemeManager.withAlpha(ThemeManager.text, 0x20), ThemeManager.accent, anim);
        RenderUtils.fillRoundedRect(ctx, ix, iy, 24, 24, 12, iconBg);
        int gw = textRenderer.getWidth(m.getIconGlyph());
        ctx.drawText(textRenderer, m.getIconGlyph(), ix + (24 - gw) / 2, iy + 8,
                anim > 0.5f ? 0xFF0E161C : ThemeManager.text, false);

        // Module name
        String name = m.getName();
        int nw = textRenderer.getWidth(name);
        ctx.drawText(textRenderer, name, x + (w - nw) / 2, y + 40, ThemeManager.text, false);

        // Animated pill toggle (Off -> On)
        int tw = 58;
        int th = 16;
        int tx = x + (w - tw) / 2;
        int ty = y + h - 22;
        int trackColor = RenderUtils.lerpColor(0xFF2B343C, ThemeManager.accent, anim);
        RenderUtils.fillRoundedRect(ctx, tx, ty, tw, th, 8, trackColor);
        int knobX = tx + 2 + Math.round((tw - 16) * anim);
        RenderUtils.fillRoundedRect(ctx, knobX, ty + 2, 12, 12, 6, 0xFFFFFFFF);
        String tLabel = anim > 0.5f ? "On" : "Off";
        int labelX = anim > 0.5f ? tx + 11 : tx + 24;
        ctx.drawText(textRenderer, tLabel, labelX, ty + 4,
                anim > 0.5f ? 0xFF0E161C : ThemeManager.mutedText(), false);
    }

    private void renderDrawer(DrawContext ctx, Module m, int dx, int dy, int dw, int dh, int mx, int my) {
        RenderUtils.fillRoundedRect(ctx, dx, dy, dw, dh, 12, ThemeManager.withAlpha(ThemeManager.panel, 0xF5));
        RenderUtils.drawBorder(ctx, dx, dy, dw, dh, ThemeManager.withAlpha(ThemeManager.accent, 0x44));

        // Header
        RenderUtils.fillRoundedRect(ctx, dx + 12, dy + 12, 24, 24, 12, ThemeManager.accent);
        ctx.drawText(textRenderer, m.getIconGlyph(), dx + 15, dy + 20, 0xFF0E161C, false);
        ctx.drawTextWithShadow(textRenderer, m.getName(), dx + 42, dy + 14, ThemeManager.text);
        ctx.drawText(textRenderer, m.getCategory().getLabel() + " module", dx + 42, dy + 26, ThemeManager.mutedText(), false);

        // Star & Close buttons
        ctx.drawTextWithShadow(textRenderer, m.isFavorite() ? "★" : "☆", dx + dw - 38, dy + 16,
                m.isFavorite() ? ThemeManager.accent : ThemeManager.mutedText());
        ctx.drawTextWithShadow(textRenderer, "X", dx + dw - 20, dy + 16, ThemeManager.text);

        // Description
        ctx.drawWrappedText(textRenderer, Text.literal(m.getDescription()), dx + 12, dy + 44, dw - 24, ThemeManager.mutedText(), false);

        // Master toggle row
        int myRow = dy + 76;
        RenderUtils.fillRoundedRect(ctx, dx + 12, myRow, dw - 24, 24, 8, ThemeManager.withAlpha(ThemeManager.card, 0xEE));
        ctx.drawText(textRenderer, m.getName() + " is " + (m.isEnabled() ? "on" : "off"),
                dx + 20, myRow + 8, ThemeManager.text, false);
        int swX = dx + dw - 52;
        RenderUtils.fillRoundedRect(ctx, swX, myRow + 4, 34, 16, 8, m.isEnabled() ? ThemeManager.accent : 0xFF334155);
        RenderUtils.fillRoundedRect(ctx, m.isEnabled() ? swX + 20 : swX + 2, myRow + 6, 12, 12, 6, 0xFFFFFFFF);

        // Module settings
        int sy = myRow + 36;
        for (Setting<?> s : m.getSettings()) {
            if (sy > dy + dh - 44) break;
            if (s instanceof Setting.Bool b) {
                ctx.drawText(textRenderer, b.getName(), dx + 12, sy + 2, ThemeManager.text, false);
                int bx = dx + dw - 46;
                RenderUtils.fillRoundedRect(ctx, bx, sy, 34, 16, 8, b.getValue() ? ThemeManager.accent : 0xFF334155);
                RenderUtils.fillRoundedRect(ctx, b.getValue() ? bx + 20 : bx + 2, sy + 2, 12, 12, 6, 0xFFFFFFFF);
                sy += 24;
            } else if (s instanceof Setting.Slider sl) {
                String valTxt = Math.round(sl.getValue()) + sl.getSuffix();
                ctx.drawText(textRenderer, sl.getName(), dx + 12, sy, ThemeManager.text, false);
                ctx.drawText(textRenderer, valTxt, dx + dw - 12 - textRenderer.getWidth(valTxt), sy, ThemeManager.accent, false);
                int barX = dx + 12;
                int barY = sy + 13;
                int barW = dw - 24;
                RenderUtils.fillRoundedRect(ctx, barX, barY, barW, 4, 2, 0xFF2B343C);
                int fillW = Math.round(barW * sl.getNormalized());
                RenderUtils.fillRoundedRect(ctx, barX, barY, fillW, 4, 2, ThemeManager.accent);
                RenderUtils.fillRoundedRect(ctx, barX + fillW - 4, barY - 3, 10, 10, 5, 0xFFFFFFFF);
                sy += 28;
            }
        }

        // Footer
        ctx.drawText(textRenderer, "Saved", dx + 12, dy + dh - 18, ThemeManager.mutedText(), false);
        if (m.getCategory() == ModuleCategory.HUD) {
            int ebX = dx + dw - 72;
            RenderUtils.fillRoundedRect(ctx, ebX, dy + dh - 24, 60, 18, 8, ThemeManager.withAlpha(ThemeManager.card, 0xEE));
            RenderUtils.drawBorder(ctx, ebX, dy + dh - 24, 60, 18, ThemeManager.subtleBorder());
            ctx.drawText(textRenderer, "Edit HUD", ebX + 10, dy + dh - 19, ThemeManager.text, false);
        }
    }

    private void renderCrosshairTab(DrawContext ctx, int px, int cy, int pw, int ch) {
        ctx.drawTextWithShadow(textRenderer, "Crosshair & Aim", px + 20, cy + 12, ThemeManager.text);
        ctx.drawText(textRenderer, "Toggle the Crosshair module inside Modules to customize styles.", px + 20, cy + 28, ThemeManager.mutedText(), false);
        int cx = px + pw / 2;
        int ccy = cy + ch / 2;
        RenderUtils.fillRoundedRect(ctx, cx - 70, ccy - 70, 140, 140, 14, ThemeManager.withAlpha(ThemeManager.card, 0xCC));
        ctx.fill(cx - 10, ccy, cx + 11, ccy + 1, ThemeManager.accent);
        ctx.fill(cx, ccy - 10, cx + 1, ccy + 11, ThemeManager.accent);
    }

    private void renderStyleTab(DrawContext ctx, int px, int cy, int pw, int ch, int mx, int my) {
        ctx.drawTextWithShadow(textRenderer, "Style", px + 20, cy + 6, ThemeManager.text);
        ctx.drawText(textRenderer, "Make EagleHub yours. Saved automatically.", px + 20, cy + 20, ThemeManager.mutedText(), false);

        // 11 Theme presets in 2 rows
        List<ThemePreset> presets = ThemeManager.getPresets();
        int tx = px + 20;
        int ty = cy + 40;
        for (int i = 0; i < presets.size(); i++) {
            ThemePreset p = presets.get(i);
            int w = textRenderer.getWidth(p.name()) + 28;
            if (tx + w > px + pw - 20) {
                tx = px + 20;
                ty += 28;
            }
            boolean active = ThemeManager.activePresetName.equalsIgnoreCase(p.name());
            RenderUtils.fillRoundedRect(ctx, tx, ty, w, 22, 11, ThemeManager.withAlpha(ThemeManager.card, 0xEE));
            if (active) RenderUtils.drawBorder(ctx, tx, ty, w, 22, ThemeManager.accent);
            RenderUtils.fillRoundedRect(ctx, tx + 7, ty + 6, 10, 10, 5, p.accent());
            ctx.drawText(textRenderer, p.name(), tx + 21, ty + 7, ThemeManager.text, false);
            tx += w + 6;
        }

        // Sliders for Menu size, HUD size, HUD corners
        int sy = ty + 44;
        drawThemeSlider(ctx, px + 20, sy, 280, "Menu size", Math.round(ThemeManager.menuSize * 100) + "%",
                (ThemeManager.menuSize - 0.80f) / 0.50f);
        drawThemeSlider(ctx, px + 20, sy + 36, 280, "HUD size", Math.round(ThemeManager.hudSize * 100) + "%",
                (ThemeManager.hudSize - 0.70f) / 0.80f);
        drawThemeSlider(ctx, px + 20, sy + 72, 280, "HUD corners", String.format("%.1f", ThemeManager.hudCorners),
                ThemeManager.hudCorners / 12.0f);

        // Live preview box
        int pvX = px + 330;
        int pvW = pw - 350;
        if (pvW > 120) {
            RenderUtils.fillRoundedRect(ctx, pvX, sy, pvW, 96, 12, ThemeManager.withAlpha(ThemeManager.card, 0xBB));
            RenderUtils.drawBorder(ctx, pvX, sy, pvW, 96, ThemeManager.subtleBorder());
            ctx.drawText(textRenderer, "Preview", pvX + 12, sy + 10, ThemeManager.mutedText(), false);
            int r = Math.round(ThemeManager.hudCorners);
            RenderUtils.fillRoundedRect(ctx, pvX + 16, sy + 42, 62, 22, r, ThemeManager.hudBackground);
            ctx.drawTextWithShadow(textRenderer, "144 FPS", pvX + 26, sy + 49, ThemeManager.text);
            RenderUtils.fillRoundedRect(ctx, pvX + 86, sy + 42, 102, 22, r, ThemeManager.hudBackground);
            ctx.drawTextWithShadow(textRenderer, "XYZ 128 64 -302", pvX + 94, sy + 49, ThemeManager.text);
        }

        // Hex color readout footer
        ctx.drawText(textRenderer,
                "Accent #" + ThemeManager.toHex(ThemeManager.accent) + "  •  Panel #" + ThemeManager.toHex(ThemeManager.panel) + "  •  Cards #" + ThemeManager.toHex(ThemeManager.card),
                px + 20, cy + ch - 20, ThemeManager.mutedText(), false);
    }

    private void drawThemeSlider(DrawContext ctx, int x, int y, int w, String label, String val, float norm) {
        ctx.drawText(textRenderer, label, x, y, ThemeManager.text, false);
        ctx.drawText(textRenderer, val, x + w - textRenderer.getWidth(val), y, ThemeManager.accent, false);
        RenderUtils.fillRoundedRect(ctx, x, y + 14, w, 4, 2, 0xFF2B343C);
        int fillW = Math.round(w * Math.max(0f, Math.min(1f, norm)));
        RenderUtils.fillRoundedRect(ctx, x, y + 14, fillW, 4, 2, ThemeManager.accent);
        RenderUtils.fillRoundedRect(ctx, x + fillW - 4, y + 11, 10, 10, 5, 0xFFFFFFFF);
    }

    private void renderPresetsTab(DrawContext ctx, int px, int cy, int pw, int ch) {
        ctx.drawTextWithShadow(textRenderer, "Presets", px + 20, cy + 8, ThemeManager.text);
        ctx.drawText(textRenderer, "Each keeps its own modules, layout, colors and keybinds.", px + 20, cy + 22, ThemeManager.mutedText(), false);

        int ry = cy + 48;
        RenderUtils.fillRoundedRect(ctx, px + 20, ry, pw - 40, 36, 10, ThemeManager.withAlpha(ThemeManager.card, 0xEE));
        RenderUtils.drawBorder(ctx, px + 20, ry, pw - 40, 36, ThemeManager.accent);
        ctx.drawTextWithShadow(textRenderer, "Main", px + 34, ry + 14, ThemeManager.text);
        RenderUtils.fillRoundedRect(ctx, px + pw - 96, ry + 8, 62, 20, 10, ThemeManager.accent);
        ctx.drawText(textRenderer, "In use", px + pw - 82, ry + 14, 0xFF0E161C, false);
    }

    private void renderReplaysTab(DrawContext ctx, int px, int cy, int pw, int ch) {
        ctx.drawTextWithShadow(textRenderer, "Replays", px + 20, cy + 8, ThemeManager.text);
        ctx.drawText(textRenderer, "Your sessions, rebuilt in the game so you can fly through them.", px + 20, cy + 22, ThemeManager.mutedText(), false);

        int tx = px + pw - 62;
        ctx.drawText(textRenderer, "Record my sessions", tx - 110, cy + 12, ThemeManager.text, false);
        RenderUtils.fillRoundedRect(ctx, tx, cy + 8, 36, 16, 8, recordReplays ? ThemeManager.accent : 0xFF334155);
        RenderUtils.fillRoundedRect(ctx, recordReplays ? tx + 22 : tx + 2, cy + 10, 12, 12, 6, 0xFFFFFFFF);

        RenderUtils.fillRoundedRect(ctx, px + 20, cy + 52, pw - 40, 34, 8, ThemeManager.withAlpha(ThemeManager.card, 0xCC));
        ctx.drawText(textRenderer, "Nothing recorded yet. Turn on Record my sessions, then join a world.", px + 32, cy + 65, ThemeManager.mutedText(), false);
    }

    private void renderSettingsTab(DrawContext ctx, int px, int cy, int pw, int ch) {
        ctx.drawTextWithShadow(textRenderer, "Settings", px + 20, cy + 8, ThemeManager.text);
        ctx.drawText(textRenderer, "EagleHub " + EagleHubClient.VERSION + " / Fabric 1.21.11", px + 20, cy + 22, ThemeManager.mutedText(), false);

        int ry = cy + 50;
        drawToggleRow(ctx, px + 20, ry, pw - 40, "Reduced motion", "Disable sliding & glowing animations.", ThemeManager.reducedMotion);
        drawToggleRow(ctx, px + 20, ry + 36, pw - 40, "Snap HUD to grid", "Align widgets to an 8px grid when dragging.", ThemeManager.snapHudToGrid);
        ctx.drawText(textRenderer, "Menu key: M (or rebind in Minecraft Controls)", px + 20, ry + 84, ThemeManager.mutedText(), false);
    }

    private void drawToggleRow(DrawContext ctx, int x, int y, int w, String title, String desc, boolean val) {
        RenderUtils.fillRoundedRect(ctx, x, y, w, 30, 8, ThemeManager.withAlpha(ThemeManager.card, 0xCC));
        ctx.drawText(textRenderer, title, x + 12, y + 6, ThemeManager.text, false);
        ctx.drawText(textRenderer, desc, x + 12, y + 17, ThemeManager.mutedText(), false);
        int bx = x + w - 48;
        RenderUtils.fillRoundedRect(ctx, bx, y + 7, 34, 16, 8, val ? ThemeManager.accent : 0xFF334155);
        RenderUtils.fillRoundedRect(ctx, val ? bx + 20 : bx + 2, y + 9, 12, 12, 6, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();

        int baseW = Math.min(width - 40, 740);
        int baseH = Math.min(height - 32, 430);
        int pw = Math.min(width - 12, Math.round(baseW * Math.min(1.15f, Math.max(0.80f, ThemeManager.menuSize))));
        int ph = Math.min(height - 12, Math.round(baseH * Math.min(1.12f, Math.max(0.80f, ThemeManager.menuSize))));
        int px = (width - pw) / 2;
        int py = (height - ph) / 2;

        // Close button
        int closeX = px + pw - 34;
        if (RenderUtils.hovered(mx, my, closeX, py + 11, 24, 24)) {
            ConfigManager.save();
            close();
            return true;
        }

        // Top nav tabs
        int tx = px + 46;
        String[] labels = {"Modules", "Aim", "Style", "Presets", "Replays", "Settings"};
        NavTab[] tabs = NavTab.values();
        for (int i = 0; i < tabs.length; i++) {
            boolean active = activeTab == tabs[i];
            int tw = active ? textRenderer.getWidth(labels[i]) + 22 : 28;
            if (RenderUtils.hovered(mx, my, tx, py + 11, tw, 24)) {
                activeTab = tabs[i];
                searchFocused = false;
                return true;
            }
            tx += tw + 5;
        }

        int cy = py + 46;
        int ch = ph - 54;

        if (activeTab == NavTab.MODULES) {
            return clickModulesTab(mx, my, px, py, pw, cy, ch, closeX, tx);
        } else if (activeTab == NavTab.STYLE) {
            return clickStyleTab(mx, my, px, cy, pw);
        } else if (activeTab == NavTab.REPLAYS) {
            if (RenderUtils.hovered(mx, my, px + pw - 62, cy + 8, 36, 16)) {
                recordReplays = !recordReplays;
                return true;
            }
        } else if (activeTab == NavTab.SETTINGS) {
            int ry = cy + 50;
            if (RenderUtils.hovered(mx, my, px + pw - 68, ry + 7, 34, 16)) {
                ThemeManager.reducedMotion = !ThemeManager.reducedMotion;
                ConfigManager.save();
                return true;
            }
            if (RenderUtils.hovered(mx, my, px + pw - 68, ry + 43, 34, 16)) {
                ThemeManager.snapHudToGrid = !ThemeManager.snapHudToGrid;
                ConfigManager.save();
                return true;
            }
        }

        return super.mouseClicked(click, doubled);
    }

    private boolean clickModulesTab(double mx, double my, int px, int py, int pw, int cy, int ch, int closeX, int tx) {
        // Search box focus
        int sw = Math.min(160, Math.max(90, closeX - tx - 14));
        int sx = closeX - sw - 8;
        searchFocused = RenderUtils.hovered(mx, my, sx, py + 11, sw, 24);

        // Category pills
        int fx = px + 14;
        for (ModuleCategory cat : ModuleCategory.values()) {
            String lbl = cat.getLabel() + " " + ModuleManager.countCategory(cat);
            int w = textRenderer.getWidth(lbl) + 18;
            if (RenderUtils.hovered(mx, my, fx, cy, w, 22)) {
                activeCategory = cat;
                scrollY = 0f;
                return true;
            }
            fx += w + 6;
        }

        // Edit HUD / Enabled / Star
        int editX = px + pw - 74;
        if (RenderUtils.hovered(mx, my, editX, cy, 60, 22)) {
            if (client != null) client.setScreen(new HudEditorScreen(this));
            return true;
        }
        int enX = editX - 60;
        if (RenderUtils.hovered(mx, my, enX, cy, 54, 22)) {
            enabledOnly = !enabledOnly;
            scrollY = 0f;
            return true;
        }
        int starX = enX - 28;
        if (RenderUtils.hovered(mx, my, starX, cy, 22, 22)) {
            favoritesOnly = !favoritesOnly;
            scrollY = 0f;
            return true;
        }

        // Drawer interactions
        int gridY = cy + 32;
        int gridH = ch - 36;
        if (openDrawerModule != null) {
            int dw = 230;
            int dx = px + pw - 14 - dw;
            if (RenderUtils.hovered(mx, my, dx + dw - 24, gridY + 12, 18, 18)) {
                openDrawerModule = null;
                return true;
            }
            if (RenderUtils.hovered(mx, my, dx + dw - 42, gridY + 12, 18, 18)) {
                openDrawerModule.toggleFavorite();
                ConfigManager.save();
                return true;
            }
            if (RenderUtils.hovered(mx, my, dx + 12, gridY + 76, dw - 24, 24)) {
                openDrawerModule.toggle();
                ConfigManager.save();
                return true;
            }
            int sy = gridY + 112;
            for (Setting<?> s : openDrawerModule.getSettings()) {
                if (s instanceof Setting.Bool b) {
                    if (RenderUtils.hovered(mx, my, dx + dw - 48, sy - 2, 36, 20)) {
                        b.toggle();
                        ConfigManager.save();
                        return true;
                    }
                    sy += 24;
                } else if (s instanceof Setting.Slider sl) {
                    if (RenderUtils.hovered(mx, my, dx + 12, sy + 8, dw - 24, 14)) {
                        sl.setNormalized((float) (mx - (dx + 12)) / (dw - 24));
                        draggingSlider = sl;
                        ConfigManager.save();
                        return true;
                    }
                    sy += 28;
                }
            }
            if (openDrawerModule.getCategory() == ModuleCategory.HUD
                    && RenderUtils.hovered(mx, my, dx + dw - 72, gridY + gridH - 24, 60, 18)) {
                if (client != null) client.setScreen(new HudEditorScreen(this));
                return true;
            }
        }

        // Card grid clicks
        int drawerW = openDrawerModule != null ? 240 : 0;
        int gridX = px + 14;
        int gridW = pw - 28 - drawerW;
        int cols = gridW < 420 ? 3 : 4;
        int gap = 8;
        int cardW = (gridW - gap * (cols - 1)) / cols;
        int cardH = 82;

        List<Module> list = ModuleManager.filter(activeCategory, searchQuery, favoritesOnly, enabledOnly);
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = gridX + (i % cols) * (cardW + gap);
            int y = gridY + (i / cols) * (cardH + gap) - Math.round(scrollY);
            if (y + cardH < gridY || y > gridY + gridH) continue;
            if (RenderUtils.hovered(mx, my, x, y, cardW, cardH)) {
                if (RenderUtils.hovered(mx, my, x + cardW - 24, y + 4, 20, 20)) {
                    openDrawerModule = (openDrawerModule == m) ? null : m;
                } else {
                    m.toggle();
                    ConfigManager.save();
                }
                return true;
            }
        }
        return false;
    }

    private boolean clickStyleTab(double mx, double my, int px, int cy, int pw) {
        int tx = px + 20;
        int ty = cy + 40;
        for (ThemePreset p : ThemeManager.getPresets()) {
            int w = textRenderer.getWidth(p.name()) + 28;
            if (tx + w > px + pw - 20) {
                tx = px + 20;
                ty += 28;
            }
            if (RenderUtils.hovered(mx, my, tx, ty, w, 22)) {
                ThemeManager.applyPreset(p.name());
                ConfigManager.save();
                return true;
            }
            tx += w + 6;
        }
        int sy = ty + 44;
        if (RenderUtils.hovered(mx, my, px + 20, sy + 8, 280, 16)) {
            draggingThemeSlider = "menuSize";
            updateThemeSlider(mx, px + 20, 280);
            return true;
        }
        if (RenderUtils.hovered(mx, my, px + 20, sy + 44, 280, 16)) {
            draggingThemeSlider = "hudSize";
            updateThemeSlider(mx, px + 20, 280);
            return true;
        }
        if (RenderUtils.hovered(mx, my, px + 20, sy + 80, 280, 16)) {
            draggingThemeSlider = "hudCorners";
            updateThemeSlider(mx, px + 20, 280);
            return true;
        }
        return false;
    }

    private void updateThemeSlider(double mx, int x, int w) {
        float norm = Math.max(0f, Math.min(1f, (float) (mx - x) / w));
        if ("menuSize".equals(draggingThemeSlider)) {
            ThemeManager.menuSize = 0.80f + norm * 0.50f;
        } else if ("hudSize".equals(draggingThemeSlider)) {
            ThemeManager.hudSize = 0.70f + norm * 0.80f;
        } else if ("hudCorners".equals(draggingThemeSlider)) {
            ThemeManager.hudCorners = norm * 12.0f;
        }
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (draggingSlider != null && openDrawerModule != null) {
            int baseW = Math.min(width - 40, 740);
            int pw = Math.min(width - 12, Math.round(baseW * Math.min(1.15f, Math.max(0.80f, ThemeManager.menuSize))));
            int px = (width - pw) / 2;
            int dx = px + pw - 14 - 230;
            draggingSlider.setNormalized((float) (click.x() - (dx + 12)) / (230 - 24));
            return true;
        }
        if (draggingThemeSlider != null) {
            int baseW = Math.min(width - 40, 740);
            int pw = Math.min(width - 12, Math.round(baseW * Math.min(1.15f, Math.max(0.80f, ThemeManager.menuSize))));
            int px = (width - pw) / 2;
            updateThemeSlider(click.x(), px + 20, 280);
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (draggingSlider != null || draggingThemeSlider != null) {
            draggingSlider = null;
            draggingThemeSlider = null;
            ConfigManager.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (activeTab == NavTab.MODULES) {
            scrollY = Math.max(0f, scrollY - (float) verticalAmount * 22f);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (searchFocused && activeTab == NavTab.MODULES) {
            int cp = input.codepoint();
            if (cp >= 32 && cp < 127) {
                searchQuery += (char) cp;
                scrollY = 0f;
                return true;
            }
        }
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (searchFocused && input.key() == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
            searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
            scrollY = 0f;
            return true;
        }
        if (input.key() == GLFW.GLFW_KEY_ESCAPE) {
            ConfigManager.save();
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
