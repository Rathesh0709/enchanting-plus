package com.enchantingplus.mixin;

import com.enchantingplus.config.EnchantingPlusConfig;
import com.enchantingplus.registry.ModItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ForgingScreenHandler;
import net.minecraft.screen.Property;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds an anvil repair recipe for the Enchantment Lens: <em>Lens + Amethyst Shard(s) -> restored
 * durability</em>. This runs in addition to (before) vanilla's logic; when it matches, it builds the
 * output and cancels vanilla so its default "incompatible items" handling does not clear our result.
 *
 * <p>Repair amount per shard and the resulting level cost are config-driven and respect vanilla
 * mechanics: each shard consumed restores {@code lensRepairAmount} durability, capped at full repair,
 * and the player is charged a modest, scaling level cost just like a normal anvil repair.
 */
@Mixin(AnvilScreenHandler.class)
public abstract class AnvilScreenHandlerMixin extends ForgingScreenHandler {

	protected AnvilScreenHandlerMixin() {
		super(null, 0, null, null);
	}

	@Shadow @Final private Property levelCost;

	@Shadow public abstract void updateResult();

	/** Vanilla's hard "Too Expensive!" threshold: a level cost at or above this clears the result. */
	@org.spongepowered.asm.mixin.Unique
	private static final int ENCHANTINGPLUS_TOO_EXPENSIVE = 40;

	/** True when this anvil's user is holding an enabled Ancient Catalyst in their offhand. */
	@org.spongepowered.asm.mixin.Unique
	private boolean enchantingplus$hasAncientCatalyst() {
		return EnchantingPlusConfig.get().ancientCatalystEnabled
				&& this.player.getOffHandStack().isOf(ModItems.ANCIENT_CATALYST);
	}

	/**
	 * Lifts the "Too Expensive!" cap when an Ancient Catalyst is held. Vanilla clears the result when
	 * {@code levelCost.get() >= 40 && !creative}; by reporting a sub-threshold value to <em>only</em>
	 * that comparison (the second {@code Property.get()} in {@code updateResult}), the result survives.
	 * The Property's stored value is untouched, so the real cost still syncs to the client and still
	 * gates {@code canTakeOutput} — nothing else about the cost is changed.
	 */
	@Redirect(method = "updateResult",
			at = @At(value = "INVOKE", ordinal = 1,
					target = "Lnet/minecraft/screen/Property;get()I"))
	private int enchantingplus$liftTooExpensiveCap(Property property) {
		int real = property.get();
		if (real >= ENCHANTINGPLUS_TOO_EXPENSIVE && enchantingplus$hasAncientCatalyst()) {
			return ENCHANTINGPLUS_TOO_EXPENSIVE - 1; // skip the clear; real cost stays in the Property
		}
		return real;
	}

	/**
	 * Consumes one Ancient Catalyst, but only when it actually did its job: a non-creative operation
	 * whose real cost was over the cap and which the player successfully completed (this runs only when
	 * the output is taken). Normal sub-cap anvil use never consumes it.
	 */
	@Inject(method = "onTakeOutput", at = @At("HEAD"))
	private void enchantingplus$consumeAncientCatalyst(PlayerEntity taker, ItemStack stack, CallbackInfo ci) {
		if (taker.getAbilities().creativeMode || !enchantingplus$hasAncientCatalyst()) {
			return;
		}
		if (this.levelCost.get() >= ENCHANTINGPLUS_TOO_EXPENSIVE) {
			taker.getOffHandStack().decrement(1);
			taker.getInventory().markDirty();
		}
	}

	/**
	 * Builds the Lens + Amethyst Shard repair result. This must run at <b>HEAD</b> and cancel vanilla:
	 * vanilla treats Amethyst as an invalid anvil ingredient and bails out via one of {@code updateResult}'s
	 * several early returns (clearing the output), so a TAIL injection would simply never fire for our
	 * combo. By computing the result first and cancelling, we keep it; {@code onTakeOutput} then consumes
	 * the Lens (slot 0 → the output) and {@code repairItemUsage} Amethyst Shards (slot 1) the normal way.
	 */
	@Inject(method = "updateResult", at = @At("HEAD"), cancellable = true)
	private void enchantingplus$repairLens(CallbackInfo ci) {
		ItemStack left = this.input.getStack(0);
		ItemStack right = this.input.getStack(1);

		if (!left.isOf(ModItems.ENCHANTMENT_LENS) || !right.isOf(Items.AMETHYST_SHARD)) {
			return; // not our recipe; let vanilla compute its own result
		}
		if (left.getDamage() <= 0) {
			return; // already full durability — nothing to repair (vanilla shows no output)
		}

		EnchantingPlusConfig config = EnchantingPlusConfig.get();
		int perShard = config.lensRepairAmount;

		// How many shards are actually useful (don't over-consume past full repair).
		int shardsNeededForFull = (int) Math.ceil(left.getDamage() / (double) perShard);
		int shardsUsed = Math.min(right.getCount(), shardsNeededForFull);
		if (shardsUsed <= 0) {
			return;
		}

		ItemStack result = left.copy();
		int restored = Math.min(left.getDamage(), shardsUsed * perShard);
		result.setDamage(left.getDamage() - restored);

		this.output.setStack(0, result);

		// One level per shard consumed — cheap, predictable, and within vanilla's anvil conventions.
		this.levelCost.set(shardsUsed);
		// Vanilla's repair-item-count field drives how many shards are removed on take-out; we set it
		// through the accessor so the standard onTakeOutput path consumes exactly shardsUsed shards.
		((AnvilRepairCostAccessor) this).enchantingplus$setRepairItemUsage(shardsUsed);

		this.sendContentUpdates();
		ci.cancel(); // keep our result; skip vanilla's "invalid combination -> clear output" handling
	}
}
