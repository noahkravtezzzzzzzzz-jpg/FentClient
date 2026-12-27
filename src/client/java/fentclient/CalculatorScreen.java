package fentclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public class CalculatorScreen extends PanelScreen {
	private String item = "", buy = "", sell = "", stacks = "1", extra = "0";
	private int stackSize = 64;

	public CalculatorScreen(Screen parent) {
		super(parent, "Item Value Calculator");
	}

	@Override
	protected void init() {
		super.init();
		field(110, 28, 120, "Saved item name", item).setResponder(v -> item = v);
		button(236, 28, 56, "Load", () -> {
			Prices.Entry e = Prices.find(item);
			if (e != null) {
				sell = Prices.format(e.price());
				rebuildWidgets();
			}
		});
		field(110, 48, 120, "e.g. 2.5k", sell).setResponder(v -> sell = v);
		field(110, 68, 120, "optional", buy).setResponder(v -> buy = v);
		field(110, 88, 120, "0", stacks).setResponder(v -> stacks = v);
		field(110, 108, 120, "0", extra).setResponder(v -> extra = v);
		button(110, 128, 120, "Stack size: " + stackSize, () -> {
			stackSize = stackSize == 64 ? 16 : stackSize == 16 ? 1 : 64;
			rebuildWidgets();
		});
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor g, int x, int y) {
		String[] labels = {"Item", "Sell price each", "Buy price each", "Full stacks", "Extra items"};
		for (int i = 0; i < labels.length; i++) g.text(font, labels[i], x + 12, y + 32 + i * 20, 0xFF26263A, false);

		double price = Prices.parse(sell), cost = Prices.parse(buy);
		double count = whole(stacks) * stackSize + whole(extra);
		Draw.round(g, x + 8, y + 152, W - 16, 70, 8, 0xC0FFFFFF);
		g.text(font, "Items: " + Prices.format(count), x + 16, y + 158, 0xFF26263A, false);
		if (price < 0) {
			g.text(font, "Enter a sell price to see the value.", x + 16, y + 172, 0xFF6A6A80, false);
			return;
		}
		g.text(font, "Total value: " + Prices.format(price * count), x + 16, y + 170, 0xFF5A49D6, false);
		g.text(font, "Per stack: " + Prices.format(price * stackSize), x + 16, y + 182, 0xFF26263A, false);
		if (cost >= 0) {
			double profit = (price - cost) * count;
			g.text(font, "Total cost: " + Prices.format(cost * count), x + 16, y + 194, 0xFF26263A, false);
			g.text(font, (profit >= 0 ? "Profit: " : "Loss: ") + Prices.format(Math.abs(profit)), x + 16, y + 206,
					profit >= 0 ? 0xFF1E9E55 : 0xFFD33A45, false);
		}
	}

	private static double whole(String text) {
		double v = Prices.parse(text);
		return v < 0 ? 0 : Math.floor(v);
	}
}
