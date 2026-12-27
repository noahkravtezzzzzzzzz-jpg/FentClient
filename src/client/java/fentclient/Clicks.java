package fentclient;

import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;

/** Counts clicks made during the last second. */
public class Clicks {
	private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
	private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
	private static boolean leftDown, rightDown;

	/** Called every frame. */
	public static void sample() {
		Minecraft mc = Minecraft.getInstance();
		long now = System.currentTimeMillis();
		boolean left = mc.options.keyAttack.isDown();
		boolean right = mc.options.keyUse.isDown();
		if (left && !leftDown) LEFT.add(now);
		if (right && !rightDown) RIGHT.add(now);
		leftDown = left;
		rightDown = right;
		while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.remove();
		while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.remove();
	}

	public static int left() { return LEFT.size(); }

	public static int right() { return RIGHT.size(); }
}
