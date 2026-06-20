package com.enchantingplus.mixin;

import com.enchantingplus.access.RerollHandler;
import com.enchantingplus.registry.ModEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Auto-refreshes an open enchanting table the instant a player gains, upgrades, or loses the Lucky
 * Enchanter effect, so the offers are regenerated with (or without) the new generation bonus instead
 * of showing stale rolls. Covers every acquisition route — drinking, a splash/lingering potion from
 * another player, or the effect expiring — because it hooks the effect lifecycle itself.
 *
 * <p>Fully server-authoritative: the refresh only runs for a {@link ServerPlayerEntity} on the server
 * thread, and the regenerated offers sync to the client through the normal screen-handler path.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityEffectMixin {

	@Inject(method = "onStatusEffectApplied", at = @At("TAIL"))
	private void enchantingplus$onEffectApplied(StatusEffectInstance effect, Entity source, CallbackInfo ci) {
		enchantingplus$refreshIfLuck(effect);
	}

	@Inject(method = "onStatusEffectUpgraded", at = @At("TAIL"))
	private void enchantingplus$onEffectUpgraded(StatusEffectInstance effect, boolean reapplied, Entity source, CallbackInfo ci) {
		enchantingplus$refreshIfLuck(effect);
	}

	@Inject(method = "onStatusEffectRemoved", at = @At("TAIL"))
	private void enchantingplus$onEffectRemoved(StatusEffectInstance effect, CallbackInfo ci) {
		enchantingplus$refreshIfLuck(effect);
	}

	/** If the changed effect is Lucky Enchanter and this is a server player at a table, regenerate offers. */
	@Unique
	private void enchantingplus$refreshIfLuck(StatusEffectInstance effect) {
		if (!effect.equals(ModEffects.LUCKY_ENCHANTER)) {
			return;
		}
		if (((Object) this) instanceof ServerPlayerEntity player
				&& player.currentScreenHandler instanceof RerollHandler handler) {
			handler.enchantingplus$refreshOffers();
		}
	}
}
