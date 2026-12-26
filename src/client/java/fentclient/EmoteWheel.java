package fentclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class EmoteWheel extends Screen {
	private static final int RADIUS = 34;
	private static final int DISTANCE = 72;

	public EmoteWheel() {
		super(Component.literal("Emotes"));
	}

	private int cx(int i) { return width / 2 + new int[] {0, DISTANCE, 0, -DISTANCE}[i]; }

	private int cy(int i) { return height / 2 + new int[] {-DISTANCE, 0, DISTANCE, 0}[i]; }

	private boolean inside(int i, double x, double y) {
		double dx = x - cx(i);
		double dy = y - cy(i);
		return dx * dx + dy * dy <= RADIUS * RADIUS;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		for (Emotes.Emote e : Emotes.Emote.values()) {
			int i = e.ordinal();
			boolean hover = inside(i, mouseX, mouseY);
			int color = hover ? 0xFF222222 : 0xF0FFFFFF;
			for (int dy = -RADIUS; dy <= RADIUS; dy++) {
				int half = (int) Math.sqrt(RADIUS * RADIUS - dy * dy);
				g.fill(cx(i) - half, cy(i) + dy, cx(i) + half, cy(i) + dy + 1, color);
			}
			g.text(font, e.label, cx(i) - font.width(e.label) / 2, cy(i) - 4, hover ? 0xFFFFFFFF : 0xFF111111, false);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		for (Emotes.Emote e : Emotes.Emote.values()) {
			if (event.button() == 0 && inside(e.ordinal(), event.x(), event.y())) {
				onClose();
				Emotes.play(e);
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean isPauseScreen() { return false; }
}
