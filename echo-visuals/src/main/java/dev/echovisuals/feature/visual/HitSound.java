package dev.echovisuals.feature.visual;

import dev.echovisuals.feature.AttackListener;
import dev.echovisuals.feature.Category;
import dev.echovisuals.feature.Feature;
import dev.echovisuals.setting.ModeSetting;
import dev.echovisuals.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

/** Plays an extra sound when you hit something. */
public class HitSound extends Feature implements AttackListener {
    private final ModeSetting sound = add(new ModeSetting("Sound", "Orb",
            "Orb", "Ding", "Chime", "Level up", "Pickup"));
    private final NumberSetting volume = add(new NumberSetting("Volume", 0.6, 0.1, 1.0, 0.05));
    private final NumberSetting pitch = add(new NumberSetting("Pitch", 1.2, 0.5, 2.0, 0.05));

    public HitSound() {
        super("Hit Sound", "Extra sound when you hit something", Category.VISUALS);
    }

    @Override
    public void onAttack(MinecraftClient mc, Entity target) {
        SoundEvent event = switch (sound.get()) {
            case "Ding" -> SoundEvents.ENTITY_ARROW_HIT_PLAYER;
            case "Chime" -> SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME;
            case "Level up" -> SoundEvents.ENTITY_PLAYER_LEVELUP;
            case "Pickup" -> SoundEvents.ENTITY_ITEM_PICKUP;
            default -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
        };
        mc.getSoundManager().play(PositionedSoundInstance.master(event, pitch.f(), volume.f()));
    }
}
