package dev.echovisuals.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Locale;

public class NumberSetting extends Setting {
    private double value;
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String name, double defaultValue, double min, double max, double step) {
        super(name);
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = defaultValue;
    }

    public double get() {
        return value;
    }

    public int i() {
        return (int) Math.round(value);
    }

    public float f() {
        return (float) value;
    }

    public double min() {
        return min;
    }

    public double max() {
        return max;
    }

    public void set(double v) {
        double snapped = min + Math.round((v - min) / step) * step;
        double clamped = Math.max(min, Math.min(max, snapped));
        value = Math.round(clamped * 10000.0) / 10000.0;
    }

    /** Position of the value between min and max, from 0 to 1. */
    public double progress() {
        return (value - min) / (max - min);
    }

    public String display() {
        if (step >= 1.0) {
            return Integer.toString(i());
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            set(element.getAsDouble());
        }
    }
}
