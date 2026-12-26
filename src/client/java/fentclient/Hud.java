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
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		Config c = Config.get();
		List<String> lines = new ArrayList<>();

		if (c.fps) lines.add("FPS " + mc.getFps());
		if (c.coords) {
			lines.add(String.format("XYZ %d %d %d", mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ()));
		}
		if (c.totems) {
			int count = 0;
			var inventory = mc.player.getInventory();
			for (int i = 0; i < inventory.getContainerSize(); i++) {
				ItemStack stack = inventory.getItem(i);
				if (stack.is(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
			}
			lines.add("Totems " + count);
		}
		if (c.armor) {
			armor(lines, "Helmet", mc.player.getItemBySlot(EquipmentSlot.HEAD));
			armor(lines, "Chest", mc.player.getItemBySlot(EquipmentSlot.CHEST));
			armor(lines, "Legs", mc.player.getItemBySlot(EquipmentSlot.LEGS));
			armor(lines, "Boots", mc.player.getItemBySlot(EquipmentSlot.FEET));
		}

		int y = 6;
		for (String line : lines) {
			g.fill(4, y - 2, 12 + mc.font.width(line), y + 10, 0xE6FFFFFF);
			g.text(mc.font, line, 8, y, 0xFF111111, false);
			y += 13;
		}
	}

	private static void armor(List<String> lines, String name, ItemStack stack) {
		if (stack.isEmpty() || !stack.isDamageableItem()) return;
		lines.add(name + " " + (stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage());
	}
}
