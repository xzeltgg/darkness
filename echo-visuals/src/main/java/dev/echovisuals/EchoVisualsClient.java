package dev.echovisuals;

import com.mojang.logging.LogUtils;
import dev.echovisuals.config.ConfigManager;
import dev.echovisuals.feature.Features;
import dev.echovisuals.gui.ClickGuiScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

public final class EchoVisualsClient implements ClientModInitializer {
    public static final Logger LOGGER = LogUtils.getLogger();
    public static KeyBinding menuKey;
    public static KeyBinding zoomKey;

    @Override
    public void onInitializeClient() {
        Features.init();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.darkness.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.categories.misc"
        ));

        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.darkness.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "key.categories.misc"
        ));

        ConfigManager.load();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.wasPressed()) {
                if (mc.currentScreen == null) {
                    mc.setScreen(new ClickGuiScreen());
                } else if (mc.currentScreen instanceof ClickGuiScreen) {
                    mc.setScreen(null);
                }
            }

            if (mc.player != null && mc.world != null) {
                Features.tick(mc);
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());
        LOGGER.info("DARKNESS client initialized. Menu key: Right Shift");
    }
}
