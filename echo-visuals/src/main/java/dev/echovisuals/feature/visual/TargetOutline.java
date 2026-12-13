package dev.echovisuals.feature.visual;

import dev.echovisuals.feature.Category;
import dev.echovisuals.feature.Feature;
import dev.echovisuals.feature.Features;
import dev.echovisuals.setting.BoolSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;

/** Draws the game's glow outline around the entity under your crosshair. Only visible on your screen. */
public class TargetOutline extends Feature {
    private final BoolSetting playersOnly = add(new BoolSetting("Players only", false));

    public TargetOutline() {
        super("Target Outline", "Outline around the entity you look at", Category.VISUALS);
    }

    /** Called from the MinecraftClient mixin for every entity that is about to be rendered. */
    public static boolean shouldOutline(Entity entity) {
        TargetOutline feature = Features.get(TargetOutline.class);
        if (feature == null || !feature.isEnabled()) {
            return false;
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) {
            return false;
        }
        if (hit.getEntity() != entity || entity == mc.player) {
            return false;
        }
        return !feature.playersOnly.get() || entity instanceof PlayerEntity;
    }
}
