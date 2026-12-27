package fentclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** A white glass window with text fields and buttons. */
public abstract class PanelScreen extends Screen {
	protected static final int W = 300;
	protected static final int H = 230;

	private record Btn(int x, int y, int w, String label, Runnable action) {}

	private final Screen parent;
	private final List<Btn> buttons = new ArrayList<>();
	private final List<EditBox> fields = new ArrayList<>();

	protected PanelScreen(Screen parent, String title) {
		super(Component.literal(title));
		this.parent = parent;
	}

	protected int left() { return (width - W) / 2; }

	protected int top() { return (height - H) / 2; }

	/** Positions are relative to the window. */
	protected EditBox field(int x, int y, int w, String hint, String value) {
		EditBox box = new EditBox(font, left() + x + 6, top() + y + 4, w - 10, 12, Component.literal(hint));
		box.setBordered(false);
		box.setTextColor(0xFF1B1B28);
		box.setTextShadow(false);
		box.setMaxLength(40);
		box.setValue(value);
		box.setHint(Component.literal(hint));
		fields.add(box);
		return addRenderableWidget(box);
	}

	protected void button(int x, int y, int w, String label, Runnable action) {
		buttons.add(new Btn(x, y, w, label, action));
	}

	@Override
	protected void init() {
		buttons.clear();
		fields.clear();
		button(W - 52, 6, 44, "Back", this::onClose);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		int x = left(), y = top();
		Draw.round(g, x - 1, y - 1, W + 2, H + 2, 13, 0x90FFFFFF);
		Draw.round(g, x, y, W, H, 12, 0xE8F7F8FC);
		g.text(font, getTitle(), x + 12, y + 10, 0xFF1B1B28, false);
		for (EditBox box : fields) {
			Draw.round(g, box.getX() - 6, box.getY() - 4, box.getWidth() + 10, 16, 6, 0xFFFFFFFF);
		}
		for (Btn b : buttons) {
			boolean hover = mouseX >= x + b.x && mouseX < x + b.x + b.w && mouseY >= y + b.y && mouseY < y + b.y + 16;
			Draw.round(g, x + b.x, y + b.y, b.w, 16, 7, hover ? 0xFF8677F0 : 0xFF6C5CE7);
			g.text(font, b.label, x + b.x + (b.w - font.width(b.label)) / 2, y + b.y + 4, 0xFFFFFFFF, false);
		}
		super.extractRenderState(g, mouseX, mouseY, delta);
		extractContents(g, x, y);
	}

	protected abstract void extractContents(GuiGraphicsExtractor g, int x, int y);

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		for (Btn b : buttons) {
			double mx = event.x() - left() - b.x, my = event.y() - top() - b.y;
			if (mx >= 0 && mx < b.w && my >= 0 && my < 16) {
				b.action.run();
				return true;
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
