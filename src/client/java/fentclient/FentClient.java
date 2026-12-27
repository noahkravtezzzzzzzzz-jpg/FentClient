package fentclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import org.lwjgl.glfw.GLFW;

public class FentClient implements ClientModInitializer {
	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("fentclient", "main"));
		KeyMapping openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.fentclient.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

		KeyMapping emoteKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.fentclient.emotes", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			Emotes.tick(client);
			trail(client);
			DamageNumbers.tick(client);
			while (emoteKey.consumeClick()) {
				client.gui.setScreen(new EmoteWheel());
			}
			while (openKey.consumeClick()) {
				client.gui.setScreen(new SettingsScreen(null));
			}
		});

		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof PauseScreen) {
				Screens.getWidgets(screen).add(Button.builder(Component.literal("FentClient"),
								b -> client.gui.setScreen(new SettingsScreen(screen)))
						.pos(6, 6).size(90, 20).build());
			}
		});

		DamageNumbers.register();

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("fentclient", "hud"), Hud::render);

		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (graphics, delta) -> {
			if (Config.get().crosshair == Config.Cross.NORMAL) {
				original.extractRenderState(graphics, delta);
			} else {
				Crosshair.render(graphics);
			}
		});

		LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof AvatarRenderer avatarRenderer) {
				helper.register(new LookLayer(avatarRenderer));
			}
		});

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (level.isClientSide() && player == Minecraft.getInstance().player && Config.get().hitParticles) {
				DustParticleOptions dust = new DustParticleOptions(Config.color(Config.get().hitColor, 0xFFFFFF), 1.4f);
				for (int i = 0; i < 16; i++) {
					level.addParticle(dust,
							entity.getX() + (Math.random() - 0.5) * 1.1,
							entity.getY() + entity.getBbHeight() * (0.3 + Math.random() * 0.6),
							entity.getZ() + (Math.random() - 0.5) * 1.1,
							0, 0, 0);
				}
			}
			return InteractionResult.PASS;
		});
	}

	private static void trail(Minecraft client) {
		int color = Config.get().trailColor;
		if (color == 0 || client.player == null || client.level == null || client.player.isInvisible()) return;
		if (client.player.getDeltaMovement().horizontalDistanceSqr() < 0.002) return;
		client.level.addParticle(new DustParticleOptions(Config.color(color, 0xFFFFFF), 1.2f),
				client.player.getX() + (Math.random() - 0.5) * 0.4, client.player.getY() + 0.15,
				client.player.getZ() + (Math.random() - 0.5) * 0.4, 0, 0, 0);
	}
}
