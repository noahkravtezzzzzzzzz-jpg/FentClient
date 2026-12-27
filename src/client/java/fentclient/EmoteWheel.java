package fentclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** A ring split into slices. The middle stops the emote. */
public class EmoteWheel extends Screen {
	private static final int OUTER = 104;
	private static final int INNER = 40;

	public EmoteWheel() {
		super(Component.literal("Emotes"));
	}

	private static int slices() { return Emotes.Emote.values().length - 1; }

	/** Slice under the point, -1 for the middle, -2 for outside. */
	private int slice(double x, double y) {
		double dx = x - width / 2.0, dy = y - height / 2.0;
		double d = Math.sqrt(dx * dx + dy * dy);
		if (d < INNER) return -1;
		if (d > OUTER + 6) return -2;
		double turn = (Math.atan2(dx, -dy) / (2 * Math.PI) + 1 + 0.5 / slices()) % 1;
		return (int) (turn * slices()) % slices();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		int cx = width / 2, cy = height / 2;
		int hover = slice(mouseX, mouseY);
		int max = OUTER + 6;
		for (int y = -max; y < max; y += 2) {
			int runStart = 0, runColor = 0;
			for (int x = -max; x <= max; x += 2) {
				int color = x == max ? 0 : colorAt(x + 1, y + 1, hover);
				if (color != runColor) {
					if (runColor != 0) g.fill(cx + runStart, cy + y, cx + x, cy + y + 2, runColor);
					runStart = x;
					runColor = color;
				}
			}
		}
		for (int i = 0; i < slices(); i++) {
			String label = Emotes.Emote.values()[i + 1].label;
			double a = 2 * Math.PI * i / slices();
			int lx = cx + (int) (Math.sin(a) * 73), ly = cy - (int) (Math.cos(a) * 73);
			g.text(font, label, lx - font.width(label) / 2, ly - 4, 0xFFFFFFFF, true);
		}
		String middle = hover >= 0 ? Emotes.Emote.values()[hover + 1].label : "STOP";
		g.text(font, "EMOTES", cx - font.width("EMOTES") / 2, cy - 12, 0xFF8FD8FF, true);
		g.text(font, middle, cx - font.width(middle) / 2, cy + 2, 0xFFFFFFFF, true);
	}

	private int colorAt(int x, int y, int hover) {
		double d = Math.sqrt(x * x + y * y);
		if (d < INNER - 4) return hover == -1 ? 0xF03A3F66 : 0xE0141830;
		if (d < INNER || d > OUTER + 6) return 0;
		double turn = (Math.atan2(x, -y) / (2 * Math.PI) + 1 + 0.5 / slices()) % 1;
		int i = (int) (turn * slices()) % slices();
		if (Math.abs(turn * slices() - Math.round(turn * slices())) * 2 * Math.PI * d / slices() < 2) return 0; // gap
		if (d > OUTER) return i == hover ? 0xFFFFE14D : 0; // highlight edge
		return i == hover ? 0xF02E9BFF : (d > OUTER - 8 ? 0xE03B4A8C : 0xD0202850);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int i = slice(event.x(), event.y());
		if (event.button() == 0 && i >= -1) {
			onClose();
			Emotes.play(Emotes.Emote.values()[i + 1]);
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean isPauseScreen() { return false; }
}
