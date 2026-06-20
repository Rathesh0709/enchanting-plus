package com.enchantingplus.access;

import net.minecraft.item.ItemStack;

/**
 * Duck interface implemented (via mixin) by the enchanting-table block entity so it can retain the
 * fuel placed in the table's second slot (Lapis, Catalyst, or Focus Catalyst) across screen close and
 * world reload, instead of returning it to the player. Implemented in
 * {@code EnchantingTableBlockEntityMixin}; driven by {@code EnchantmentScreenHandlerMixin}.
 */
public interface FuelStorage {

	/** The fuel currently stored in the table; {@link ItemStack#EMPTY} when none. */
	ItemStack enchantingplus$getStoredFuel();

	/** Stores (a copy of) the given fuel in the table. Pass {@link ItemStack#EMPTY} to clear it. */
	void enchantingplus$setStoredFuel(ItemStack fuel);
}
