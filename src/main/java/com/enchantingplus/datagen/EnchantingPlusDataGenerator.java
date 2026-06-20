package com.enchantingplus.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/**
 * Data-generation entrypoint. Wires up the providers that emit the mod's recipes, item models, and
 * English localisation into {@code src/main/generated}. The committed static copies under
 * {@code src/main/resources} remain authoritative at runtime; datagen keeps them reproducible.
 */
public class EnchantingPlusDataGenerator implements DataGeneratorEntrypoint {

	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		FabricDataGenerator.Pack pack = generator.createPack();
		pack.addProvider(ModRecipeProvider::new);
		pack.addProvider(ModLanguageProvider::new);
		// Item models are committed statically under resources (client-only model generators can't
		// be referenced from this common-side datagen entrypoint when client/server sources are split).
	}
}
