package dev.echovisuals.feature.visual;

import dev.echovisuals.feature.AttackListener;
import dev.echovisuals.feature.Category;
import dev.echovisuals.feature.Feature;
import dev.echovisuals.setting.ModeSetting;
import dev.echovisuals.setting.NumberSetting;
import dev.echovisuals.util.ParticleStyle;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;

import java.util.concurrent.ThreadLocalRandom;

/** A burst of particles around the entity you hit. */
public class HitBurst extends Feature implements AttackListener {
    private final ModeSetting particle = add(new ModeSetting("Particle", "Crit", ParticleStyle.NAMES));
    private final NumberSetting amount = add(new NumberSetting("Amount", 20, 6, 80, 2));
    private final NumberSetting speed = add(new NumberSetting("Speed", 0.25, 0.05, 0.8, 0.01));

    public HitBurst() {
        super("Hit Burst", "Particle burst when you hit something", Category.VISUALS);
    }

    @Override
    public void onAttack(MinecraftClient mc, Entity target) {
        if (mc.world == null) {
            return;
        }

        ParticleEffect effect = ParticleStyle.of(particle.get());
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double cx = target.getX();
        double cy = target.getBodyY(0.5);
        double cz = target.getZ();
        double v = speed.get();

        for (int i = 0; i < amount.i(); i++) {
            double dx = random.nextGaussian();
            double dy = random.nextGaussian();
            double dz = random.nextGaussian();
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (length < 1.0E-4) {
                continue;
            }
            dx /= length;
            dy /= length;
            dz /= length;
            mc.world.addParticle(effect,
                    cx + dx * 0.3, cy + dy * 0.3, cz + dz * 0.3,
                    dx * v, dy * v, dz * v);
        }
    }
}
