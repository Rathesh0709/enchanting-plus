package com.enchantingplus.registry;

import com.enchantingplus.EnchantingPlus;
import com.enchantingplus.effect.LuckyEnchanterEffect;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

/**
 * Status effect registration. The {@link RegistryEntry} reference is what
 * {@link net.minecraft.entity.effect.StatusEffectInstance} expects in 1.21.
 */
public final class ModEffects {

	private ModEffects() {}

	public static final RegistryEntry<StatusEffect> LUCKY_ENCHANTER = Registry.registerReference(
			Registries.STATUS_EFFECT,
			EnchantingPlus.id("lucky_enchanter"),
			new LuckyEnchanterEffect()
	);

	/** Forces class-load so the static field above registers. Called from the main entrypoint. */
	public static void register() {
		EnchantingPlus.LOGGER.debug("Registered status effects.");
	}
}
