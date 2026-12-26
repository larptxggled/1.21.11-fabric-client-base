package dev.clientbase;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.clientbase.module.Module;
import dev.clientbase.module.ModuleManager;
import dev.clientbase.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Saves every module (on/off, keybind, settings) to .minecraft/config/clientbase.json. */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(ClientBase.ID + ".json");

	private Config() {
	}

	public static void save() {
		JsonObject root = new JsonObject();
		for (Module module : ModuleManager.all()) {
			JsonObject settings = new JsonObject();
			for (Setting<?> setting : module.settings()) {
				settings.add(setting.name(), setting.toJson());
			}

			JsonObject json = new JsonObject();
			json.addProperty("enabled", module.isEnabled());
			json.addProperty("key", module.key());
			json.add("settings", settings);
			root.add(module.name(), json);
		}

		try {
			// Write to a second file first: a crash while saving can't destroy the old config.
			Path temp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
			Files.writeString(temp, GSON.toJson(root));
			Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			ClientBase.LOGGER.error("Could not save {}", FILE, e);
		}
	}

	public static void load() {
		if (!Files.exists(FILE)) return;

		JsonObject root;
		try {
			root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
		} catch (IOException | RuntimeException e) {
			ClientBase.LOGGER.error("Could not read {}, using the defaults", FILE, e);
			return;
		}

		for (Module module : ModuleManager.all()) {
			if (!root.has(module.name())) continue;
			try {
				load(module, root.getAsJsonObject(module.name()));
			} catch (RuntimeException e) {
				ClientBase.LOGGER.warn("Ignoring a broken config entry for {}", module.name(), e);
			}
		}
	}

	private static void load(Module module, JsonObject json) {
		JsonObject settings = json.getAsJsonObject("settings");
		for (Setting<?> setting : module.settings()) {
			// Settings added after the config was saved are missing there and keep their default.
			if (settings.has(setting.name())) setting.fromJson(settings.get(setting.name()));
		}
		module.setKey(json.get("key").getAsInt());
		module.setEnabled(json.get("enabled").getAsBoolean());
	}
}
