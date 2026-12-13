package dev.echovisuals.feature;

import com.google.gson.JsonObject;
import dev.echovisuals.setting.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One toggleable part of the mod, shown as a row in the menu. */
public abstract class Feature {
    public final String name;
    public final String description;
    public final Category category;

    private boolean enabled;
    private final List<Setting> settings = new ArrayList<>();

    protected Feature(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected <T extends Setting> T add(T setting) {
        settings.add(setting);
        return setting;
    }

    public List<Setting> settings() {
        return Collections.unmodifiableList(settings);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean value) {
        if (value == enabled) {
            return;
        }
        enabled = value;
        if (value) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    /** Called every client tick while the feature is enabled and a world is loaded. */
    public void tick(MinecraftClient mc) {
    }

    /** Extra values to save next to the settings (for example the HUD position). */
    public void writeExtra(JsonObject object) {
    }

    public void readExtra(JsonObject object) {
    }
}
