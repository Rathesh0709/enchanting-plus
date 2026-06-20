package com.enchantingplus.registry;

import com.enchantingplus.EnchantingPlus;
import com.enchantingplus.config.EnchantingPlusConfig;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.util.Identifier;

import java.util.Set;

/**
 * Injects the (uncraftable) Ancient Catalyst into a curated set of end-game structure loot tables via
 * Fabric's loot-table modify event. Each eligible chest gets one extra single-roll pool gated behind a
 * configurable random chance, so the drop rate is data-light and fully server-authoritative.
 *
 * <p>Only built-in tables are touched (datapack overrides are left alone), and the whole feature is
 * gated on {@link EnchantingPlusConfig#ancientCatalystEnabled}.
 */
public final class ModLootTables {

	private ModLootTables() {}

	/** Loot tables that should have a chance to yield an Ancient Catalyst. */
	private static final Set<Identifier> TARGETS = Set.of(
			Identifier.ofVanilla("chests/ancient_city"),
			Identifier.ofVanilla("chests/end_city_treasure"),
			Identifier.ofVanilla("chests/stronghold_library"),
			Identifier.ofVanilla("chests/trial_chambers/reward"),
			Identifier.ofVanilla("chests/trial_chambers/reward_common"),
			Identifier.ofVanilla("chests/trial_chambers/reward_rare"),
			Identifier.ofVanilla("chests/trial_chambers/reward_unique")
	);

	public static void register() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (!source.isBuiltin()) {
				return; // never override a datapack's version of the table
			}
			EnchantingPlusConfig config = EnchantingPlusConfig.get();
			if (!config.ancientCatalystEnabled || config.ancientCatalystLootChance <= 0.0) {
				return;
			}
			if (!TARGETS.contains(key.getValue())) {
				return;
			}
			tableBuilder.pool(LootPool.builder()
					.rolls(ConstantLootNumberProvider.create(1.0F))
					.conditionally(RandomChanceLootCondition.builder((float) config.ancientCatalystLootChance))
					.with(ItemEntry.builder(ModItems.ANCIENT_CATALYST)));
		});
		EnchantingPlus.LOGGER.debug("Registered Ancient Catalyst loot injection.");
	}
}
