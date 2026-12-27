package fentclient.mixin;

import fentclient.SkyColors;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
	@Inject(method = "computeFogColor", at = @At("TAIL"))
	private void fentclient$horizon(Camera camera, float partialTicks, ClientLevel level,
			int renderDistance, float darkenWorldAmount, Vector4f dest, CallbackInfo ci) {
		int[] colors = SkyColors.current();
		// only in open air in the overworld: water, lava and other dimensions stay normal
		if (colors == null || camera.getFluidInCamera() != FogType.NONE
				|| level.dimensionType().skybox() != DimensionType.Skybox.OVERWORLD) {
			return;
		}
		int c = colors[1];
		dest.set(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f, dest.w);
	}
}
