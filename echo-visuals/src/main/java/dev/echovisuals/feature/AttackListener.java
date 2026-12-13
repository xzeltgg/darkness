package dev.echovisuals.feature;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;

/** Implemented by features that react when the local player attacks an entity. */
public interface AttackListener {
    void onAttack(MinecraftClient mc, Entity target);
}
