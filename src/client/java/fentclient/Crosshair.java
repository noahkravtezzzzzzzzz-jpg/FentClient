package fentclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class Crosshair {
	public static void render(GuiGraphicsExtractor g) {
		if (!Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
		Config c = Config.get();
		int x = g.guiWidth() / 2, y = g.guiHeight() / 2, s = c.crossSize;
		int color = 0xFF000000 | Config.color(c.crossColor, 0xFFFFFF);
		switch (c.crosshair) {
			case DOT -> Draw.round(g, x - s / 2, y - s / 2, s, s, s / 2, color);
			case PLUS -> {
				g.fill(x - s - 2, y, x - 2, y + 1, color);
				g.fill(x + 3, y, x + s + 3, y + 1, color);
				g.fill(x, y - s - 2, x + 1, y - 2, color);
				g.fill(x, y + 3, x + 1, y + s + 3, color);
			}
			case CIRCLE -> {
				for (int i = 0; i < 32; i++) {
					double a = i * Math.PI / 16;
					int px = x + (int) Math.round(Math.cos(a) * (s + 1)), py = y + (int) Math.round(Math.sin(a) * (s + 1));
					g.fill(px, py, px + 1, py + 1, color);
				}
				g.fill(x, y, x + 1, y + 1, color);
			}
			case DIAMOND -> {
				for (int i = 0; i <= s; i++) {
					g.fill(x - s + i, y - i, x - s + i + 1, y - i + 1, color);
					g.fill(x + s - i, y - i, x + s - i + 1, y - i + 1, color);
					g.fill(x - s + i, y + i, x - s + i + 1, y + i + 1, color);
					g.fill(x + s - i, y + i, x + s - i + 1, y + i + 1, color);
				}
			}
			default -> { }
		}
	}
}
