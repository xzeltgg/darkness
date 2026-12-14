package dev.echovisuals.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.echovisuals.feature.Feature;
import dev.echovisuals.feature.Features;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class BindManager {
    private static final Map<String, Integer> BINDS = new HashMap<>();
    private static final Map<String, Boolean> DOWN = new HashMap<>();

    private BindManager() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("echovisuals-binds.json");
    }

    public static int get(String name) {
        return BINDS.getOrDefault(name, -1);
    }

    public static void set(String name, int key) {
        if (key < 0) BINDS.remove(name);
        else BINDS.put(name, key);
        save();
    }

    public static String keyName(int key) {
        try {
            return InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
        } catch (Exception e) {
            return "Key " + key;
        }
    }

    public static void load() {
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            JsonObject o = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
            BINDS.clear();
            for (Map.Entry<String, JsonElement> e : o.entrySet()) {
                BINDS.put(e.getKey(), e.getValue().getAsInt());
            }
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        try {
            JsonObject o = new JsonObject();
            BINDS.forEach(o::addProperty);
            Files.writeString(file(), o.toString());
        } catch (Exception ignored) {
        }
    }

    public static void tick(MinecraftClient mc) {
        if (mc.currentScreen != null) return;
        long win = mc.getWindow().getHandle();
        for (Feature f : Features.all()) {
            int key = get(f.name);
            if (key < 0) continue;
            boolean down = GLFW.glfwGetKey(win, key) == GLFW.GLFW_PRESS;
            boolean was = DOWN.getOrDefault(f.name, false);
            if (down && !was) f.toggle();
            DOWN.put(f.name, down);
        }
    }
}
