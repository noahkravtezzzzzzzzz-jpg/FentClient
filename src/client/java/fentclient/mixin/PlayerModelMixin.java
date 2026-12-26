package fentclient.mixin;

import fentclient.LookLayer;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides the normal player body while a custom look is on. */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
	private void fentclient$hideBody(AvatarRenderState state, CallbackInfo ci) {
		PlayerModel model = (PlayerModel) (Object) this;
		boolean show = !LookLayer.active(state);
		// The model is shared by all players, so set every part each time.
		model.head.visible = show;
		boolean showBody = show && !state.isSpectator;
		model.body.visible = showBody;
		model.rightArm.visible = showBody;
		model.leftArm.visible = showBody;
		model.rightLeg.visible = showBody;
		model.leftLeg.visible = showBody;
	}
}
