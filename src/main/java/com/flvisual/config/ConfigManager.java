package com.flvisual.config;

import com.flvisual.modules.Module;
import com.flvisual.modules.ModuleManager;
import com.flvisual.settings.Setting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("flvisual.json");

    private ConfigManager() {}

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.all()) {
            JsonObject mo = new JsonObject();
            mo.addProperty("enabled", m.isEnabled());
            JsonObject so = new JsonObject();
            for (Setting<?> s : m.settings) so.add(s.name, s.toJson());
            mo.add("settings", so);
            root.add(m.name, mo);
        }
        try {
            Files.writeString(FILE, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[FL Visual] Не удалось сохранить конфиг: " + e.getMessage());
        }
    }

    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Module m : ModuleManager.all()) {
                if (!root.has(m.name)) continue;
                JsonObject mo = root.getAsJsonObject(m.name);
                if (mo.has("enabled")) m.setEnabled(mo.get("enabled").getAsBoolean());
                if (!mo.has("settings")) continue;
                JsonObject so = mo.getAsJsonObject("settings");
                for (Setting<?> s : m.settings) {
                    if (!so.has(s.name)) continue;
                    try { s.fromJson(so.get(s.name)); } catch (RuntimeException ignored) { }
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[FL Visual] Конфиг повреждён, используются значения по умолчанию: " + e.getMessage());
        }
    }
}
