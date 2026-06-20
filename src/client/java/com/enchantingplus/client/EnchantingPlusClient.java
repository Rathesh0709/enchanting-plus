package com.enchantingplus.client;

import com.enchantingplus.network.ModNetworking;
import com.enchantingplus.network.PreviewPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Client entrypoint. Registers the {@link PreviewPayload} receiver that feeds the Lens preview panel,
 * and clears the cached preview on disconnect so it never leaks across sessions/worlds.
 *
 * <p>All gameplay decisions stay on the server; the client only stores and renders what it receives.
 */
public class EnchantingPlusClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		// Ensure payload codecs are present on the client too (idempotent).
		ModNetworking.registerCommon();

		ClientPlayNetworking.registerGlobalReceiver(PreviewPayload.ID, (payload, context) ->
				context.client().execute(() -> PreviewState.set(payload)));

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> PreviewState.clear());
	}
}
