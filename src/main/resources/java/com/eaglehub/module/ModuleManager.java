package com.eaglehub.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    public static void init() {
        MODULES.clear();

        // Exact 37-module order matching the Rime/EagleHub layout (19 HUD, 11 Visual, 7 Utility)
        // Row 1
        register(new Module("FPS", "Frames per second, updated once each second.", ModuleCategory.HUD, "FPS", true, 12, 12)
                .addSetting(new Setting.Bool("Background", "Show a dark pill behind FPS.", true))
                .addSetting(new Setting.Slider("Background opacity", "Control badge transparency.", 80f, 0f, 100f, "%"))
                .addSetting(new Setting.Slider("Text size", "Adjust FPS text scale.", 112f, 70f, 150f, "%"))
                .addSetting(new Setting.Bool("Show "FPS" after the number", "Append FPS label.", true)));
        register(new Module("Keystrokes", "Shows movement and mouse button presses.", ModuleCategory.HUD, "KEY", false, 12, 46));
        register(new Module("Crosshair", "Custom responsive crosshair styles.", ModuleCategory.VISUAL, "+", false, 0, 0));
        register(new Module("Clock", "Displays the current local time.", ModuleCategory.HUD, "CLK", false, 12, 82)
                .addSetting(new Setting.Bool("Background", "Show a dark pill behind Clock.", true))
                .addSetting(new Setting.Slider("Background opacity", "Control badge transparency.", 75f, 0f, 100f, "%")));

        // Row 2
        register(new Module("Armor HUD", "Displays equipped armor and durability.", ModuleCategory.HUD, "ARM", false, 12, 116));
        register(new Module("Coordinates", "Shows your current XYZ position.", ModuleCategory.HUD, "XYZ", false, 12, 148)
                .addSetting(new Setting.Bool("Background", "Show a dark pill behind XYZ.", true))
                .addSetting(new Setting.Slider("Background opacity", "Control badge transparency.", 75f, 0f, 100f, "%")));
        register(new Module("Zoom", "Smooth camera zoom when holding a key.", ModuleCategory.VISUAL, "ZM", true, 0, 0)
                .addSetting(new Setting.Slider("Zoom factor", "Adjust magnification level.", 3.5f, 1.5f, 8.0f, "x")));
        register(new Module("Toggle Sprint", "Automatically keeps sprinting enabled.", ModuleCategory.UTILITY, "SPR", true, 0, 0));

        // Row 3
        register(new Module("Potion Effects", "Compact active status effects display.", ModuleCategory.HUD, "EFF", false, 12, 180));
        register(new Module("CPS", "Live clicks per second counter.", ModuleCategory.HUD, "CPS", false, 12, 212)
                .addSetting(new Setting.Bool("Background", "Show a dark pill behind CPS.", true)));
        register(new Module("Memory", "Shows JVM memory usage in percent.", ModuleCategory.HUD, "RAM", false, 12, 244)
                .addSetting(new Setting.Bool("Background", "Show a dark pill behind Memory.", true)));
        register(new Module("Stopwatch", "Minimal in-game timer widget.", ModuleCategory.HUD, "TIM", false, 12, 276));

        // Row 4
        register(new Module("Frame Generation", "Experimental frame smoothing option.", ModuleCategory.VISUAL, "FG", false, 0, 0));
        register(new Module("builderZ", "Quick building helper utilities.", ModuleCategory.UTILITY, "BLD", false, 0, 0));
        register(new Module("Minimap", "Compact circular overhead map.", ModuleCategory.HUD, "MAP", false, 200, 12));
        register(new Module("Waypoints", "Save and track important world locations.", ModuleCategory.UTILITY, "WPT", false, 0, 0));

        // Row 5
        register(new Module("Kill Effects", "Visual particle burst on player kills.", ModuleCategory.VISUAL, "KIL", false, 0, 0));
        register(new Module("Hit Effects", "Custom impact feedback particles.", ModuleCategory.VISUAL, "HIT", false, 0, 0));
        register(new Module("Combo", "Tracks consecutive combat hits.", ModuleCategory.HUD, "CMB", false, 120, 46));
        register(new Module("Tab List", "Enhanced compact player list overlay.", ModuleCategory.HUD, "TAB", true, 0, 0));

        // Row 6
        register(new Module("Hurt Cam", "Reduces or disables screen shake on hit.", ModuleCategory.VISUAL, "HRT", false, 0, 0));
        register(new Module("Session Stats", "Tracks kills, playtime, and distance.", ModuleCategory.HUD, "STS", false, 120, 82));
        register(new Module("Death Recap", "Summary card shown after respawning.", ModuleCategory.HUD, "DRC", false, 120, 116));
        register(new Module("Performance Graph", "Live frametime sparkline graph.", ModuleCategory.HUD, "GRF", false, 120, 148));

        // Row 7
        register(new Module("Shader", "Quick visual post-processing preset.", ModuleCategory.VISUAL, "SHD", false, 0, 0));
        register(new Module("Chat", "Clean glassmorphic in-game chat box.", ModuleCategory.HUD, "CHT", true, 12, 320));
        register(new Module("Debug Screen", "Streamlined F3 diagnostics overlay.", ModuleCategory.HUD, "DBG", false, 12, 360));
        register(new Module("Pack Changer", "Change global resource packs inside a world or server without returning to the main menu.", ModuleCategory.UTILITY, "PCK", true, 0, 0));

        // Row 8
        register(new Module("Block Outline", "Custom glowing targeted block outline.", ModuleCategory.VISUAL, "BLK", false, 0, 0));
        register(new Module("Toggle Sneak", "Toggle crouching instead of holding.", ModuleCategory.UTILITY, "SNK", false, 0, 0));
        register(new Module("Dynamic Lights", "Emitted glow from held torches and lanterns.", ModuleCategory.VISUAL, "LGT", false, 0, 0));
        register(new Module("Game HUD", "Custom styled health, hunger, and XP bars.", ModuleCategory.HUD, "HUD", false, 0, 0));

        // Row 9
        register(new Module("Game Menus", "Modern EagleHub styling for Worlds, Servers, and Settings.", ModuleCategory.VISUAL, "MNU", true, 0, 0));
        register(new Module("Proximity Chat", "Voice chat by distance with radar range, keybinds, and HUD sign.", ModuleCategory.UTILITY, "VOX", false, 360, 180)
                .addSetting(new Setting.Bool("My sign and who talks", "Show talking indicator.", true))
                .addSetting(new Setting.Bool("Names", "Display player names.", true))
                .addSetting(new Setting.Bool("Heads", "Display player avatars.", true))
                .addSetting(new Setting.Bool("Background", "Show dark pill background.", true))
                .addSetting(new Setting.Slider("Background opacity", "Control pill opacity.", 74f, 0f, 100f, "%"))
                .addSetting(new Setting.Slider("Voice range", "Blocks your voice carries.", 32f, 8f, 64f, " blocks")));
        register(new Module("Inventory HUD", "Live mini preview of inventory slots.", ModuleCategory.HUD, "INV", false, 200, 180));
        register(new Module("Performance", "Helps Minecraft run faster and smoother.", ModuleCategory.UTILITY, "PRF", false, 0, 0)
                .addSetting(new Setting.Bool("Fast Rendering", "Skips land and mobs you can't see.", true))
                .addSetting(new Setting.Bool("Adaptive LOD", "Simpler land far away, full detail close.", true))
                .addSetting(new Setting.Bool("Frame Pacing", "Begins with Minecraft's next start.", true))
                .addSetting(new Setting.Bool("Lighter Effects", "Eases shader, map and effects when busy.", true))
                .addSetting(new Setting.Bool("Low Fire", "Keeps flames low while you burn.", true))
                .addSetting(new Setting.Bool("No Fog", "No fog in the distance.", false)));

        // Row 10
        register(new Module("Motion Blur", "Subtle cinematic movement blur.", ModuleCategory.VISUAL, "BLR", false, 0, 0)
                .addSetting(new Setting.Slider("Blur strength", "Intensity of motion blur.", 35f, 5f, 100f, "%")));
    }

    private static void register(Module module) {
        MODULES.add(module);
    }

    public static List<Module> getAll() {
        return Collections.unmodifiableList(MODULES);
    }

    public static Module get(String name) {
        for (Module m : MODULES) {
            if (m.getName().equalsIgnoreCase(name)) return m;
        }
        return null;
    }

    public static int countCategory(ModuleCategory category) {
        if (category == ModuleCategory.ALL) return MODULES.size();
        int c = 0;
        for (Module m : MODULES) {
            if (m.getCategory() == category) c++;
        }
        return c;
    }

    public static int countEnabled(ModuleCategory category) {
        int c = 0;
        for (Module m : MODULES) {
            if (m.isEnabled() && (category == ModuleCategory.ALL || m.getCategory() == category)) {
                c++;
            }
        }
        return c;
    }

    public static List<Module> filter(ModuleCategory category, String query, boolean favoritesOnly, boolean enabledOnly) {
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) {
            if (category != ModuleCategory.ALL && m.getCategory() != category) continue;
            if (favoritesOnly && !m.isFavorite()) continue;
            if (enabledOnly && !m.isEnabled()) continue;
            if (!q.isEmpty() && !m.getName().toLowerCase().contains(q) && !m.getDescription().toLowerCase().contains(q)) {
                continue;
            }
            out.add(m);
        }
        return out;
    }
}
