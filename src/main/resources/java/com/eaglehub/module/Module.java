package com.eaglehub.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Module {
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private final String iconGlyph;
    private boolean enabled;
    private boolean favorite;
    private int hudX;
    private int hudY;
    private float toggleAnim; // 0.0 (off) -> 1.0 (on)
    private final List<Setting<?>> settings = new ArrayList<>();

    public Module(String name, String description, ModuleCategory category, String iconGlyph, boolean defaultEnabled, int hudX, int hudY) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.iconGlyph = iconGlyph;
        this.enabled = defaultEnabled;
        this.hudX = hudX;
        this.hudY = hudY;
        this.toggleAnim = defaultEnabled ? 1f : 0f;
    }

    public Module addSetting(Setting<?> setting) {
        settings.add(setting);
        return this;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ModuleCategory getCategory() {
        return category;
    }

    public String getIconGlyph() {
        return iconGlyph;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void toggle() {
        this.enabled = !this.enabled;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void toggleFavorite() {
        this.favorite = !this.favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public int getHudX() {
        return hudX;
    }

    public void setHudX(int hudX) {
        this.hudX = hudX;
    }

    public int getHudY() {
        return hudY;
    }

    public void setHudY(int hudY) {
        this.hudY = hudY;
    }

    public float getToggleAnim() {
        return toggleAnim;
    }

    public void updateAnimation(float dt, boolean reducedMotion) {
        float target = enabled ? 1f : 0f;
        if (reducedMotion) {
            toggleAnim = target;
            return;
        }
        float speed = Math.min(1f, dt * 10f);
        toggleAnim += (target - toggleAnim) * speed;
        if (Math.abs(target - toggleAnim) < 0.005f) {
            toggleAnim = target;
        }
    }

    public List<Setting<?>> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    public boolean getBoolSetting(String settingName, boolean fallback) {
        for (Setting<?> s : settings) {
            if (s instanceof Setting.Bool b && b.getName().equalsIgnoreCase(settingName)) {
                return b.getValue();
            }
        }
        return fallback;
    }

    public float getSliderSetting(String settingName, float fallback) {
        for (Setting<?> s : settings) {
            if (s instanceof Setting.Slider sl && sl.getName().equalsIgnoreCase(settingName)) {
                return sl.getValue();
            }
        }
        return fallback;
    }
}
