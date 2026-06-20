package com.enchantingplus.registry;

import com.enchantingplus.EnchantingPlus;
import com.enchantingplus.config.EnchantingPlusConfig;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.potion.Potion;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

/**
 * Registers the three tiers of Lucky Enchanter potion. Using the vanilla {@link Potion} system means
 * the brews are ordinary {@code POTION}/{@code SPLASH_POTION}/{@code LINGERING_POTION} items: they
 * render with the vanilla potion model tinted by the effect's colour (no custom texture), and the
 * gunpowder->splash / dragon-breath->lingering conversions come for free from vanilla brewing.
 *
 * <p>Each tier is the same {@link ModEffects#LUCKY_ENCHANTER} effect at a higher amplifier (0/1/2),
 * and each has a redstone-extended "long" variant. All share the base name {@code lucky_enchanter} so
 * they display "Potion of Lucky Enchanter"; the amplifier/duration show on the effect line.
 */
public final class ModPotions {

	private ModPotions() {}

	public static RegistryEntry<Potion> LUCKY_ENCHANTER_1;
	public static RegistryEntry<Potion> LUCKY_ENCHANTER_1_LONG;
	public static RegistryEntry<Potion> LUCKY_ENCHANTER_2;
	public static RegistryEntry<Potion> LUCKY_ENCHANTER_2_LONG;
	public static RegistryEntry<Potion> LUCKY_ENCHANTER_3;
	public static RegistryEntry<Potion> LUCKY_ENCHANTER_3_LONG;

	public static void register() {
		EnchantingPlusConfig config = EnchantingPlusConfig.get();
		int base = config.brewDuration * 20;
		int long_ = config.brewDurationLong * 20;

		LUCKY_ENCHANTER_1 = register("lucky_enchanter_1", tier(base, 0));
		LUCKY_ENCHANTER_1_LONG = register("long_lucky_enchanter_1", tier(long_, 0));
		LUCKY_ENCHANTER_2 = register("lucky_enchanter_2", tier(base, 1));
		LUCKY_ENCHANTER_2_LONG = register("long_lucky_enchanter_2", tier(long_, 1));
		LUCKY_ENCHANTER_3 = register("lucky_enchanter_3", tier(base, 2));
		LUCKY_ENCHANTER_3_LONG = register("long_lucky_enchanter_3", tier(long_, 2));
	}

	/** A Lucky Enchanter potion of the given duration (ticks) and amplifier, sharing the base name. */
	private static Potion tier(int durationTicks, int amplifier) {
		return new Potion("lucky_enchanter",
				new StatusEffectInstance(ModEffects.LUCKY_ENCHANTER, durationTicks, amplifier));
	}

	private static RegistryEntry<Potion> register(String name, Potion potion) {
		return Registry.registerReference(Registries.POTION, EnchantingPlus.id(name), potion);
	}
}
