package com.enchantingplus.mixin.client;

import com.enchantingplus.config.EnchantingPlusConfig;
import com.enchantingplus.registry.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Constant;

/**
 * Client counterpart to the Ancient Catalyst's anvil bypass. The vanilla anvil screen prints
 * "Too Expensive!" whenever the synced level cost is {@code >= 40}. While the player holds an Ancient
 * Catalyst in the offhand we raise that threshold out of reach, so {@code drawForeground} falls through
 * to the normal "Enchantment Cost: N" label and the real cost is shown instead.
 *
 * <p>Purely cosmetic — affordability and consumption remain fully server-authoritative.
 */
@Mixin(AnvilScreen.class)
public class AnvilScreenMixin {

	@ModifyConstant(method = "drawForeground", constant = @Constant(intValue = 40))
	private int enchantingplus$liftTooExpensiveLabel(int original) {
		PlayerEntity player = MinecraftClient.getInstance().player;
		if (player != null
				&& EnchantingPlusConfig.get().ancientCatalystEnabled
				&& player.getOffHandStack().isOf(ModItems.ANCIENT_CATALYST)) {
			return Integer.MAX_VALUE; // the ">= 40" expensive branch can never trigger
		}
		return original;
	}
}
