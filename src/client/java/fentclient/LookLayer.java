package fentclient;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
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

	/** Darker in dark places. */
	public static float brightness(int light) {
		return 0.35f + 0.65f * Math.max((light >> 4) & 15, (light >> 20) & 15) / 15f;
	}

	public static void draw(PoseStack pose, SubmitNodeCollector collector, float bright, Consumer<Shapes> art) {
		collector.submitCustomGeometry(pose, RenderTypes.debugFilledBox(), (p, v) -> art.accept(new Shapes(p, v, bright)));
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
		if (!active(state) || state.isInvisible) return;
		PlayerModel model = getParentModel();
		model.setupAnim(state);
		float bright = brightness(light);
		part(pose, collector, model.head, bright, Characters::head);
		part(pose, collector, model.body, bright, Characters::body);
		if (Config.get().look != Config.Look.HAND_GUY) {
			part(pose, collector, model.rightArm, bright, s -> Characters.arm(s, -1));
			part(pose, collector, model.leftArm, bright, s -> Characters.arm(s, 1));
			part(pose, collector, model.rightLeg, bright, Characters::leg);
			part(pose, collector, model.leftLeg, bright, Characters::leg);
		}
	}

	private static void part(PoseStack pose, SubmitNodeCollector collector, ModelPart part, float bright, Consumer<Shapes> art) {
		pose.pushPose();
		part.translateAndRotate(pose);
		draw(pose, collector, bright, art);
		pose.popPose();
	}
}
