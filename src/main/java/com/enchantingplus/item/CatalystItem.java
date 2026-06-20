package com.enchantingplus.item;

import com.enchantingplus.config.EnchantingPlusConfig;
import com.enchantingplus.registry.ModComponents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * The Catalyst — a reusable enchanting fuel that can stand in for Lapis Lazuli in the enchanting
 * table. It carries a pool of {@linkplain ModComponents#CHARGES charges}; one is spent per successful
 * enchant (see {@code EnchantmentScreenHandlerMixin}) and the item is destroyed outright when the last
 * charge is used. It never improves enchantment quality — that remains the Lucky Enchanter's job.
 *
 * <p>All charge bookkeeping lives here as static helpers so both the item (tooltip) and the
 * server-side enchanting mixin share one definition of "how charges work".
 */
public class CatalystItem extends Item {

	public CatalystItem(Settings settings) {
		super(settings);
	}

	/** Configured maximum charges; also the value an unstamped Catalyst is treated as carrying. */
	public static int maxCharges() {
		return Math.max(1, EnchantingPlusConfig.get().catalystMaxCharges);
	}

	/** Current charges on a stack, defaulting to the maximum when the component is absent. */
	public static int getCharges(ItemStack stack) {
		return stack.getOrDefault(ModComponents.CHARGES, maxCharges());
	}

	/** Stamps a stack with an explicit charge count, clamped to [0, max]. */
	public static void setCharges(ItemStack stack, int charges) {
		stack.set(ModComponents.CHARGES, Math.max(0, Math.min(maxCharges(), charges)));
	}

	/**
	 * Spends one charge on the given Catalyst stack. When the last charge is consumed the stack is
	 * shrunk by one (the depleted Catalyst is destroyed); any Catalyst left in the stack starts fresh
	 * at full charge. Mirrors a tool breaking — there is no depleted item, repair, or recharge path.
	 */
	public static void consumeCharge(ItemStack stack) {
		int remaining = getCharges(stack) - 1;
		if (remaining <= 0) {
			stack.decrement(1);
			if (!stack.isEmpty()) {
				setCharges(stack, maxCharges());
			}
		} else {
			setCharges(stack, remaining);
		}
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
		int charges = getCharges(stack);
		int max = maxCharges();
		Formatting colour;
		if (charges <= 2) {
			colour = Formatting.RED;
		} else if (charges <= 6) {
			colour = Formatting.YELLOW;
		} else {
			colour = Formatting.GREEN;
		}
		tooltip.add(Text.translatable("item.enchantingplus.catalyst.charges", charges, max).formatted(colour));
	}
}
