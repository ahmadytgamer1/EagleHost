package com.eaglehub.config;

import com.eaglehub.EagleHubClient;
import com.eaglehub.module.Module;
import com.eaglehub.module.ModuleManager;
import com.eaglehub.module.Setting;
import com.eaglehub.theme.ThemeManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("eaglehub.json");

    public static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("themePreset", ThemeManager.activePresetName);
        root.addProperty("accent", ThemeManager.accent);
        root.addProperty("panel", ThemeManager.panel);
        root.addProperty("card", ThemeManager.card);
        root.addProperty("text", ThemeManager.text);
        root.addProperty("hudBackground", ThemeManager.hudBackground);
        root.addProperty("menuSize", ThemeManager.menuSize);
        root.addProperty("hudSize", ThemeManager.hudSize);
        root.addProperty("hudCorners", ThemeManager.hudCorners);
        root.addProperty("reducedMotion", ThemeManager.reducedMotion);
        root.addProperty("snapHudToGrid", ThemeManager.snapHudToGrid);

        JsonObject modulesObj = new JsonObject();
        for (Module m : ModuleManager.getAll()) {
            JsonObject mObj = new JsonObject();
            mObj.addProperty("enabled", m.isEnabled());
            mObj.addProperty("favorite", m.isFavorite());
            mObj.addProperty("hudX", m.getHudX());
            mObj.addProperty("hudY", m.getHudY());
            JsonObject settingsObj = new JsonObject();
            for (Setting<?> s : m.getSettings()) {
                if (s instanceof Setting.Bool b) {
                    settingsObj.addProperty(b.getName(), b.getValue());
                } else if (s instanceof Setting.Slider sl) {
                    settingsObj.addProperty(sl.getName(), sl.getValue());
                }
            }
            mObj.add("settings", settingsObj);
            modulesObj.add(m.getName(), mObj);
        }
        root.add("modules", modulesObj);

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(root));
        } catch (IOException e) {
            EagleHubClient.LOGGER.error("Failed to save EagleHub config", e);
        }
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }
        try {
            String raw = Files.readString(CONFIG_PATH);
            JsonObject root = GSON.fromJson(raw, JsonObject.class);
            if (root == null) return;

            if (root.has("themePreset")) ThemeManager.activePresetName = root.get("themePreset").getAsString();
            if (root.has("accent")) ThemeManager.accent = root.get("accent").getAsInt();
            if (root.has("panel")) ThemeManager.panel = root.get("panel").getAsInt();
            if (root.has("card")) ThemeManager.card = root.get("card").getAsInt();
            if (root.has("text")) ThemeManager.text = root.get("text").getAsInt();
            if (root.has("hudBackground")) ThemeManager.hudBackground = root.get("hudBackground").getAsInt();
            if (root.has("menuSize")) ThemeManager.menuSize = root.get("menuSize").getAsFloat();
            if (root.has("hudSize")) ThemeManager.hudSize = root.get("hudSize").getAsFloat();
            if (root.has("hudCorners")) ThemeManager.hudCorners = root.get("hudCorners").getAsFloat();
            if (root.has("reducedMotion")) ThemeManager.reducedMotion = root.get("reducedMotion").getAsBoolean();
            if (root.has("snapHudToGrid")) ThemeManager.snapHudToGrid = root.get("snapHudToGrid").getAsBoolean();

            if (root.has("modules")) {
                JsonObject modulesObj = root.getAsJsonObject("modules");
                for (Module m : ModuleManager.getAll()) {
                    if (!modulesObj.has(m.getName())) continue;
                    JsonObject mObj = modulesObj.getAsJsonObject(m.getName());
                    if (mObj.has("enabled")) m.setEnabled(mObj.get("enabled").getAsBoolean());
                    if (mObj.has("favorite")) m.setFavorite(mObj.get("favorite").getAsBoolean());
                    if (mObj.has("hudX")) m.setHudX(mObj.get("hudX").getAsInt());
                    if (mObj.has("hudY")) m.setHudY(mObj.get("hudY").getAsInt());
                    if (mObj.has("settings")) {
                        JsonObject settingsObj = mObj.getAsJsonObject("settings");
                        for (Setting<?> s : m.getSettings()) {
                            JsonElement el = settingsObj.get(s.getName());
                            if (el == null) continue;
                            if (s instanceof Setting.Bool b) {
                                b.setValue(el.getAsBoolean());
                            } else if (s instanceof Setting.Slider sl) {
                                sl.setValue(el.getAsFloat());
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            EagleHubClient.LOGGER.error("Failed to load EagleHub config", e);
        }
    }
}
