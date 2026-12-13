package dev.echovisuals.feature;

import dev.echovisuals.feature.hud.ArmorHud;
import dev.echovisuals.feature.hud.CoordsHud;
import dev.echovisuals.feature.hud.EffectsHud;
import dev.echovisuals.feature.hud.TargetHud;
import dev.echovisuals.feature.hud.WatermarkHud;
import dev.echovisuals.feature.visual.Halo;
import dev.echovisuals.feature.visual.HitBurst;
import dev.echovisuals.feature.visual.HitSound;
import dev.echovisuals.feature.visual.JumpCircles;
import dev.echovisuals.feature.visual.TargetOutline;
import dev.echovisuals.feature.visual.Trails;
import dev.echovisuals.feature.visual.WorldParticles;
import dev.echovisuals.feature.visual.Zoom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Registry of all features. */
public final class Features {
    private static final List<Feature> ALL = new ArrayList<>();
    private static final List<HudFeature> HUDS = new ArrayList<>();
    private static final Map<Class<? extends Feature>, Feature> BY_CLASS = new HashMap<>();

    private Features() {
    }

    public static void init() {
        if (!ALL.isEmpty()) {
            return;
        }
        register(new WatermarkHud(), true);
        register(new ArmorHud(), true);
        register(new EffectsHud(), true);
        register(new TargetHud(), true);
        register(new CoordsHud(), false);

        register(new JumpCircles(), true);
        register(new HitBurst(), true);
        register(new HitSound(), false);
        register(new Trails(), false);
        register(new WorldParticles(), false);
        register(new Halo(), false);
        register(new TargetOutline(), false);
        register(new Zoom(), true);
    }

    private static void register(Feature feature, boolean enabledByDefault) {
        ALL.add(feature);
        BY_CLASS.put(feature.getClass(), feature);
        if (feature instanceof HudFeature hud) {
            HUDS.add(hud);
        }
        if (enabledByDefault) {
            feature.setEnabled(true);
        }
    }

    public static List<Feature> all() {
        return Collections.unmodifiableList(ALL);
    }

    public static List<HudFeature> huds() {
        return Collections.unmodifiableList(HUDS);
    }

    public static List<Feature> byCategory(Category category) {
        List<Feature> result = new ArrayList<>();
        for (Feature feature : ALL) {
            if (feature.category == category) {
                result.add(feature);
            }
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Feature> T get(Class<T> type) {
        return (T) BY_CLASS.get(type);
    }

    public static void tick(MinecraftClient mc) {
        for (Feature feature : ALL) {
            if (feature.isEnabled()) {
                feature.tick(mc);
            }
        }
    }

    public static void renderHud(DrawContext context, MinecraftClient mc) {
        for (HudFeature hud : HUDS) {
            if (hud.isEnabled()) {
                hud.render(context, mc, false);
            }
        }
    }

    public static void attack(MinecraftClient mc, Entity target) {
        for (Feature feature : ALL) {
            if (feature.isEnabled() && feature instanceof AttackListener listener) {
                listener.onAttack(mc, target);
            }
        }
    }
}
