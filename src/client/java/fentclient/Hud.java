package fentclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class Hud {
	public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
		if (Minecraft.getInstance().player == null) return;
		Clicks.sample();
		for (int i = 0; i < 4; i++) box(g, i);
		ModuleHud.cps(g);
		ModuleHud.keys(g);
	}

	public static boolean enabled(int i) {
		Config c = Config.get();
		return i == 0 ? c.fps : i == 1 ? c.coords : i == 2 ? c.totems : c.armor;
	}

	private static List<String> lines(int i) {
		Minecraft mc = Minecraft.getInstance();
		List<String> lines = new ArrayList<>();
		if (mc.player == null) return lines;
		if (i == 0) {
			lines.add("FPS " + mc.getFps());
		} else if (i == 1) {
			lines.add(String.format("XYZ %d %d %d", mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ()));
		} else if (i == 2) {
			int count = 0;
			var inventory = mc.player.getInventory();
			for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
				ItemStack stack = inventory.getItem(slot);
				if (stack.is(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
			}
			lines.add("Totems " + count);
		} else {
			armor(lines, "Helmet", mc.player.getItemBySlot(EquipmentSlot.HEAD));
			armor(lines, "Chest", mc.player.getItemBySlot(EquipmentSlot.CHEST));
			armor(lines, "Legs", mc.player.getItemBySlot(EquipmentSlot.LEGS));
			armor(lines, "Boots", mc.player.getItemBySlot(EquipmentSlot.FEET));
			if (lines.isEmpty()) lines.add("No armor");
		}
		return lines;
	}

	/** Draws one HUD box and returns {x, y, width, height}. */
	public static int[] box(GuiGraphicsExtractor g, int i) {
		Config c = Config.get();
		Minecraft mc = Minecraft.getInstance();
		List<String> lines = lines(i);
		int x = c.hudX[i], y = c.hudY[i];
		int width = 16;
		for (String line : lines) width = Math.max(width, mc.font.width(line) + 14);
		int height = lines.size() * 11 + 5;
		if (!enabled(i) || lines.isEmpty()) return new int[] {x, y, 0, 0};

		int back = c.hudStyle == Config.HudStyle.WHITE ? 0xD0FFFFFF : c.hudStyle == Config.HudStyle.DARK ? 0xC0151522 : 0xD8FFD9EA;
		int text = c.hudStyle == Config.HudStyle.DARK ? 0xFFF2F2FF : 0xFF1B1B28;
		Draw.round(g, x, y, width, height, 7, back);
		g.fill(x + 3, y + 4, x + 5, y + height - 4, 0xFF6C5CE7);
		int ly = y + 4;
		for (String line : lines) {
			g.text(mc.font, line, x + 9, ly, text, false);
			ly += 11;
		}
		return new int[] {x, y, width, height};
	}

	private static void armor(List<String> lines, String name, ItemStack stack) {
		if (stack.isEmpty() || !stack.isDamageableItem()) return;
		lines.add(name + " " + (stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage());
	}
}
