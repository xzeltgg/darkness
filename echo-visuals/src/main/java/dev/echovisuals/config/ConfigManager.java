package dev.echovisuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dev.echovisuals.EchoVisualsClient;
import dev.echovisuals.feature.Feature;
import dev.echovisuals.feature.Features;
import dev.echovisuals.setting.Setting;
import dev.echovisuals.util.Theme;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saves and loads feature states, settings, HUD positions and the theme as JSON. */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigManager() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("echovisuals.json");
    }

    public static void load() {
        Path path = file();
        if (!Files.exists(path)) {
            return;
        }

        try (Reader reader = Files.newBufferedReader(path)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root == null) {
                return;
            }

            if (root.has("theme")) {
                Theme.setIndex(root.get("theme").getAsInt());
            }

            JsonObject features = root.has("features") ? root.getAsJsonObject("features") : new JsonObject();
            for (Feature feature : Features.all()) {
                if (!features.has(feature.name)) {
                    continue;
                }
                JsonObject object = features.getAsJsonObject(feature.name);

                if (object.has("enabled")) {
                    feature.setEnabled(object.get("enabled").getAsBoolean());
                }
                if (object.has("settings")) {
                    JsonObject values = object.getAsJsonObject("settings");
                    for (Setting setting : feature.settings()) {
                        if (values.has(setting.name)) {
                            setting.fromJson(values.get(setting.name));
                        }
                    }
                }
                feature.readExtra(object);
            }
        } catch (Exception e) {
            EchoVisualsClient.LOGGER.warn("Could not read {}, using defaults", path, e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("theme", Theme.getIndex());

        JsonObject features = new JsonObject();
        for (Feature feature : Features.all()) {
            JsonObject object = new JsonObject();
            object.addProperty("enabled", feature.isEnabled());

            JsonObject values = new JsonObject();
            for (Setting setting : feature.settings()) {
                values.add(setting.name, setting.toJson());
            }
            object.add("settings", values);

            feature.writeExtra(object);
            features.add(feature.name, object);
        }
        root.add("features", features);

        Path path = file();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(root));
        } catch (IOException e) {
            EchoVisualsClient.LOGGER.warn("Could not save {}", path, e);
        }
    }
}
