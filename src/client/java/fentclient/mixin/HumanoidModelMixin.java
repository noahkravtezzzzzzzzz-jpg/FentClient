package fentclient.mixin;

import fentclient.Emotes;
import fentclient.LookLayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Poses your player and your armor while an emote plays. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
	private void fentclient$emote(HumanoidRenderState state, CallbackInfo ci) {
		if (state instanceof AvatarRenderState avatar && Boolean.TRUE.equals(avatar.getData(LookLayer.SELF))) {
			Emotes.pose((HumanoidModel<?>) (Object) this);
		}
	}
}
