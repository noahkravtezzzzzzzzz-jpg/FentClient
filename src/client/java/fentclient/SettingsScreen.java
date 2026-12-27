package fentclient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** White glass menu. Left click goes forward, right click goes back. */
public class SettingsScreen extends Screen {
	private static final int W = 330;
	private static final int H = 234;
	private static final int ROW = 18;
	private static final String[] TABS = {"HUD", "Character", "World", "Crosshair", "Visuals", "Donut SMP"};
	private static final int TAB = 52;
	private static int tab = 1;
	/** Name of the open module settings page, or null. */
	private String page;

	private interface Step { void go(int direction); }

	private record Row(String name, Supplier<String> value, IntSupplier swatch, Step step) {}

	private final Screen parent;
	private final List<Row> rows = new ArrayList<>();

	public SettingsScreen(Screen parent) {
		super(Component.literal("FentClient"));
		this.parent = parent;
		build();
	}

	private void build() {
		rows.clear();
		Config c = Config.get();
		if (page != null) {
			module(c);
		} else if (tab == 0) {
			toggle("FPS", () -> c.fps, () -> c.fps = !c.fps);
			toggle("Coordinates", () -> c.coords, () -> c.coords = !c.coords);
			toggle("Totem count", () -> c.totems, () -> c.totems = !c.totems);
			toggle("Armor durability", () -> c.armor, () -> c.armor = !c.armor);
			pick("Box style", () -> c.hudStyle.name(), d -> c.hudStyle = turn(c.hudStyle, d));
			toggle("CPS counter", () -> c.cps, () -> c.cps = !c.cps);
			open("CPS settings", "cps");
			toggle("Keystrokes", () -> c.keystrokes, () -> c.keystrokes = !c.keystrokes);
			open("Keystroke settings", "keys");
			rows.add(new Row("Move HUD boxes", () -> "OPEN", () -> -1, d -> minecraft.gui.setScreen(new HudEditScreen(this))));
		} else if (tab == 1) {
			rows.add(new Row("Choose character", () -> c.look.name().replace('_', ' '), () -> -1, d -> { page = "characters"; build(); }));
			pick("Outfit", () -> c.outfit.name(), d -> c.outfit = turn(c.outfit, d));
			pick("Hat", () -> c.hat.name(), d -> c.hat = turn(c.hat, d));
			pick("Glasses", () -> c.glasses.name(), d -> c.glasses = turn(c.glasses, d));
			toggle("Gold chain", () -> c.chain, () -> c.chain = !c.chain);
			color("Skin color", () -> c.bodyColor, d -> c.bodyColor = wrap(c.bodyColor + d));
			color("Outfit color", () -> c.outfitColor, d -> c.outfitColor = wrap(c.outfitColor + d));
			color("Shoes and details", () -> c.accentColor, d -> c.accentColor = wrap(c.accentColor + d));
		} else if (tab == 2) {
			pick("Sky", () -> c.sky.name(), d -> c.sky = turn(c.sky, d));
			color("Walking trail", () -> c.trailColor, d -> c.trailColor = wrap(c.trailColor + d));
			toggle("Hit effect", () -> c.hitParticles, () -> c.hitParticles = !c.hitParticles);
			color("Hit color", () -> c.hitColor, d -> c.hitColor = wrap(c.hitColor + d));
		} else if (tab == 4) {
			toggle("Fullbright", () -> c.fullbright, () -> c.fullbright = !c.fullbright);
			pick("Brightness", () -> c.brightness * 10 + "%", d -> c.brightness = 4 + Math.floorMod(c.brightness - 4 + d, 7));
		} else if (tab == 5) {
			rows.add(new Row("Shop price tracker", () -> "OPEN", () -> -1, d -> minecraft.gui.setScreen(new PriceScreen(this))));
			rows.add(new Row("Item value calculator", () -> "OPEN", () -> -1, d -> minecraft.gui.setScreen(new CalculatorScreen(this))));
		} else {
			pick("Style", () -> c.crosshair.name(), d -> c.crosshair = turn(c.crosshair, d));
			color("Color", () -> c.crossColor, d -> c.crossColor = wrap(c.crossColor + d));
			pick("Size", () -> String.valueOf(c.crossSize), d -> c.crossSize = 2 + Math.floorMod(c.crossSize - 2 + d, 7));
		}
	}

	private void open(String name, String target) {
		rows.add(new Row(name, () -> "OPEN", () -> -1, d -> { page = target; build(); }));
	}

	private void module(Config c) {
		rows.add(new Row("< Back", () -> "", () -> -1, d -> { page = null; build(); }));
		if (page.equals("cps")) {
			toggle("Left click (LMB)", () -> c.cpsLeft, () -> c.cpsLeft = !c.cpsLeft);
			toggle("Right click (RMB)", () -> c.cpsRight, () -> c.cpsRight = !c.cpsRight);
			toggle("Background", () -> c.cpsBack, () -> c.cpsBack = !c.cpsBack);
			color("Background color", () -> c.cpsBackColor, d -> c.cpsBackColor = wrap(c.cpsBackColor + d));
			color("Text color", () -> c.cpsTextColor, d -> c.cpsTextColor = wrap(c.cpsTextColor + d));
			pick("Font", () -> c.cpsFont.name(), d -> c.cpsFont = turn(c.cpsFont, d));
		} else if (page.equals("keys")) {
			toggle("Mouse buttons", () -> c.keyMouse, () -> c.keyMouse = !c.keyMouse);
			toggle("Background", () -> c.keyBack, () -> c.keyBack = !c.keyBack);
			color("Background color", () -> c.keyBackColor, d -> c.keyBackColor = wrap(c.keyBackColor + d));
			color("Pressed color", () -> c.keyPressedColor, d -> c.keyPressedColor = wrap(c.keyPressedColor + d));
			color("Text color", () -> c.keyTextColor, d -> c.keyTextColor = wrap(c.keyTextColor + d));
			pick("Key size", () -> String.valueOf(c.keySize), d -> c.keySize = 18 + Math.floorMod(c.keySize - 18 + 2 * d, 14));
			pick("Spacing", () -> String.valueOf(c.keyGap), d -> c.keyGap = Math.floorMod(c.keyGap + d, 7));
			pick("Font", () -> c.keyFont.name(), d -> c.keyFont = turn(c.keyFont, d));
		}
	}

