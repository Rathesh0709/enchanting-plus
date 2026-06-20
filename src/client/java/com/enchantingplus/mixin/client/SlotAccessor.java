package com.enchantingplus.mixin.client;

import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes a setter for {@link Slot}'s otherwise-final {@code y} coordinate so the enchanting screen
 * can push the player-inventory slots downward when it enlarges the GUI. This is purely a client-side
 * display adjustment (the server addresses slots by index, never by pixel position), so mutating the
 * client handler's slot coordinates is safe and never desyncs.
 */
@Mixin(Slot.class)
public interface SlotAccessor {

	@Accessor("y")
	int enchantingplus$getY();

	@Mutable
	@Accessor("y")
	void enchantingplus$setY(int y);
}
