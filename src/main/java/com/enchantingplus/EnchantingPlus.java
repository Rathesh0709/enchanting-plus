package com.enchantingplus;

import com.enchantingplus.config.EnchantingPlusConfig;
import com.enchantingplus.network.ModNetworking;
import com.enchantingplus.registry.ModBrewing;
import com.enchantingplus.registry.ModComponents;
import com.enchantingplus.registry.ModCriteria;
import com.enchantingplus.registry.ModEffects;
import com.enchantingplus.registry.ModItemGroups;
import com.enchantingplus.registry.ModItems;
import com.enchantingplus.registry.ModLootTables;
import com.enchantingplus.registry.ModPotions;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entrypoint. Runs on both the integrated and dedicated server as well as the client.
 *
 * <p>All gameplay logic is server-authoritative: registries, networking receivers, and the
 * enchanting/anvil mixins all live here (or are dispatched from here). Client-only rendering lives
 * in {@code com.enchantingplus.client}.
 */
public class EnchantingPlus implements ModInitializer {

	public static final String MOD_ID = "enchantingplus";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** Convenience helper for building namespaced identifiers. */
	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		// Load (or create with defaults) the config before anything reads it.
		EnchantingPlusConfig.get();

		ModEffects.register();
		ModComponents.register(); // must precede items: Catalyst's default charges reference it
		ModItems.register();
		ModPotions.register();
		ModBrewing.register();
		ModItemGroups.register();
		ModCriteria.register();
		ModLootTables.register();
		ModNetworking.registerServer();

		LOGGER.info("Enchanting Plus initialised.");
	}
}
