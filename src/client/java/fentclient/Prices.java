package fentclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

/** Prices you typed in yourself, saved between sessions. Nothing is read from the server. */
public class Prices {
	public static class Entry {
		public String name;
		public List<Double> history = new ArrayList<>();

		public double price() { return history.get(history.size() - 1); }

		/** Change from the price before, in percent. */
		public double change() {
			if (history.size() < 2) return 0;
			double before = history.get(history.size() - 2);
			return before == 0 ? 0 : (price() - before) / before * 100;
		}
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fentclient-prices.json");
	private static List<Entry> entries;

	public static List<Entry> all() {
		if (entries == null) {
			entries = new ArrayList<>();
			try {
				if (Files.exists(FILE)) {
					List<Entry> saved = GSON.fromJson(Files.readString(FILE), new TypeToken<List<Entry>>() {}.getType());
					if (saved != null) {
						saved.removeIf(e -> e == null || e.name == null || e.history == null || e.history.isEmpty());
						entries.addAll(saved);
					}
				}
			} catch (IOException | RuntimeException e) {
				System.err.println("[FentClient] Could not read prices: " + e);
				try {
					Files.copy(FILE, FILE.resolveSibling("fentclient-prices.broken.json"));
				} catch (IOException ignored) {
					// a backup already exists
				}
			}
		}
		return entries;
	}

	public static Entry find(String name) {
		for (Entry e : all()) {
			if (e.name.equalsIgnoreCase(name.trim())) return e;
		}
		return null;
	}

	/** Adds a new item, or records a new price for one that exists. */
	public static void put(String name, double price) {
		Entry e = find(name);
		if (e == null) {
			e = new Entry();
			e.name = name.trim();
			all().add(e);
		}
		if (e.history.isEmpty() || e.price() != price) e.history.add(price);
		while (e.history.size() > 20) e.history.remove(0);
		save();
	}

	public static void remove(Entry e) {
		all().remove(e);
		save();
	}

	private static void save() {
		try {
			Files.writeString(FILE, GSON.toJson(all()));
		} catch (IOException e) {
			System.err.println("[FentClient] Could not save prices: " + e);
		}
	}

	/** Reads "1500", "1.5k", "2m" or "3b". Returns -1 if it is not a price. */
	public static double parse(String text) {
		String t = text.trim().toLowerCase().replace(",", "").replace("$", "");
		if (t.isEmpty()) return -1;
		double times = 1;
		char last = t.charAt(t.length() - 1);
		if (last == 'k') times = 1e3;
		if (last == 'm') times = 1e6;
		if (last == 'b') times = 1e9;
		if (times != 1) t = t.substring(0, t.length() - 1);
		try {
			double value = Double.parseDouble(t) * times;
			return Double.isFinite(value) && value >= 0 ? value : -1;
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	public static String format(double value) {
		double a = Math.abs(value);
		if (a >= 1e9) return trim(value / 1e9) + "B";
		if (a >= 1e6) return trim(value / 1e6) + "M";
		if (a >= 1e3) return trim(value / 1e3) + "K";
		return trim(value);
	}

	private static String trim(double v) {
		return v == Math.rint(v) ? String.valueOf((long) v) : String.format("%.2f", v);
	}
}
