package com.enchantingplus.mixin;

import net.minecraft.screen.AnvilScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the anvil's internal {@code repairItemUsage} counter. Vanilla's "take output" handler
 * removes this many items from the right input slot; setting it lets our Lens-repair recipe consume
 * exactly the number of Amethyst Shards we charged for, reusing vanilla's consumption path instead
 * of duplicating it.
 */
@Mixin(AnvilScreenHandler.class)
public interface AnvilRepairCostAccessor {

	@Accessor("repairItemUsage")
	void enchantingplus$setRepairItemUsage(int usage);
}
