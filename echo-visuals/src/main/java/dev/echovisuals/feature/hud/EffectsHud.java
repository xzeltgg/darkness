package dev.echovisuals.feature.hud;

import dev.echovisuals.feature.HudFeature;
import dev.echovisuals.util.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EffectsHud extends HudFeature {
    private static final String[] ROMAN = {"", " II", " III", " IV", " V", " VI", " VII", " VIII", " IX", " X"};

    private record Row(String name, String time, int color) {
    }

    public EffectsHud() {
        super("Effects HUD", "Active potion effects with timers", 6, 0);
    }

    @Override
    protected void defaultPosition(int screenWidth, int screenHeight) {
        x = 6;
        y = screenHeight / 2 - 20;
    }

    @Override
    protected void draw(DrawContext context, MinecraftClient mc, boolean preview) {
        List<Row> rows = new ArrayList<>();
        if (preview) {
            rows.add(new Row("Speed II", "1:24", 0xFF8CFFB0));
            rows.add(new Row("Strength", "0:48", 0xFF8CFFB0));
            rows.add(new Row("Slowness", "0:10", 0xFFFF7A7A));
        } else if (mc.player != null) {
            for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
                var type = effect.getEffectType().value();
                String name = type.getName().getString() + level(effect.getAmplifier());
                String time = effect.isInfinite() ? "inf" : time(effect.getDuration());
                rows.add(new Row(name, time, colorFor(type.getCategory())));
            }
        }

        if (rows.isEmpty()) {
            width = 0;
            height = 0;
            return;
        }

        int nameWidth = 0;
        int timeWidth = 0;
        for (Row row : rows) {
            nameWidth = Math.max(nameWidth, Draw.width(row.name()));
            timeWidth = Math.max(timeWidth, Draw.width(row.time()));
        }

        int w = 10 + nameWidth + 12 + timeWidth;
        int h = 6 + rows.size() * 11;
        Draw.panel(context, x, y, w, h);
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int ry = y + 4 + i * 11;
            Draw.text(context, row.name(), x + 5, ry, row.color());
            Draw.text(context, row.time(), x + w - 5 - Draw.width(row.time()), ry, Draw.TEXT_DIM);
        }
        width = w;
        height = h;
    }

    private static int colorFor(StatusEffectCategory category) {
        return switch (category) {
            case BENEFICIAL -> 0xFF8CFFB0;
            case HARMFUL -> 0xFFFF7A7A;
            default -> 0xFFE0E0E0;
        };
    }

    private static String level(int amplifier) {
        if (amplifier <= 0) {
            return "";
        }
        return amplifier < ROMAN.length ? ROMAN[amplifier] : " " + (amplifier + 1);
    }

    private static String time(int ticks) {
        int seconds = Math.max(0, ticks / 20);
        return (seconds / 60) + ":" + String.format(Locale.ROOT, "%02d", seconds % 60);
    }
}
