package com.enchantingplus.mixin;

import com.enchantingplus.access.FuelStorage;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.EnchantingTableBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ensures fuel stored inside an enchanting table (see {@link EnchantingTableBlockEntityMixin}) is
 * dropped into the world when the table is removed, so it is never silently lost on break.
 *
 * <p>The hook sits on the base {@code AbstractBlock} state-replacement path (which the enchanting table
 * inherits, and which catches every removal route) but does nothing unless the block is actually an
 * enchanting table being replaced by a different block — a cheap guard that keeps it out of the way of
 * every other block.
 */
@Mixin(AbstractBlock.class)
public abstract class EnchantingTableBlockMixin {

	@Inject(method = "onStateReplaced(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Z)V", at = @At("HEAD"))
	private void enchantingplus$dropStoredFuel(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved, CallbackInfo ci) {
		if (world.isClient() || state.isOf(newState.getBlock()) || !(state.getBlock() instanceof EnchantingTableBlock)) {
			return; // server-side only, and only an enchanting table actually being removed
		}
		BlockEntity be = world.getBlockEntity(pos);
		if (be instanceof FuelStorage fuelStorage) {
			ItemStack fuel = fuelStorage.enchantingplus$getStoredFuel();
			if (!fuel.isEmpty()) {
				ItemScatterer.spawn(world, pos.getX(), pos.getY(), pos.getZ(), fuel);
				fuelStorage.enchantingplus$setStoredFuel(ItemStack.EMPTY);
			}
		}
	}
}
