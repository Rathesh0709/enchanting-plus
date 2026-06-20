package com.enchantingplus.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * The Enchantment Lens.
 *
 * <p>The item itself carries no behaviour beyond its tooltip — its functionality (revealing the
 * full set of enchantments in the enchanting screen, and consuming durability when it does) is
 * driven entirely server-side from {@code EnchantmentScreenHandlerMixin}, so it works identically
 * in singleplayer, LAN, and on dedicated servers.
 */
public class EnchantmentLensItem extends Item {

	public EnchantmentLensItem(Settings settings) {
		super(settings);
	}

	// 1.21.1 tooltip signature: (stack, Item.TooltipContext, List<Text>, TooltipType).
	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("item.enchantingplus.enchantment_lens.tooltip").formatted(Formatting.GRAY));
	}
}
