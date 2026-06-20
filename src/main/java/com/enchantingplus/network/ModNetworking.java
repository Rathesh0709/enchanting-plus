package com.enchantingplus.network;

import com.enchantingplus.access.RerollHandler;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Central registration for the mod's custom packets.
 *
 * <p>Codecs for both payloads are registered on the common side (so client and server agree on the
 * wire format). The actual server-side receiver — the reroll handler — is registered here too. The
 * matching client receiver for {@link PreviewPayload} is registered in the client entrypoint.
 */
public final class ModNetworking {

	private ModNetworking() {}

	private static boolean codecsRegistered = false;

	/** Registers payload codecs once. Safe to call from both entrypoints; must run before any send/receive. */
	public static synchronized void registerCommon() {
		if (codecsRegistered) {
			return;
		}
		PayloadTypeRegistry.playC2S().register(RerollPayload.ID, RerollPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(PreviewPayload.ID, PreviewPayload.CODEC);
		codecsRegistered = true;
	}

	/** Registers the server-side reroll receiver. */
	public static void registerServer() {
		registerCommon();

		ServerPlayNetworking.registerGlobalReceiver(RerollPayload.ID, (payload, context) -> {
			ServerPlayerEntity player = context.player();
			// Hop to the server thread before touching the handler / player state.
			context.server().execute(() -> {
				ScreenHandler handler = player.currentScreenHandler;
				// Verify the player actually has the enchanting handler they claim, by sync id.
				if (handler != null
						&& handler.syncId == payload.syncId()
						&& handler instanceof RerollHandler reroll) {
					reroll.enchantingplus$reroll(player);
				}
			});
		});
	}
}
