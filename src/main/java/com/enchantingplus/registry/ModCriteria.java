package com.enchantingplus.registry;

import com.enchantingplus.EnchantingPlus;
import com.enchantingplus.criterion.SimpleCriterion;
import net.minecraft.advancement.criterion.Criteria;

/**
 * Registers the mod's four advancement triggers. Each is a {@link SimpleCriterion} instance fired
 * from server-side code when the relevant action happens, so advancements work identically on
 * dedicated servers, LAN, and singleplayer.
 */
public final class ModCriteria {

	private ModCriteria() {}

	/** "Better Odds" — fired the first time a player uses the Reroll button. */
	public static SimpleCriterion BETTER_ODDS;
	/** "Arcane Vision" — fired when the Enchantment Lens reveals previews. */
	public static SimpleCriterion ARCANE_VISION;
	/** "Master Enchanter" — fired when a player enchants while Lucky Enchanter is active. */
	public static SimpleCriterion MASTER_ENCHANTER;
	// "Lucky Day" uses the vanilla minecraft:effects_changed trigger (see its advancement JSON).

	public static void register() {
		BETTER_ODDS = Criteria.register(EnchantingPlus.MOD_ID + ":better_odds", new SimpleCriterion());
		ARCANE_VISION = Criteria.register(EnchantingPlus.MOD_ID + ":arcane_vision", new SimpleCriterion());
		MASTER_ENCHANTER = Criteria.register(EnchantingPlus.MOD_ID + ":master_enchanter", new SimpleCriterion());
	}
}
