package com.enchantingplus.mixin;

import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes a setter for the player's persistent enchantment-table seed. Persisting a fresh seed on
 * reroll (not just on the open screen handler) prevents an exploit where a player closes and reopens
 * the table to revert a paid-for reroll back to the original offers.
 */
@Mixin(PlayerEntity.class)
public interface PlayerEntityAccessor {

	@Accessor("enchantmentTableSeed")
	void enchantingplus$setEnchantmentTableSeed(int seed);
}
