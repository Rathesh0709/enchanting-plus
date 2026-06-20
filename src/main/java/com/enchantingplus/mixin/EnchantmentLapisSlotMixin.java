package com.enchantingplus.mixin;

import com.enchantingplus.config.EnchantingPlusConfig;
import com.enchantingplus.registry.ModItems;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the enchanting table's lapis slot accept the mod's alternative fuels in addition to Lapis
 * Lazuli. Targets the anonymous lapis {@code Slot} subclass ({@code EnchantmentScreenHandler$3}) whose
 * {@code canInsert} normally only permits {@link net.minecraft.item.Items#LAPIS_LAZULI}.
 *
 * <p>Acceptance only — the actual fuel cost/consumption rules live in
 * {@link EnchantmentScreenHandlerMixin}. Focus Catalyst acceptance is gated on its config flag.
 */
@Mixin(targets = "net.minecraft.screen.EnchantmentScreenHandler$3")
public class EnchantmentLapisSlotMixin {

	@Inject(method = "canInsert", at = @At("HEAD"), cancellable = true)
	private void enchantingplus$acceptCatalysts(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (stack.isOf(ModItems.CATALYST)) {
			cir.setReturnValue(true);
		} else if (stack.isOf(ModItems.FOCUS_CATALYST) && EnchantingPlusConfig.get().focusCatalystEnabled) {
			cir.setReturnValue(true);
		}
	}
}
