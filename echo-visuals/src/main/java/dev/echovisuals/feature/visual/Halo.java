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

/** A rotating ring of particles above your head (visible in third person and to other players on your screen). */
public class Halo extends Feature {
    private final ModeSetting particle = add(new ModeSetting("Particle", "Stars", ParticleStyle.NAMES));
    private final NumberSetting radius = add(new NumberSetting("Radius", 0.4, 0.2, 0.8, 0.05));
    private final BoolSetting firstPerson = add(new BoolSetting("In first person", false));

    public Halo() {
        super("Halo", "Glowing ring above your head", Category.VISUALS);
    }

    @Override
    public void tick(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null) {
            return;
        }
        if (!firstPerson.get() && mc.options.getPerspective().isFirstPerson()) {
            return;
        }

        ParticleEffect effect = ParticleStyle.of(particle.get());
        double phase = mc.world.getTime() * 0.35;
        double r = radius.get();
        double py = player.getY() + player.getHeight() + 0.25;
        for (int i = 0; i < 3; i++) {
            double angle = phase + Math.PI * 2.0 * i / 3.0;
            mc.world.addParticle(effect,
                    player.getX() + Math.cos(angle) * r, py, player.getZ() + Math.sin(angle) * r,
                    0.0, 0.0, 0.0);
        }
    }
}
