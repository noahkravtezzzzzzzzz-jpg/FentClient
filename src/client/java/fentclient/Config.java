package fentclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
	public enum Look { OFF, SHEEP, ALIEN, BIG_GUY, SKELETON }
	public enum Outfit { NONE, HOODIE, SUIT, OVERALLS }
	public enum Hat { NONE, TOP_HAT, CAP, CROWN }
	public enum Glasses { NONE, SHADES, ROUND }
	public enum Sky { NORMAL, SUNSET, PINK, GALAXY, BLOOD, MINT }
	public enum Cross { NORMAL, DOT, PLUS, CIRCLE, DIAMOND }
	public enum HudStyle { WHITE, DARK, PINK }

	public enum TextFont { DEFAULT, BOLD, ITALIC, THIN }
	public enum Animation { RISE, POP, STILL }

	/** Index 0 means "keep the character's own color". */
	public static final String[] COLOR_NAMES = {"Default", "White", "Black", "Red", "Orange", "Yellow", "Green", "Cyan", "Blue", "Purple", "Pink", "Brown"};
	public static final int[] COLORS = {0, 0xF4F4F4, 0x25252C, 0xE0393E, 0xF28C28, 0xF5D33B, 0x4CB944, 0x35D0E0, 0x3566E0, 0x8E4FD1, 0xF27FB2, 0x8A5A38};

	public boolean coords = true;
	public boolean fps = true;
	public boolean armor = true;
	public boolean totems = true;
	public HudStyle hudStyle = HudStyle.WHITE;
	// position of each HUD box: fps, coords, totems, armor
	public int[] hudX = {6, 6, 6, 6, 150, 150};
	public int[] hudY = {6, 24, 42, 60, 6, 28};

	public boolean cps = false;
	public boolean cpsLeft = true;
	public boolean cpsRight = true;
	public boolean cpsBack = true;
	public int cpsBackColor = 0;
	public int cpsTextColor = 0;
	public TextFont cpsFont = TextFont.DEFAULT;

	public boolean keystrokes = false;
	public boolean keyMouse = true;
	public boolean keyBack = true;
	public int keyBackColor = 0;
	public int keyPressedColor = 0;
	public int keyTextColor = 0;
	public int keySize = 22;
	public int keyGap = 2;
	public TextFont keyFont = TextFont.DEFAULT;

	public boolean fullbright = false;
	public int brightness = 8;

	public boolean damageNumbers = false;
	public int damageColor = 3;
	public int damageSize = 2;
	public int damageDuration = 2;
	public Animation damageAnimation = Animation.RISE;

	public Look look = Look.SHEEP;
	public Outfit outfit = Outfit.HOODIE;
	public Hat hat = Hat.NONE;
	public Glasses glasses = Glasses.NONE;
	public boolean chain = false;
	public int bodyColor = 0;
	public int outfitColor = 8;
	public int accentColor = 0;

	public Sky sky = Sky.NORMAL;
	public int trailColor = 0;
	public boolean hitParticles = true;
	public int hitColor = 5;

	public Cross crosshair = Cross.NORMAL;
	public int crossColor = 1;
	public int crossSize = 4;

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
			instance.repair();
		}
		return instance;
	}

	private void repair() {
		if (look == null) look = Look.OFF;
		if (outfit == null) outfit = Outfit.NONE;
		if (hat == null) hat = Hat.NONE;
		if (glasses == null) glasses = Glasses.NONE;
		if (sky == null) sky = Sky.NORMAL;
		if (crosshair == null) crosshair = Cross.NORMAL;
		if (hudStyle == null) hudStyle = HudStyle.WHITE;
		// keeps positions saved by 2.0, which had four boxes
		hudX = grow(hudX, new int[] {6, 6, 6, 6, 150, 150});
		hudY = grow(hudY, new int[] {6, 24, 42, 60, 6, 28});
		if (cpsFont == null) cpsFont = TextFont.DEFAULT;
		if (keyFont == null) keyFont = TextFont.DEFAULT;
		if (damageAnimation == null) damageAnimation = Animation.RISE;
	}

	private static int[] grow(int[] saved, int[] defaults) {
		if (saved != null) System.arraycopy(saved, 0, defaults, 0, Math.min(saved.length, defaults.length));
		return defaults;
	}

	/** The chosen color, or the fallback when "Default" is picked. */
	public static int color(int index, int fallback) {
		return index > 0 && index < COLORS.length ? COLORS[index] : fallback;
	}

	public static void save() {
		try {
			Files.writeString(FILE, GSON.toJson(get()));
		} catch (IOException e) {
			System.err.println("[FentClient] Could not save settings: " + e);
		}
	}
}
