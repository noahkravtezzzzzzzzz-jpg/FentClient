package fentclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditScreen extends Screen {
	private final Screen parent;
	private final int[][] bounds = new int[6][4];
	private int dragging = -1;
	private int grabX, grabY;

	public HudEditScreen(Screen parent) {
		super(Component.literal("Move HUD"));
		this.parent = parent;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		for (int i = 0; i < 4; i++) bounds[i] = Hud.box(g, i);
		bounds[4] = ModuleHud.cps(g);
		bounds[5] = ModuleHud.keys(g);
		String help = "Drag the boxes. Press Esc when done.";
		g.text(font, help, width / 2 - font.width(help) / 2, height / 2, 0xFFFFFFFF, true);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		for (int i = 0; i < 6; i++) {
			int[] b = bounds[i];
			if (event.x() >= b[0] && event.x() < b[0] + b[2] && event.y() >= b[1] && event.y() < b[1] + b[3]) {
				dragging = i;
				grabX = (int) event.x() - b[0];
				grabY = (int) event.y() - b[1];
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (dragging < 0) return super.mouseDragged(event, dx, dy);
		Config c = Config.get();
		c.hudX[dragging] = Math.max(0, Math.min(width - bounds[dragging][2], (int) event.x() - grabX));
		c.hudY[dragging] = Math.max(0, Math.min(height - bounds[dragging][3], (int) event.y() - grabY));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = -1;
		Config.save();
		return super.mouseReleased(event);
	}

	@Override
	public void onClose() {
		Config.save();
		minecraft.gui.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() { return false; }
}
