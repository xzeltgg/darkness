package dev.echovisuals.feature.visual;

import dev.echovisuals.feature.Category;
import dev.echovisuals.feature.Feature;
import dev.echovisuals.setting.ModeSetting;
import dev.echovisuals.setting.NumberSetting;
import dev.echovisuals.util.ParticleStyle;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.ParticleEffect;

/** A ring of particles that expands from your feet when you jump. */
public class JumpCircles extends Feature {
    private final ModeSetting particle = add(new ModeSetting("Particle", "Stars", ParticleStyle.NAMES));
    private final NumberSetting count = add(new NumberSetting("Count", 24, 8, 64, 2));
    private final NumberSetting speed = add(new NumberSetting("Speed", 0.12, 0.03, 0.4, 0.01));

    private boolean wasOnGround = true;

    public JumpCircles() {
        super("Jump Circles", "Particle ring when you jump", Category.VISUALS);
    }

    @Override
    public void tick(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null) {
            return;
        }

        boolean onGround = player.isOnGround();
        if (wasOnGround && !onGround && player.getVelocity().y > 0.1) {
            spawnRing(mc, player);
        }
        wasOnGround = onGround;
    }

    private void spawnRing(MinecraftClient mc, ClientPlayerEntity player) {
        ParticleEffect effect = ParticleStyle.of(particle.get());
        int n = count.i();
        double v = speed.get();
        for (int i = 0; i < n; i++) {
            double angle = Math.PI * 2.0 * i / n;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);
            mc.world.addParticle(effect,
                    player.getX() + dx * 0.3, player.getY() + 0.05, player.getZ() + dz * 0.3,
                    dx * v, 0.0, dz * v);
        }
    }
}
