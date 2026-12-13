package dev.echovisuals.feature.visual;

import dev.echovisuals.EchoVisualsClient;
import dev.echovisuals.feature.Category;
import dev.echovisuals.feature.Feature;
import dev.echovisuals.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

/** Hold the zoom key (Z by default) to smoothly narrow your field of view. */
public class Zoom extends Feature {
    private final NumberSetting zoomFov = add(new NumberSetting("Zoom FOV", 30, 30, 70, 1));
    private final NumberSetting smoothness = add(new NumberSetting("Smoothness", 0.35, 0.1, 0.9, 0.05));

    private boolean active;
    private int originalFov;
    private double currentFov;

    public Zoom() {
        super("Zoom", "Hold the zoom key to look closer", Category.VISUALS);
    }

    @Override
    public void tick(MinecraftClient mc) {
        boolean wantZoom = EchoVisualsClient.zoomKey != null
                && EchoVisualsClient.zoomKey.isPressed()
                && mc.currentScreen == null;
        var option = mc.options.getFov();

        if (wantZoom) {
            if (!active) {
                originalFov = option.getValue();
                currentFov = originalFov;
                active = true;
            }
            currentFov += (zoomFov.get() - currentFov) * smoothness.get();
            option.setValue((int) Math.round(currentFov));
        } else if (active) {
            currentFov += (originalFov - currentFov) * smoothness.get();
            if (Math.abs(originalFov - currentFov) < 1.0) {
                option.setValue(originalFov);
                active = false;
            } else {
                option.setValue((int) Math.round(currentFov));
            }
        }
    }

    /** Put the player's real FOV setting back immediately. */
    public void restore(MinecraftClient mc) {
        if (active) {
            mc.options.getFov().setValue(originalFov);
            active = false;
        }
    }

    @Override
    protected void onDisable() {
        restore(MinecraftClient.getInstance());
    }
}
