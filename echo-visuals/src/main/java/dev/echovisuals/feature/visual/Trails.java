package dev.echovisuals.feature.visual;

import dev.echovisuals.feature.Category;
import dev.echovisuals.feature.Feature;
import dev.echovisuals.setting.BoolSetting;
import dev.echovisuals.setting.ModeSetting;
import dev.echovisuals.setting.NumberSetting;
import dev.echovisuals.util.ParticleStyle;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.ParticleEffect;

import java.util.concurrent.ThreadLocalRandom;

/** Leaves a trail of particles behind you while you move. */
public class Trails extends Feature {
    private final ModeSetting particle = add(new ModeSetting("Particle", "Magic", ParticleStyle.NAMES));
    private final NumberSetting amount = add(new NumberSetting("Amount", 2, 1, 6, 1));
    private final BoolSetting groundOnly = add(new BoolSetting("Ground only", false));

    public Trails() {
        super("Trails", "Particle trail behind you", Category.VISUALS);
    }

    @Override
    public void tick(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null) {
            return;
        }
        if (groundOnly.get() && !player.isOnGround()) {
            return;
        }
        if (player.getVelocity().horizontalLengthSquared() < 0.002) {
            return;
        }

        ParticleEffect effect = ParticleStyle.of(particle.get());
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < amount.i(); i++) {
            mc.world.addParticle(effect,
                    player.getX() + (random.nextDouble() - 0.5) * 0.4,
                    player.getY() + 0.05 + random.nextDouble() * 0.1,
                    player.getZ() + (random.nextDouble() - 0.5) * 0.4,
                    (random.nextDouble() - 0.5) * 0.02, 0.02, (random.nextDouble() - 0.5) * 0.02);
        }
    }
}
