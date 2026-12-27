package fentclient.mixin;

import fentclient.SkyColors;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
	@ModifyVariable(method = "renderSkyDisc(I)V", at = @At("HEAD"), argsOnly = true, index = 1)
	private int fentclient$sky(int original) {
		int[] colors = SkyColors.current();
		return colors == null ? original : 0xFF000000 | colors[0];
	}
}
