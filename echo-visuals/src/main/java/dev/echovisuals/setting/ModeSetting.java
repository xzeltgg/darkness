package dev.echovisuals.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Arrays;

/** A setting that picks one of several named options. */
public class ModeSetting extends Setting {
    private final String[] options;
    private int index;

    public ModeSetting(String name, String defaultValue, String... options) {
        super(name);
        this.options = options;
        this.index = Math.max(0, Arrays.asList(options).indexOf(defaultValue));
    }

    public String get() {
        return options[index];
    }

    public boolean is(String option) {
        return get().equals(option);
    }

    public void cycle(int direction) {
        index = Math.floorMod(index + direction, options.length);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            int found = Arrays.asList(options).indexOf(element.getAsString());
            if (found >= 0) {
                index = found;
            }
        }
    }
}
