package com.eaglehub;

import com.eaglehub.config.ConfigManager;
import com.eaglehub.gui.EagleHubScreen;
import com.eaglehub.hud.HudRenderer;
import com.eaglehub.module.Module;
import com.eaglehub.module.ModuleManager;
import com.eaglehub.theme.ThemeManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EagleHubClient implements ClientModInitializer {
    public static final String MOD_ID = "eaglehub";
    public static final String VERSION = "1.0.0";
    public static final Logger LOGGER = LoggerFactory.getLogger("EagleHub");

    public static KeyBinding openMenuKey;
    private static boolean sprintWasForced = false;
    private static boolean sneakWasForced = false;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing EagleHub Client v{}", VERSION);

        ThemeManager.init();
        ModuleManager.init();
        ConfigManager.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.eaglehub.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                KeyBinding.Category.MISC
        ));

        HudRenderCallback.EVENT.register(HudRenderer::render);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen instanceof EagleHubScreen) {
                    client.setScreen(null);
                } else {
                    client.setScreen(new EagleHubScreen());
                }
            }

            if (client.player == null) return;

            Module toggleSprint = ModuleManager.get("Toggle Sprint");
            if (toggleSprint != null && toggleSprint.isEnabled()) {
                client.options.sprintKey.setPressed(true);
                sprintWasForced = true;
            } else if (sprintWasForced) {
                client.options.sprintKey.setPressed(false);
                sprintWasForced = false;
            }

            Module toggleSneak = ModuleManager.get("Toggle Sneak");
            if (toggleSneak != null && toggleSneak.isEnabled()) {
                client.options.sneakKey.setPressed(true);
                sneakWasForced = true;
            } else if (sneakWasForced) {
                client.options.sneakKey.setPressed(false);
                sneakWasForced = false;
            }

            // Fullbright / Performance subtle client tick hook
            HudRenderer.tickCpsTracker();
        });
    }
}
