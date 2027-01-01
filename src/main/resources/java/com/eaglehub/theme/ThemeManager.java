package com.eaglehub.theme;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ThemeManager {
    private static final List<ThemePreset> PRESETS = new ArrayList<>();

    public static String activePresetName = "Night";
    public static int accent = 0xFF91DDFF;
    public static int panel = 0xFF0E161C;
    public static int card = 0xFF1A242C;
    public static int text = 0xFFEFF7FD;
    public static int hudBackground = 0xFF090B0E;

    public static float menuSize = 1.0f;   // 0.80 - 1.30
    public static float hudSize = 1.12f;    // 0.70 - 1.50
    public static float hudCorners = 6.0f;  // 0.0 - 12.0
    public static boolean reducedMotion = false;
    public static boolean snapHudToGrid = false;

    public static void init() {
        PRESETS.clear();
        PRESETS.add(new ThemePreset("Daylight", 0xFF38BDF8, 0xFFE8F0F6, 0xFFFFFFFF, 0xFF0F172A, 0xCCFFFFFF));
        PRESETS.add(new ThemePreset("Night",    0xFF91DDFF, 0xFF0E161C, 0xFF1A242C, 0xFFEFF7FD, 0xFF090B0E));
        PRESETS.add(new ThemePreset("Mint",     0xFF6EE7B7, 0xFF0D1917, 0xFF152925, 0xFFECFDF5, 0xFF081210));
        PRESETS.add(new ThemePreset("Lilac",    0xFFC4B5FD, 0xFF14111F, 0xFF211C33, 0xFFF5F3FF, 0xFF0C0914));
        PRESETS.add(new ThemePreset("Rose",     0xFFFDA4AF, 0xFF1C1014, 0xFF2B1920, 0xFFFFF1F2, 0xFF12080B));
        PRESETS.add(new ThemePreset("Ember",    0xFFFDBA74, 0xFF1C120D, 0xFF2C1D15, 0xFFFFF7ED, 0xFF120A06));
        PRESETS.add(new ThemePreset("Ocean",    0xFF60A5FA, 0xFF0B1524, 0xFF14243B, 0xFFEFF6FF, 0xFF070E18));
        PRESETS.add(new ThemePreset("Grape",    0xFFD8B4FE, 0xFF160E21, 0xFF251836, 0xFFFAF5FF, 0xFF0E0816));
        PRESETS.add(new ThemePreset("Lime",     0xFFBEF264, 0xFF12180C, 0xFF1E2914, 0xFFF7FEE7, 0xFF0B1006));
        PRESETS.add(new ThemePreset("Sand",     0xFFFDE68A, 0xFF1A1610, 0xFF2B241A, 0xFFFFFBEB, 0xFF120F0A));
        PRESETS.add(new ThemePreset("Mono",     0xFFE2E8F0, 0xFF111315, 0xFF1E2226, 0xFFF8FAFC, 0xFF0A0B0D));
    }

    public static List<ThemePreset> getPresets() {
        return Collections.unmodifiableList(PRESETS);
    }

    public static void applyPreset(String name) {
        for (ThemePreset p : PRESETS) {
            if (p.name().equalsIgnoreCase(name)) {
                activePresetName = p.name();
                accent = p.accent();
                panel = p.panel();
                card = p.card();
                text = p.text();
                hudBackground = p.hudBackground();
                return;
            }
        }
    }

    public static void resetColors() {
        applyPreset("Night");
    }

    public static int withAlpha(int rgb, int alpha) {
        return ((alpha & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }

    public static int mutedText() {
        return withAlpha(text, 0x9E);
    }

    public static int subtleBorder() {
        return withAlpha(text, 0x22);
    }

    public static String toHex(int color) {
        return String.format("%06X", color & 0xFFFFFF);
    }
}
