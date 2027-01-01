package com.eaglehub.gui;

import com.eaglehub.config.ConfigManager;
import com.eaglehub.hud.HudRenderer;
import com.eaglehub.module.Module;
import com.eaglehub.module.ModuleManager;
import com.eaglehub.theme.ThemeManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
    private final Screen parent;
    private Module dragging = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("Arrange HUD"));
        this.parent = parent;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Subtle dark tint over live game
        ctx.fill(0, 0, width, height, 0x40000000);

        // Render draggable HUD widgets with cyan outline
        if (client != null) {
            HudRenderer.renderWidgets(ctx, client, true);
        }

        // Top centered floating pill bar
        int barW = 310;
        int barH = 42;
        int bx = (width - barW) / 2;
        int by = 14;
        RenderUtils.fillRoundedRect(ctx, bx, by, barW, barH, 12, ThemeManager.withAlpha(ThemeManager.panel, 0xEB));
        RenderUtils.drawBorder(ctx, bx, by, barW, barH, ThemeManager.subtleBorder());

        ctx.drawTextWithShadow(textRenderer, "Arrange HUD", bx + 14, by + 9, ThemeManager.text);
        ctx.drawTextWithShadow(textRenderer, "Drag enabled widgets. Esc closes.", bx + 14, by + 23, ThemeManager.mutedText());

        // Snap toggle
        int snapX = bx + 190;
        int snapY = by + 13;
        RenderUtils.fillRoundedRect(ctx, snapX, snapY, 44, 16, 8,
                ThemeManager.snapHudToGrid ? ThemeManager.accent : 0xFF334155);
        int knobX = ThemeManager.snapHudToGrid ? snapX + 30 : snapX + 2;
        RenderUtils.fillRoundedRect(ctx, knobX, snapY + 2, 12, 12, 6, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Snap", snapX - 28, snapY + 4, ThemeManager.mutedText());

        // Done button
        int doneX = bx + 246;
        int doneY = by + 9;
        RenderUtils.fillRoundedRect(ctx, doneX, doneY, 54, 24, 10, ThemeManager.accent);
        int tw = textRenderer.getWidth("Done");
        ctx.drawText(textRenderer, "Done", doneX + (54 - tw) / 2, doneY + 8, 0xFF0E161C, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        int barW = 310;
        int bx = (width - barW) / 2;
        int by = 14;

        // Done button
        if (RenderUtils.hovered(mx, my, bx + 246, by + 9, 54, 24)) {
            ConfigManager.save();
            if (client != null) client.setScreen(parent);
            return true;
        }
        // Snap toggle
        if (RenderUtils.hovered(mx, my, bx + 190, by + 13, 44, 16)) {
            ThemeManager.snapHudToGrid = !ThemeManager.snapHudToGrid;
            return true;
        }

        // Hit-test enabled HUD widgets
        String[] hudNames = {"FPS", "Coordinates", "Clock", "CPS", "Memory", "Proximity Chat"};
        for (String name : hudNames) {
            Module m = ModuleManager.get(name);
            if (m == null || !m.isEnabled()) continue;
            if (RenderUtils.hovered(mx, my, m.getHudX(), m.getHudY(), 90, 22)) {
                dragging = m;
                dragOffsetX = (int) mx - m.getHudX();
                dragOffsetY = (int) my - m.getHudY();
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (dragging != null) {
            int nx = (int) click.x() - dragOffsetX;
            int ny = (int) click.y() - dragOffsetY;
            if (ThemeManager.snapHudToGrid) {
                nx = Math.round(nx / 8f) * 8;
                ny = Math.round(ny / 8f) * 8;
            }
            nx = Math.max(0, Math.min(width - 40, nx));
            ny = Math.max(0, Math.min(height - 20, ny));
            dragging.setHudX(nx);
            dragging.setHudY(ny);
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging != null) {
            ConfigManager.save();
            dragging = null;
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
