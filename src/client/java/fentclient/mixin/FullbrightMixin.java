package fentclient.mixin;

import fentclient.Config;
import fentclient.Modules;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Raises the ambient light. Vanilla works it out again as soon as this is off. */
@Mixin(LightmapRenderStateExtractor.class)
public class FullbrightMixin {
	@Inject(method = "extract", at = @At("RETURN"))
	private void fentclient$fullbright(LightmapRenderState state, float partialTicks, CallbackInfo ci) {
		if (!Modules.fullbright()) return;
		float level = Config.get().brightness / 10f;
		state.ambientColor = new Vector3f(level, level, level);
		state.needsUpdate = true;
	}
}
