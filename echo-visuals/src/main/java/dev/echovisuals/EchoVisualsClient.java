package dev.echovisuals;

import com.mojang.logging.LogUtils;
import dev.echovisuals.config.BindManager;
import dev.echovisuals.config.ConfigManager;
import dev.echovisuals.feature.Features;
import dev.echovisuals.gui.BindsScreen;
import dev.echovisuals.gui.ClickGuiScreen;
import dev.echovisuals.gui.EchoTitleScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

public final class EchoVisualsClient implements ClientModInitializer {
    public static final Logger LOGGER = LogUtils.getLogger();
    public static KeyBinding menuKey;
    public static KeyBinding zoomKey;
    public static KeyBinding bindsKey;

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

        bindsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.darkness.binds",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_CONTROL,
                "key.categories.misc"
        ));

        ConfigManager.load();
        BindManager.load();

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.world == null) return;
            if (mc.currentScreen != null || mc.options.hudHidden) return;
            Features.renderHud(context, mc);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world instanceof ClientWorld) {
                Features.attack(MinecraftClient.getInstance(), entity);
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.currentScreen != null && mc.currentScreen.getClass() == TitleScreen.class) {
                mc.setScreen(new EchoTitleScreen());
            }

            while (menuKey.wasPressed()) {
                if (mc.currentScreen == null) {
                    mc.setScreen(new ClickGuiScreen());
                } else if (mc.currentScreen instanceof ClickGuiScreen) {
                    mc.setScreen(null);
                }
            }

            while (bindsKey.wasPressed()) {
                if (mc.currentScreen == null) {
                    mc.setScreen(new BindsScreen());
                }
            }

            BindManager.tick(mc);

            if (mc.player != null && mc.world != null) {
                Features.tick(mc);
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ConfigManager.save();
            BindManager.save();
        });
        LOGGER.info("DARKNESS client initialized. Menu key: Right Shift");
    }
}
