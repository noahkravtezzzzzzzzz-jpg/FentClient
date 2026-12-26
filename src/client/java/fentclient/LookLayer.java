package fentclient;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class LookLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	/** Set only on your own player, so other players always look normal. */
	public static final RenderStateDataKey<Boolean> SELF = RenderStateDataKey.create(() -> "fentclient self");

	public LookLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
		super(parent);
	}

	public static boolean active(AvatarRenderState state) {
		return Boolean.TRUE.equals(state.getData(SELF)) && Config.get().look != Config.Look.OFF;
	}

	// Sizes below are in model pixels: center x, y, z then radius x, y, z. Y points down.
	private record Blob(float x, float y, float z, float rx, float ry, float rz, int color) {}

	private static Blob blob(float x, float y, float z, float rx, float ry, float rz, int color) {
		return new Blob(x, y, z, rx, ry, rz, color);
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
		if (!active(state) || state.isInvisible) return;
		PlayerModel model = getParentModel();
		model.setupAnim(state);
		boolean sheep = Config.get().look == Config.Look.SHEEP;
		// darken in dark places
		float bright = 0.35f + 0.65f * Math.max((light >> 4) & 15, (light >> 20) & 15) / 15f;

		int skin = sheep ? 0xF2D3BD : 0x8FE388;
		int body = sheep ? 0xFCFBF6 : 0xD5DAE3;
		int dark = sheep ? 0x6B554A : 0x565D6E;
		int black = 0x14141C;
		int white = 0xFFFFFF;

		List<Blob> head = new ArrayList<>();
		List<Blob> torso = new ArrayList<>();
		if (sheep) {
			head.add(blob(0, -4, 0, 6, 5.5f, 5.5f, skin));
			// puffy wool on top and around the back
			for (int i = -2; i <= 2; i++) head.add(blob(i * 2.4f, -9 + Math.abs(i) * 0.7f, -1, 2.4f, 2.2f, 2.6f, body));
			for (int i = -1; i <= 1; i++) head.add(blob(i * 3.2f, -5.5f, 3.5f, 3.2f, 3.6f, 3, body));
			head.add(blob(-6.8f, -4.5f, 0, 2.6f, 1.4f, 1.2f, skin)); // ears
			head.add(blob(6.8f, -4.5f, 0, 2.6f, 1.4f, 1.2f, skin));
			head.add(blob(0, -1.6f, -5.3f, 1, 0.7f, 0.6f, dark));    // nose
			head.add(blob(-3.8f, -2, -4.6f, 1.1f, 0.7f, 0.5f, 0xF5A9B0)); // cheeks
			head.add(blob(3.8f, -2, -4.6f, 1.1f, 0.7f, 0.5f, 0xF5A9B0));
			torso.add(blob(0, 7.5f, 0, 6, 6.5f, 5, body));
			for (int i = 0; i < 8; i++) {
				double angle = i * Math.PI / 4;
				float x = (float) Math.sin(angle) * 4.5f;
				float z = (float) Math.cos(angle) * 3.6f;
				torso.add(blob(x, 5, z, 2.6f, 2.6f, 2.4f, body));
				torso.add(blob(x, 10, z, 2.6f, 2.6f, 2.4f, body));
			}
			torso.add(blob(0, 11, 5.5f, 2, 2, 2, body)); // tail
		} else {
			head.add(blob(0, -6, 0, 7.5f, 6, 6, skin));
			head.add(blob(0, -2, -0.5f, 3.8f, 2.8f, 3.6f, skin)); // chin
			head.add(blob(-3.2f, -5, -5.4f, 2.4f, 2.8f, 1, black));
			head.add(blob(3.2f, -5, -5.4f, 2.4f, 2.8f, 1, black));
			head.add(blob(0, -13.5f, 0, 0.4f, 2, 0.4f, dark));    // antenna
			head.add(blob(0, -16, 0, 1.4f, 1.4f, 1.4f, skin));
			torso.add(blob(0, 7, 0, 4.8f, 6.5f, 4, body));
			torso.add(blob(0, 5, -3.9f, 1.4f, 1.4f, 0.6f, 0x46E0F0)); // chest light
		}
		// glints in the eyes
		float eyeX = sheep ? 2.4f : 3.2f;
		if (sheep) {
			head.add(blob(-eyeX, -4.4f, -5.2f, 1.1f, 1.4f, 0.6f, black));
			head.add(blob(eyeX, -4.4f, -5.2f, 1.1f, 1.4f, 0.6f, black));
		}
		float eyeY = sheep ? -5 : -6;
		float eyeZ = sheep ? -5.8f : -6.3f;
		head.add(blob(-eyeX + 0.5f, eyeY, eyeZ, 0.45f, 0.45f, 0.25f, white));
		head.add(blob(eyeX + 0.5f, eyeY, eyeZ, 0.45f, 0.45f, 0.25f, white));

		part(pose, collector, model.head, bright, head);
		part(pose, collector, model.body, bright, torso);
		int arm = sheep ? body : skin;
		int hand = sheep ? dark : skin;
		part(pose, collector, model.rightArm, bright, List.of(blob(-1.5f, 3, 0, 2.3f, 5, 2.3f, arm), blob(-1.8f, 8, 0, 2, 2, 2, hand)));
		part(pose, collector, model.leftArm, bright, List.of(blob(1.5f, 3, 0, 2.3f, 5, 2.3f, arm), blob(1.8f, 8, 0, 2, 2, 2, hand)));
		int leg = sheep ? skin : body;
		List<Blob> legs = List.of(blob(0, 5, 0, 2.3f, 6, 2.3f, leg), blob(0, 10.5f, -0.7f, 2.5f, 1.6f, 3.2f, dark));
		part(pose, collector, model.rightLeg, bright, legs);
		part(pose, collector, model.leftLeg, bright, legs);
	}

	private static void part(PoseStack pose, SubmitNodeCollector collector, ModelPart part, float bright, List<Blob> blobs) {
		pose.pushPose();
		part.translateAndRotate(pose);
		collector.submitCustomGeometry(pose, RenderTypes.debugFilledBox(), (p, v) -> {
			for (Blob b : blobs) {
				Shapes.ellipsoid(p, v, b.x / 16, b.y / 16, b.z / 16, b.rx / 16, b.ry / 16, b.rz / 16, b.color, bright);
			}
		});
		pose.popPose();
	}
}
