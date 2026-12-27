package fentclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

public class PriceScreen extends PanelScreen {
	private static final int LIST_Y = 48;
	private static final int ROWS = 7;

	private String search = "", name = "", price = "", message = "";
	private Prices.Entry selected, compare;
	private EditBox nameBox, priceBox;
	private int scroll;

	public PriceScreen(Screen parent) {
		super(parent, "Shop Price Tracker");
	}

	@Override
	protected void init() {
		super.init();
		field(8, 26, W - 16, "Search items", search).setResponder(v -> { search = v; scroll = 0; });
		nameBox = field(8, 186, 130, "Item name", name);
		nameBox.setResponder(v -> name = v);
		priceBox = field(142, 186, 70, "Price", price);
		priceBox.setResponder(v -> price = v);
		button(216, 186, 36, "Save", this::saveEntry);
		button(256, 186, 36, "Del", () -> {
			if (selected == null) return;
			Prices.remove(selected);
			selected = null;
			compare = null;
			nameBox.setValue("");
			priceBox.setValue("");
		});
	}

	private void saveEntry() {
		double value = Prices.parse(price);
		if (name.isBlank() || value < 0) {
			message = "Enter a name and a price like 1500 or 2.5k";
			return;
		}
		Prices.put(name, value);
		selected = Prices.find(name);
		message = "Saved";
	}

	private List<Prices.Entry> shown() {
		List<Prices.Entry> list = new ArrayList<>();
		for (Prices.Entry e : Prices.all()) {
			if (e.name.toLowerCase().contains(search.toLowerCase().trim())) list.add(e);
		}
		list.sort((a, b) -> a.name.compareToIgnoreCase(b.name));
		return list;
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor g, int x, int y) {
		List<Prices.Entry> list = shown();
		scroll = Math.max(0, Math.min(scroll, list.size() - ROWS));
		if (list.isEmpty()) g.text(font, "No items yet. Add one below.", x + 14, y + LIST_Y + 5, 0xFF6A6A80, false);
		for (int i = 0; i < ROWS && i + scroll < list.size(); i++) {
			Prices.Entry e = list.get(i + scroll);
			int ry = y + LIST_Y + i * 18;
			Draw.round(g, x + 8, ry, W - 16, 16, 6, e == selected ? 0xFFE2DEFF : e == compare ? 0xFFFFEBC7 : 0xB0FFFFFF);
			g.text(font, font.plainSubstrByWidth(e.name, 140), x + 14, ry + 4, 0xFF26263A, false);
			g.text(font, Prices.format(e.price()), x + 164, ry + 4, 0xFF26263A, false);
			double change = e.change();
			String text = e.history.size() < 2 ? "new" : (change >= 0 ? "+" : "") + String.format("%.1f%%", change);
			int color = change > 0 ? 0xFF1E9E55 : change < 0 ? 0xFFD33A45 : 0xFF6A6A80;
			g.text(font, text, x + W - 14 - font.width(text), ry + 4, color, false);
		}

		String line = "Click to edit. Right click a second item to compare.";
		if (selected != null && compare != null && selected != compare) {
			double diff = selected.price() - compare.price();
			line = font.plainSubstrByWidth(selected.name, 90) + " is " + Prices.format(Math.abs(diff))
					+ (diff >= 0 ? " above " : " below ") + font.plainSubstrByWidth(compare.name, 90);
		} else if (selected != null) {
			double low = selected.history.stream().mapToDouble(Double::doubleValue).min().orElse(0);
			double high = selected.history.stream().mapToDouble(Double::doubleValue).max().orElse(0);
			line = "Lowest " + Prices.format(low) + "   Highest " + Prices.format(high);
		}
		g.text(font, line, x + 10, y + 175, 0xFF5A49D6, false);
		g.text(font, message, x + 10, y + 210, 0xFF6A6A80, false);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		List<Prices.Entry> list = shown();
		double mx = event.x() - left(), my = event.y() - top() - LIST_Y;
		if (mx >= 8 && mx < W - 8 && my >= 0 && my < ROWS * 18) {
			int i = (int) (my / 18) + scroll;
			if (i < list.size()) {
				Prices.Entry e = list.get(i);
				if (event.button() == 1) {
					compare = e;
				} else {
					selected = e;
					nameBox.setValue(e.name);
					priceBox.setValue(Prices.format(e.price()));
				}
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		scroll -= (int) Math.signum(scrollY);
		return true;
	}
}
