package fentclient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
	private static final int W = 220;
	private static final int ROW = 22;

	private record Row(String name, Supplier<String> value, Runnable click) {}

	private final Screen parent;
	private final List<Row> rows = new ArrayList<>();

	public SettingsScreen(Screen parent) {
		super(Component.literal("FentClient"));
		this.parent = parent;
		Config c = Config.get();
		toggle("Coordinates", () -> c.coords, () -> c.coords = !c.coords);
		toggle("FPS", () -> c.fps, () -> c.fps = !c.fps);
		toggle("Armor durability", () -> c.armor, () -> c.armor = !c.armor);
		toggle("Totem count", () -> c.totems, () -> c.totems = !c.totems);
		toggle("Hit particles", () -> c.hitParticles, () -> c.hitParticles = !c.hitParticles);
		rows.add(new Row("My player look", () -> c.look.name(),
				() -> c.look = Config.Look.values()[(c.look.ordinal() + 1) % Config.Look.values().length]));
	}

	private void toggle(String name, Supplier<Boolean> get, Runnable flip) {
		rows.add(new Row(name, () -> get.get() ? "ON" : "OFF", flip));
	}

	private int left() { return (width - W) / 2; }

	private int top() { return (height - (rows.size() * ROW + 28)) / 2; }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		int x = left();
		int y = top();
		g.fill(x, y, x + W, y + rows.size() * ROW + 28, 0xF5FFFFFF);
		g.text(font, "FentClient", x + 10, y + 9, 0xFF111111, false);
		y += 24;
		for (Row row : rows) {
			boolean hover = mouseX >= x && mouseX < x + W && mouseY >= y && mouseY < y + ROW;
			if (hover) g.fill(x + 4, y, x + W - 4, y + ROW, 0xFFEDEDF0);
			String value = row.value().get();
			g.text(font, row.name(), x + 10, y + 7, 0xFF222222, false);
			g.fill(x + W - 58, y + 3, x + W - 10, y + ROW - 3, value.equals("OFF") ? 0xFFCFCFD4 : 0xFF222222);
			g.text(font, value, x + W - 34 - font.width(value) / 2, y + 7, value.equals("OFF") ? 0xFF222222 : 0xFFFFFFFF, false);
			y += ROW;
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int x = left();
		int y = top() + 24;
		if (event.button() == 0 && event.x() >= x && event.x() < x + W) {
			for (Row row : rows) {
				if (event.y() >= y && event.y() < y + ROW) {
					row.click().run();
					Config.save();
					return true;
				}
				y += ROW;
			}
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
