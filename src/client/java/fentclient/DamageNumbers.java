package fentclient;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Floating numbers when something you can see loses health. Visual only. */
public class DamageNumbers {
	private record Number(double x, double y, double z, String text, long born) {}

	private static final List<Number> NUMBERS = new ArrayList<>();
	private static Map<Integer, Float> health = new HashMap<>();

	public static void tick(Minecraft mc) {
		if (mc.level == null || mc.player == null || !Modules.damageNumbers()) {
			health.clear();
			NUMBERS.clear();
			return;
		}
		Map<Integer, Float> now = new HashMap<>();
		for (Entity entity : mc.level.entitiesForRendering()) {
			if (!(entity instanceof LivingEntity living) || living == mc.player || living.isInvisible()
					|| living.distanceToSqr(mc.player) > 32 * 32) continue;
			float current = living.getHealth();
			Float before = health.get(living.getId());
			if (before != null && before - current > 0.05f && NUMBERS.size() < 60) {
				float lost = before - current;
				String text = lost == Math.floor(lost) ? String.valueOf((int) lost) : String.format("%.1f", lost);
				NUMBERS.add(new Number(living.getX() + (Math.random() - 0.5) * 0.5, living.getY() + living.getBbHeight() + 0.3,
						living.getZ() + (Math.random() - 0.5) * 0.5, text, System.currentTimeMillis()));
			}
			now.put(living.getId(), current);
		}
		health = now;
	}

	public static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			if (NUMBERS.isEmpty() || !Modules.damageNumbers()) return;
			Config c = Config.get();
			long life = c.damageDuration * 500L;
			long time = System.currentTimeMillis();
			NUMBERS.removeIf(n -> time - n.born > life);

			Font font = Minecraft.getInstance().font;
			CameraRenderState camera = context.levelState().cameraRenderState;
			PoseStack pose = context.poseStack();
			for (Number n : NUMBERS) {
				float age = (time - n.born) / (float) life;
				float rise = c.damageAnimation == Config.Animation.RISE ? age * 0.9f : 0;
				float scale = 0.008f * (c.damageSize + 1);
				if (c.damageAnimation == Config.Animation.POP) scale *= 1 + Math.max(0, 0.25f - age) * 4;
				pose.pushPose();
				pose.translate(n.x - camera.pos.x, n.y + rise - camera.pos.y, n.z - camera.pos.z);
				pose.mulPose(camera.orientation);
				pose.scale(scale, -scale, scale);
				context.submitNodeCollector().submitText(pose, -font.width(n.text) / 2f, -4,
						Component.literal(n.text).getVisualOrderText(), true, Font.DisplayMode.NORMAL,
						0xF000F0, 0xFF000000 | Config.color(c.damageColor, 0xFF5050), 0, 0);
				pose.popPose();
			}
		});
	}
}