	private static int wrap(int i) { return Math.floorMod(i, Config.COLORS.length); }

	private static <E extends Enum<E>> E turn(E value, int d) {
		E[] all = value.getDeclaringClass().getEnumConstants();
		return all[Math.floorMod(value.ordinal() + d, all.length)];
	}

	private void toggle(String name, Supplier<Boolean> get, Runnable flip) {
		rows.add(new Row(name, () -> get.get() ? "ON" : "OFF", () -> -1, d -> flip.run()));
	}

	private void pick(String name, Supplier<String> value, Step step) {
		rows.add(new Row(name, () -> value.get().replace('_', ' '), () -> -1, step));
	}

	private void color(String name, IntSupplier index, Step step) {
		rows.add(new Row(name, () -> Config.COLOR_NAMES[wrap(index.getAsInt())],
				() -> Config.color(index.getAsInt(), -1), step));
	}

	private int left() { return (width - W) / 2; }

	private int top() { return (height - H) / 2; }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		int x = left(), y = top();
		Draw.round(g, x - 1, y - 1, W + 2, H + 2, 13, 0x90FFFFFF);
		Draw.round(g, x, y, W, H, 12, 0xD8F7F8FC);
		g.text(font, "FentClient", x + 12, y + 10, 0xFF1B1B28, false);

		for (int i = 0; i < TABS.length; i++) {
			int tx = x + 9 + i * TAB;
			Draw.round(g, tx, y + 24, TAB - 2, 18, 8, i == tab ? 0xFF6C5CE7 : 0x80FFFFFF);
			g.text(font, TABS[i], tx + 25 - font.width(TABS[i]) / 2, y + 29, i == tab ? 0xFFFFFFFF : 0xFF33334A, false);
		}

        if ("characters".equals(page)) {
            Config.Look[] looks = Config.Look.values();
            int gx = x + 8, gy = y + 70, cw = (W - 22) / 3, ch = 22;
            for (int i = 0; i < looks.length; i++) {
                int col = i % 3, row = i / 3;
                int bx = gx + col * (cw + 3), by = gy + row * (ch + 3);
                if (mx >= bx && mx < bx + cw && my >= by && my < by + ch) {
                    Config.get().look = looks[i];
                    Config.save();
                    return true;
                }
            }
        }
		int ry = y + 48;
		for (Row row : rows) {
			boolean hover = mouseX >= x && mouseX < x + W && mouseY >= ry && mouseY < ry + ROW;
			Draw.round(g, x + 8, ry, W - 16, ROW - 2, 7, hover ? 0xFFFFFFFF : 0x90FFFFFF);
			g.text(font, row.name(), x + 16, ry + 4, 0xFF26263A, false);
			String value = row.value().get();
			boolean on = value.equals("ON"), off = value.equals("OFF");
			if (on || off) { // sliding switch
				Draw.round(g, x + W - 46, ry + 3, 28, 11, 6, on ? 0xFF6C5CE7 : 0xFFC9CAD6);
				Draw.round(g, on ? x + W - 29 : x + W - 45, ry + 4, 9, 9, 5, 0xFFFFFFFF);
			} else {
				g.text(font, value, x + W - 18 - font.width(value), ry + 4, 0xFF5A49D6, false);
				int swatch = row.swatch().getAsInt();
				if (swatch >= 0) Draw.round(g, x + W - 34 - font.width(value), ry + 3, 11, 11, 5, 0xFF000000 | swatch);
			}
			ry += ROW;
		}
        if ("characters".equals(page)) {
            Config.Look[] looks = Config.Look.values();
            int gx = x + 8, gy = y + 70, cw = (W - 22) / 3, ch = 22;
            for (int i = 0; i < looks.length; i++) {
                int col = i % 3, row = i / 3;
                int bx = gx + col * (cw + 3), by = gy + row * (ch + 3);
                boolean selected = Config.get().look == looks[i];
                boolean hover = mouseX >= bx && mouseX < bx + cw && mouseY >= by && mouseY < by + ch;
                Draw.round(g, bx, by, cw, ch, 6, selected ? 0xFF6C5CE7 : hover ? 0xFFFFFFFF : 0xAFFFFFFF);
                String label = looks[i].name().replace('_', ' ');
                g.text(font, label, bx + 6, by + 7, selected ? 0xFFFFFFFF : 0xFF26263A, false);
            }
        }
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int x = left(), y = top();
		double mx = event.x(), my = event.y();
		for (int i = 0; i < TABS.length; i++) {
			int tx = x + 9 + i * TAB;
			if (mx >= tx && mx < tx + TAB - 2 && my >= y + 24 && my < y + 42) {
				tab = i;
				page = null;
				build();
				return true;
			}
		}
		int ry = y + 48;
		for (Row row : rows) {
			if (mx >= x + 8 && mx < x + W - 8 && my >= ry && my < ry + ROW) {
				row.step().go(event.button() == 1 ? -1 : 1);
				Config.save();
				return true;
			}
			ry += ROW;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() { return false; }
}
