package fentclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fentclient.Characters;
import fentclient.Config;
import fentclient.LookLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shows your character's arm in first person. */
@Mixin(AvatarRenderer.class)
public abstract class FirstPersonArmMixin {
	@Inject(method = "renderRightHand", at = @At("HEAD"), cancellable = true)
	private void fentclient$right(PoseStack pose, SubmitNodeCollector collector, int light, Identifier skin, boolean slim, CallbackInfo ci) {
		fentclient$arm(pose, collector, light, -1, ci);
	}

	@Inject(method = "renderLeftHand", at = @At("HEAD"), cancellable = true)
	private void fentclient$left(PoseStack pose, SubmitNodeCollector collector, int light, Identifier skin, boolean slim, CallbackInfo ci) {
		fentclient$arm(pose, collector, light, 1, ci);
	}

	private static void fentclient$arm(PoseStack pose, SubmitNodeCollector collector, int light, int side, CallbackInfo ci) {
		if (Config.get().look == Config.Look.OFF) return;
		if (Config.get().look == Config.Look.HAND_GUY) {
			LookLayer.draw(pose, collector, LookLayer.brightness(light), s -> Characters.body(s));
			ci.cancel();
			return;
		}
		pose.pushPose();
		pose.translate(side * 5 / 16f, 2 / 16f, 0);
		pose.mulPose(Axis.ZP.rotation(side * -0.1f));
		LookLayer.draw(pose, collector, LookLayer.brightness(light), s -> Characters.arm(s, side));
		pose.popPose();
		ci.cancel();
	}
}
