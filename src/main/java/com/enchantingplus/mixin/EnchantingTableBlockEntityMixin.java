package com.enchantingplus.mixin;

import com.enchantingplus.EnchantingPlus;
import com.enchantingplus.access.FuelStorage;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.RegistryWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Gives the enchanting-table block entity a single persistent fuel slot. The enchanting screen loads
 * this stack into the table's lapis slot on open and writes it back on close (see
 * {@code EnchantmentScreenHandlerMixin}), so Lapis / Catalyst / Focus Catalyst stay in the table until
 * the player explicitly removes them. Serialised to NBT so it also survives chunk unload and reload.
 */
@Mixin(net.minecraft.block.entity.EnchantingTableBlockEntity.class)
public abstract class EnchantingTableBlockEntityMixin implements FuelStorage {

	@Unique private static final String FUEL_KEY = EnchantingPlus.MOD_ID + ":stored_fuel";

	@Unique private ItemStack enchantingplus$fuel = ItemStack.EMPTY;

	@Override
	public ItemStack enchantingplus$getStoredFuel() {
		return this.enchantingplus$fuel;
	}

	@Override
	public void enchantingplus$setStoredFuel(ItemStack fuel) {
		this.enchantingplus$fuel = fuel == null ? ItemStack.EMPTY : fuel;
		((BlockEntity) (Object) this).markDirty();
	}

	@Inject(method = "writeNbt", at = @At("TAIL"))
	private void enchantingplus$writeFuel(NbtCompound nbt, RegistryWrapper.WrapperLookup registries, CallbackInfo ci) {
		if (!this.enchantingplus$fuel.isEmpty()) {
			nbt.put(FUEL_KEY, this.enchantingplus$fuel.encode(registries));
		}
	}

	@Inject(method = "readNbt", at = @At("TAIL"))
	private void enchantingplus$readFuel(NbtCompound nbt, RegistryWrapper.WrapperLookup registries, CallbackInfo ci) {
		if (nbt.contains(FUEL_KEY)) {
			NbtElement element = nbt.get(FUEL_KEY);
			this.enchantingplus$fuel = element == null
					? ItemStack.EMPTY
					: ItemStack.fromNbt(registries, element).orElse(ItemStack.EMPTY);
		} else {
			this.enchantingplus$fuel = ItemStack.EMPTY;
		}
	}
}
