package dev.echovisuals.feature.visual;

import dev.echovisuals.feature.Category;
import dev.echovisuals.feature.Feature;
import dev.echovisuals.setting.ModeSetting;
import dev.echovisuals.setting.NumberSetting;
import dev.echovisuals.util.ParticleStyle;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.ParticleEffect;

import java.util.concurrent.ThreadLocalRandom;

/** Drifting ambient particles around you, like snow or floating stars. */
public class WorldParticles extends Feature {
    private final ModeSetting particle = add(new ModeSetting("Particle", "Snow", ParticleStyle.NAMES));
    private final NumberSetting amount = add(new NumberSetting("Amount", 4, 1, 16, 1));
    private final NumberSetting radius = add(new NumberSetting("Radius", 12, 4, 24, 1));

    public WorldParticles() {
        super("World Particles", "Ambient particles around you", Category.VISUALS);
    }

    @Override
    public void tick(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null) {
            return;
        }

        ParticleEffect effect = ParticleStyle.of(particle.get());
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double r = radius.get();
        for (int i = 0; i < amount.i(); i++) {
            double px = player.getX() + (random.nextDouble() * 2.0 - 1.0) * r;
            double py = player.getY() + random.nextDouble() * 8.0 - 1.0;
            double pz = player.getZ() + (random.nextDouble() * 2.0 - 1.0) * r;
            mc.world.addParticle(effect, px, py, pz,
                    (random.nextDouble() - 0.5) * 0.02, -0.02, (random.nextDouble() - 0.5) * 0.02);
        }
    }
}
