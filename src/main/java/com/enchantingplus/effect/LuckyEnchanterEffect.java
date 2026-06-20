package com.enchantingplus.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * The "Lucky Enchanter" status effect.
 *
 * <p>This effect intentionally has no per-tick behaviour. Its presence (and amplifier) is read
 * passively by {@code EnchantmentScreenHandlerMixin} when the player generates enchantment offers,
 * where it nudges the effective enchanting power upward. Keeping the effect itself behaviourless
 * means it is fully server-authoritative and free of client-side exploits.
 */
public class LuckyEnchanterEffect extends StatusEffect {

	// Beneficial category (green inventory border). The colour doubles as the brewed potion's liquid
	// tint, so we use the bright lime-green of a Bottle o' Enchanting / experience orbs.
	public LuckyEnchanterEffect() {
		super(StatusEffectCategory.BENEFICIAL, 0xA0E632);
	}
}
