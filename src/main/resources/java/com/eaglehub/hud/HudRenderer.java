package com.eaglehub.hud;

import com.eaglehub.gui.HudEditorScreen;
import com.eaglehub.gui.RenderUtils;
import com.eaglehub.module.Module;
import com.eaglehub.module.ModuleManager;
import com.eaglehub.theme.ThemeManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;

public class HudRenderer {
    private static final DateTimeFormatter CLOCK_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final Deque<Long> CLICKS = new ArrayDeque<>();
    private static boolean wasAttackDown = false;

    public static void tickCpsTracker() {
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean down = mc.options.attackKey.isPressed();
        if (down && !wasAttackDown) {
            CLICKS.addLast(System.currentTimeMillis());
        }
        wasAttackDown = down;
        long cutoff = System.currentTimeMillis() - 1000L;
        while (!CLICKS.isEmpty() && CLICKS.peekFirst() < cutoff) {
            CLICKS.removeFirst();
        }
    }

    public static int getCps() {
        return CLICKS.size();
    }

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        if (mc.currentScreen instanceof HudEditorScreen) return; // Rendered with outlines in editor

        renderWidgets(ctx, mc, false);
    }

    public static void renderWidgets(DrawContext ctx, MinecraftClient mc, boolean showOutlines) {
        TextRenderer tr = mc.textRenderer;
        int r = Math.round(ThemeManager.hudCorners);

        Module fpsMod = ModuleManager.get("FPS");
        if (fpsMod != null && fpsMod.isEnabled()) {
            boolean showSuffix = fpsMod.getBoolSetting("Show \"FPS\" after the number", true);
            String label = mc.getCurrentFps() + (showSuffix ? " FPS" : "");
            int opacity = Math.round(fpsMod.getSliderSetting("Background opacity", 80f) * 2.55f);
            boolean bg = fpsMod.getBoolSetting("Background", true);
            drawBadge(ctx, tr, label, fpsMod.getHudX(), fpsMod.getHudY(), r, bg, opacity, showOutlines);
        }

        Module xyzMod = ModuleManager.get("Coordinates");
        if (xyzMod != null && xyzMod.isEnabled() && mc.player != null) {
            String label = String.format("XYZ %d %d %d",
                    mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ());
            int opacity = Math.round(xyzMod.getSliderSetting("Background opacity", 75f) * 2.55f);
            boolean bg = xyzMod.getBoolSetting("Background", true);
            drawBadge(ctx, tr, label, xyzMod.getHudX(), xyzMod.getHudY(), r, bg, opacity, showOutlines);
        }

        Module clockMod = ModuleManager.get("Clock");
        if (clockMod != null && clockMod.isEnabled()) {
            String label = LocalTime.now().format(CLOCK_FMT);
            drawBadge(ctx, tr, label, clockMod.getHudX(), clockMod.getHudY(), r, true, 195, showOutlines);
        }

        Module cpsMod = ModuleManager.get("CPS");
        if (cpsMod != null && cpsMod.isEnabled()) {
            drawBadge(ctx, tr, getCps() + " CPS", cpsMod.getHudX(), cpsMod.getHudY(), r, true, 195, showOutlines);
        }

        Module memMod = ModuleManager.get("Memory");
        if (memMod != null && memMod.isEnabled()) {
            Runtime rt = Runtime.getRuntime();
            long used = rt.totalMemory() - rt.freeMemory();
            int pct = (int) Math.round((used * 100.0) / Math.max(1L, rt.maxMemory()));
            drawBadge(ctx, tr, "RAM " + pct + "%", memMod.getHudX(), memMod.getHudY(), r, true, 195, showOutlines);
        }

        Module proxMod = ModuleManager.get("Proximity Chat");
        if (proxMod != null && proxMod.isEnabled()) {
            int opacity = Math.round(proxMod.getSliderSetting("Background opacity", 74f) * 2.55f);
            boolean bg = proxMod.getBoolSetting("Background", true);
            drawBadge(ctx, tr, "// Voice", proxMod.getHudX(), proxMod.getHudY(), r, bg, opacity, showOutlines);
        }
    }

    public static int badgeWidth(TextRenderer tr, String text) {
        return tr.getWidth(text) + 16;
    }

    public static int badgeHeight() {
        return 20;
    }

    private static void drawBadge(DrawContext ctx, TextRenderer tr, String label, int x, int y,
                                  int r, boolean bg, int alpha, boolean outline) {
        int w = badgeWidth(tr, label);
        int h = badgeHeight();
        if (bg) {
            RenderUtils.fillRoundedRect(ctx, x, y, w, h, r, ThemeManager.withAlpha(ThemeManager.hudBackground, alpha));
        }
        if (outline) {
            RenderUtils.drawBorder(ctx, x, y, w, h, ThemeManager.withAlpha(ThemeManager.accent, 0xCC));
        } else {
            RenderUtils.drawBorder(ctx, x, y, w, h, ThemeManager.withAlpha(ThemeManager.text, 0x22));
        }
        ctx.drawTextWithShadow(tr, label, x + 8, y + 6, ThemeManager.text);
    }
}
