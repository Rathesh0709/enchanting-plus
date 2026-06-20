package com.enchantingplus.access;

import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Duck interface implemented by {@code EnchantmentScreenHandlerMixin} so non-mixin code (the
 * networking receiver) can trigger a server-authoritative reroll without touching private fields
 * directly. The handler instance is cast to this type at the call site.
 *
 * <p>Lives outside the {@code com.enchantingplus.mixin} package on purpose: classes in a mixin-owned
 * package cannot be referenced directly by normal code.
 */
public interface RerollHandler {

	/**
	 * Performs a reroll if the player can afford it: deducts XP, reseeds, regenerates the three
	 * offers, plays the enchant sound, and re-pushes the Lens preview.
	 *
	 * @return true if the reroll happened, false if the player lacked the XP (no state changed)
	 */
	boolean enchantingplus$reroll(ServerPlayerEntity player);

	/**
	 * Regenerates the current offers in place using the same seed (no XP cost, no reseed). Used to
	 * refresh the table the instant a player gains or loses the Lucky Enchanter effect, so the offers
	 * reflect the new generation bonus without a manual reroll.
	 */
	void enchantingplus$refreshOffers();
}
