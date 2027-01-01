package com.eaglehub.gui;

import com.eaglehub.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;

public class RenderUtils {

    public static void fillRoundedRect(DrawContext ctx, int x, int y, int w, int h, int radius, int color) {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (r == 0) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        // Center body
        ctx.fill(x + r, y, x + w - r, y + h, color);
        // Left & right strips
        ctx.fill(x, y + r, x + r, y + h - r, color);
        ctx.fill(x + w - r, y + r, x + w, y + h - r, color);
        // Corners (stepped anti-aliased feel)
        for (int i = 0; i < r; i++) {
            int dx = (int) Math.round(r - Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5)));
            ctx.fill(x + dx, y + i, x + r, y + i + 1, color);
            ctx.fill(x + w - r, y + i, x + w - dx, y + i + 1, color);
            ctx.fill(x + dx, y + h - i - 1, x + r, y + h - i, color);
            ctx.fill(x + w - r, y + h - i - 1, x + w - dx, y + h - i, color);
        }
    }

    public static void drawBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y + 1, x + 1, y + h - 1, color);
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    /**
     * Draws an animated perimeter glowing border cycling between Accent (#91DDFF),
     * crisp ice white (#EFF7FD), and soft lavender (#C4B5FD) around active ON cards.
     */
    public static void drawAnimatedGlowBorder(DrawContext ctx, int x, int y, int w, int h, float timeSec, float intensity) {
        if (intensity <= 0.01f) return;
        int alphaOuter = Math.round(52 * intensity);
        int alphaMain = Math.round(235 * intensity);

        int cyan = ThemeManager.accent;
        int white = 0xFFEFF7FD;
        int lavender = 0xFFC4B5FD;

        // Soft outer halo
        int haloColor = ThemeManager.withAlpha(cyan, alphaOuter);
        drawBorder(ctx, x - 1, y - 1, w + 2, h + 2, haloColor);

        int segments = 16;
        // Top & Bottom edges
        int segW = Math.max(1, (int) Math.ceil(w / (float) segments));
        for (int i = 0; i < segments; i++) {
            float sx = x + i * segW;
            int ex = Math.min(x + w, (int) sx + segW);
            float tTop = ((i / (float) segments) * 0.5f - timeSec * 0.35f);
            float tBot = (0.5f + (1f - i / (float) segments) * 0.5f - timeSec * 0.35f);
            ctx.fill((int) sx, y, ex, y + 1, ThemeManager.withAlpha(sampleTriGradient(tTop, cyan, white, lavender), alphaMain));
            ctx.fill((int) sx, y + h - 1, ex, y + h, ThemeManager.withAlpha(sampleTriGradient(tBot, cyan, white, lavender), alphaMain));
        }
        // Left & Right edges
        int segH = Math.max(1, (int) Math.ceil(h / (float) segments));
        for (int i = 0; i < segments; i++) {
            float sy = y + i * segH;
            int ey = Math.min(y + h, (int) sy + segH);
            float tRight = (0.25f + (i / (float) segments) * 0.25f - timeSec * 0.35f);
            float tLeft = (0.75f + (1f - i / (float) segments) * 0.25f - timeSec * 0.35f);
            ctx.fill(x + w - 1, (int) sy, x + w, ey, ThemeManager.withAlpha(sampleTriGradient(tRight, cyan, white, lavender), alphaMain));
            ctx.fill(x, (int) sy, x + 1, ey, ThemeManager.withAlpha(sampleTriGradient(tLeft, cyan, white, lavender), alphaMain));
        }
    }

    public static int sampleTriGradient(float t, int c1, int c2, int c3) {
        float w = t - (float) Math.floor(t);
        if (w < 0.333f) {
            return lerpColor(c1, c2, w / 0.333f);
        } else if (w < 0.666f) {
            return lerpColor(c2, c3, (w - 0.333f) / 0.333f);
        } else {
            return lerpColor(c3, c1, (w - 0.666f) / 0.334f);
        }
    }

    public static int lerpColor(int a, int b, float t) {
        float f = Math.max(0f, Math.min(1f, t));
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int r = Math.round(ar + (br - ar) * f);
        int g = Math.round(ag + (bg - ag) * f);
        int bl = Math.round(ab + (bb - ab) * f);
        return (0xFF << 24) | (r << 16) | (g << 8) | bl;
    }

    public static boolean hovered(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
