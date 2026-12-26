package fentclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
	public enum Look { OFF, SHEEP, ALIEN }

	public boolean coords = true;
	public boolean fps = true;
	public boolean armor = true;
	public boolean totems = true;
	public boolean hitParticles = true;
	public Look look = Look.SHEEP;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fentclient.json");
	private static Config instance;

	public static Config get() {
		if (instance == null) {
			try {
				instance = GSON.fromJson(Files.readString(FILE), Config.class);
			} catch (IOException | RuntimeException e) {
				// missing or broken file: use defaults
			}
			if (instance == null) instance = new Config();
			if (instance.look == null) instance.look = Look.OFF;
		}
		return instance;
	}

	public static void save() {
		try {
			Files.writeString(FILE, GSON.toJson(get()));
		} catch (IOException e) {
			System.err.println("[FentClient] Could not save settings: " + e);
		}
	}
}
