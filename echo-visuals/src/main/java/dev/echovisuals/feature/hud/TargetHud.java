package dev.echovisuals.feature.hud;

import dev.echovisuals.feature.HudFeature;
import dev.echovisuals.setting.BoolSetting;
import dev.echovisuals.util.Colors;
import dev.echovisuals.util.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

import java.util.Locale;

public class TargetHud extends HudFeature {
    private static final int KEEP_MS = 2500;

    private final BoolSetting showDistance = add(new BoolSetting("Show distance", true));

    private LivingEntity last;
    private int lastId = -1;
    private long lastSeenMs;
    private long lastFrameNs = System.nanoTime();
    private float shownFraction = 1f;

    public TargetHud() {
        super("Target HUD", "Health of the mob or player you look at", 0, 0);
    }

    @Override
    protected void defaultPosition(int screenWidth, int screenHeight) {
        x = screenWidth / 2 + 24;
        y = screenHeight / 2 + 18;
    }

    @Override
    protected void draw(DrawContext context, MinecraftClient mc, boolean preview) {
        long nowMs = System.currentTimeMillis();
        LivingEntity target = null;

        if (mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity living
                && living != mc.player) {
            target = living;
            last = living;
            lastSeenMs = nowMs;
        } else if (last != null && !last.isRemoved() && last.isAlive() && nowMs - lastSeenMs < KEEP_MS) {
            target = last;
        }

        String name;
        float health;
        float maxHealth;
        float distance = -1f;

        if (target != null) {
            name = target.getName().getString();
            health = target.getHealth();
            maxHealth = Math.max(1f, target.getMaxHealth());
            distance = mc.player.distanceTo(target);
            if (target.getId() != lastId) {
                lastId = target.getId();
                shownFraction = Math.min(1f, health / maxHealth);
            }
        } else if (preview) {
            name = "Target";
            health = 14f;
            maxHealth = 20f;
            distance = 4.2f;
        } else {
            width = 0;
            height = 0;
            return;
        }

        long nowNs = System.nanoTime();
        float dt = Math.min(0.1f, (nowNs - lastFrameNs) / 1_000_000_000f);
        lastFrameNs = nowNs;

        float fraction = Math.max(0f, Math.min(1f, health / maxHealth));
        shownFraction += (fraction - shownFraction) * (1f - (float) Math.exp(-10f * dt));

        int w = 140;
        int h = 32;
        Draw.panel(context, x, y, w, h);

        String title = mc.textRenderer.trimToWidth(name, w - 12);
        Draw.text(context, title, x + 6, y + 5, Draw.TEXT);

        String info = String.format(Locale.ROOT, "%.1f / %.1f", health, maxHealth);
        if (showDistance.get() && distance >= 0f) {
            info += String.format(Locale.ROOT, "   %.1fm", distance);
        }
        Draw.text(context, info, x + 6, y + 15, Draw.TEXT_DIM);

        int barX = x + 6;
        int barY = y + 25;
        int barW = w - 12;
        context.fill(barX, barY, barX + barW, barY + 3, Draw.TRACK);
        int filled = Math.round(barW * Math.max(0f, Math.min(1f, shownFraction)));
        context.fill(barX, barY, barX + filled, barY + 3, Colors.health(fraction));

        width = w;
        height = h;
    }
}
