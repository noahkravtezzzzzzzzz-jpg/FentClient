package fentclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** The CPS counter and keystrokes boxes. Both return {x, y, width, height}. */
public class ModuleHud {
	private static int solid(int index, int fallback, int alpha) {
		return alpha << 24 | Config.color(index, fallback);
	}

	public static int[] cps(GuiGraphicsExtractor g) {
		Config c = Config.get();
		int x = c.hudX[4], y = c.hudY[4];
		if (!c.cps) return new int[] {x, y, 0, 0};
		String value = "";
		if (c.cpsLeft) value += "LMB " + Clicks.left();
		if (c.cpsLeft && c.cpsRight) value += "  |  ";
		if (c.cpsRight) value += "RMB " + Clicks.right();
		if (value.isEmpty()) return new int[] {x, y, 0, 0};

		Minecraft mc = Minecraft.getInstance();
		Component text = Modules.text(value, c.cpsFont);
		int width = mc.font.width(text) + 14, height = 16;
		if (c.cpsBack) Draw.round(g, x, y, width, height, 7, solid(c.cpsBackColor, 0xFFFFFF, 0xD0));
		g.text(mc.font, text, x + 7, y + 4, solid(c.cpsTextColor, 0x1B1B28, 0xFF), false);
		return new int[] {x, y, width, height};
	}

	public static int[] keys(GuiGraphicsExtractor g) {
		Config c = Config.get();
		int x = c.hudX[5], y = c.hudY[5];
		if (!c.keystrokes) return new int[] {x, y, 0, 0};
		Options o = Minecraft.getInstance().options;
		int s = c.keySize, gap = c.keyGap;
		int width = s * 3 + gap * 2;

		key(g, x + s + gap, y, s, s, "W", o.keyUp.isDown());
		int row = y + s + gap;
		key(g, x, row, s, s, "A", o.keyLeft.isDown());
		key(g, x + s + gap, row, s, s, "S", o.keyDown.isDown());
		key(g, x + (s + gap) * 2, row, s, s, "D", o.keyRight.isDown());
		row += s + gap;
		int low = s * 3 / 4;
		if (c.keyMouse) {
			int half = (width - gap) / 2;
			key(g, x, row, half, low, "LMB", o.keyAttack.isDown());
			key(g, x + half + gap, row, width - half - gap, low, "RMB", o.keyUse.isDown());
			row += low + gap;
		}
		key(g, x, row, width, low, "SPACE", o.keyJump.isDown());
		row += low + gap;
		int half = (width - gap) / 2;
		key(g, x, row, half, low, "SHIFT", o.keyShift.isDown());
		key(g, x + half + gap, row, width - half - gap, low, "CTRL", o.keySprint.isDown());
		return new int[] {x, y, width, row + low - y};
	}

	private static void key(GuiGraphicsExtractor g, int x, int y, int w, int h, String label, boolean down) {
		Config c = Config.get();
		if (down) {
			Draw.round(g, x, y, w, h, 5, solid(c.keyPressedColor, 0x6C5CE7, 0xF0));
		} else if (c.keyBack) {
			Draw.round(g, x, y, w, h, 5, solid(c.keyBackColor, 0xFFFFFF, 0xC0));
		}
		Minecraft mc = Minecraft.getInstance();
		Component text = Modules.text(label, c.keyFont);
		int color = down ? 0xFFFFFFFF : solid(c.keyTextColor, c.keyBack ? 0x1B1B28 : 0xFFFFFF, 0xFF);
		g.text(mc.font, text, x + (w - mc.font.width(text)) / 2 + 1, y + (h - 8) / 2, color, false);
	}
}
