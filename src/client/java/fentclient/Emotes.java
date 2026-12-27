package fentclient;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

/** Client side emotes. Only you see them; nothing is sent to the server. */
public class Emotes {
	public enum Emote {
		NONE("Stop"), GRIDDY("Griddy"), BILLY("Billy Bounce"), DANCE("Dance"), WAVE("Wave"), FLEX("Flex"), JACKS("Jumping Jacks");

		public final String label;

		Emote(String label) { this.label = label; }
	}

	private static Emote current = Emote.NONE;
	private static long start;
	private static CameraType oldCamera;

	public static void play(Emote emote) {
		Minecraft mc = Minecraft.getInstance();
		if (emote == Emote.NONE) {
			stop();
			return;
		}
		if (current == Emote.NONE) {
			oldCamera = mc.options.getCameraType();
			mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
		}
		current = emote;
		start = System.currentTimeMillis();
	}

	public static void stop() {
		if (current == Emote.NONE) return;
		current = Emote.NONE;
		Minecraft.getInstance().options.setCameraType(oldCamera);
	}

	public static void tick(Minecraft mc) {
		if (current != Emote.NONE && (mc.player == null || mc.player.isShiftKeyDown() || mc.player.hurtTime > 0)) {
			stop();
		}
	}

	public static void pose(HumanoidModel<?> m) {
		if (current == Emote.NONE) return;
		float t = (System.currentTimeMillis() - start) / 1000f;
		float s = (float) Math.sin(t * Math.PI * 4); // two steps per second
		float hop = Math.abs(s);

		if (current == Emote.GRIDDY) {
			m.rightLeg.xRot = -0.9f * Math.max(0, s) + 0.25f * Math.max(0, -s);
			m.leftLeg.xRot = -0.9f * Math.max(0, -s) + 0.25f * Math.max(0, s);
			if (t % 4 < 2.6f) { // swing both arms low
				arm(m.rightArm, s * 1.2f, 0.15f);
				arm(m.leftArm, s * 1.2f, -0.15f);
			} else { // hands up like goggles
				arm(m.rightArm, -2.1f, -0.45f);
				arm(m.leftArm, -2.1f, 0.45f);
			}
			m.head.xRot = 0.12f * hop;
			shift(m, 0, -1.5f * hop);
		} else if (current == Emote.BILLY) {
			arm(m.rightArm, -1.3f + 0.3f * hop, 0.8f * s);
			arm(m.leftArm, -1.3f + 0.3f * hop, 0.8f * s);
			m.rightLeg.xRot = -0.6f * Math.max(0, s);
			m.leftLeg.xRot = -0.6f * Math.max(0, -s);
			m.rightLeg.zRot = 0.12f;
			m.leftLeg.zRot = -0.12f;
			m.head.zRot = -0.15f * s;
			shift(m, 1.5f * s, 1.5f * hop);
		} else if (current == Emote.WAVE) {
			arm(m.rightArm, 0, 2.5f + 0.45f * s);
			m.head.zRot = -0.1f;
		} else if (current == Emote.FLEX) {
			arm(m.rightArm, -0.3f, 1.8f + 0.35f * hop);
			arm(m.leftArm, -0.3f, -1.8f - 0.35f * hop);
			m.rightLeg.zRot = 0.2f;
			m.leftLeg.zRot = -0.2f;
			shift(m, 0, hop);
		} else if (current == Emote.JACKS) {
			arm(m.rightArm, 0, 0.3f + 2.6f * hop);
			arm(m.leftArm, 0, -0.3f - 2.6f * hop);
			m.rightLeg.zRot = 0.45f * hop;
			m.leftLeg.zRot = -0.45f * hop;
		} else {
			arm(m.rightArm, -0.2f, 2.4f + 0.4f * s);
			arm(m.leftArm, -0.2f, -2.4f + 0.4f * s);
			m.head.zRot = 0.2f * s;
			m.rightLeg.zRot = 0.2f * Math.max(0, s);
			m.leftLeg.zRot = -0.2f * Math.max(0, -s);
			shift(m, s, -hop);
		}
	}

	private static void arm(ModelPart part, float x, float z) {
		part.xRot = x;
		part.yRot = 0;
		part.zRot = z;
	}

	/** Moves the upper body while the feet stay put. */
	private static void shift(HumanoidModel<?> m, float dx, float dy) {
		for (ModelPart part : new ModelPart[] {m.head, m.body, m.rightArm, m.leftArm}) {
			part.x += dx;
			part.y += dy;
		}
	}
}
