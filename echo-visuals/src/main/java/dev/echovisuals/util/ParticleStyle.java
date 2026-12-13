package dev.echovisuals.util;

import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** The particle looks that effect features can choose from. */
public final class ParticleStyle {
    public static final String[] NAMES = {
            "Stars", "Snow", "Hearts", "Souls", "Clouds",
            "Magic", "Sparks", "Flames", "Crit", "Joy"
    };

    private ParticleStyle() {
    }

    public static ParticleEffect of(String name) {
        return switch (name) {
            case "Snow" -> ParticleTypes.SNOWFLAKE;
            case "Hearts" -> ParticleTypes.HEART;
            case "Souls" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "Clouds" -> ParticleTypes.CLOUD;
            case "Magic" -> ParticleTypes.WITCH;
            case "Sparks" -> ParticleTypes.ELECTRIC_SPARK;
            case "Flames" -> ParticleTypes.FLAME;
            case "Crit" -> ParticleTypes.CRIT;
            case "Joy" -> ParticleTypes.HAPPY_VILLAGER;
            default -> ParticleTypes.END_ROD;
        };
    }
}
