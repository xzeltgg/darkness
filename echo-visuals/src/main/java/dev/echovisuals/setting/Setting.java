package dev.echovisuals.setting;

import com.google.gson.JsonElement;

/** Base class for a single configurable value of a feature. */
public abstract class Setting {
    public final String name;

    protected Setting(String name) {
        this.name = name;
    }

    public abstract JsonElement toJson();

    public abstract void fromJson(JsonElement element);
}
