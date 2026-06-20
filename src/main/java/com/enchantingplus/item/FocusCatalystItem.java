package com.enchantingplus.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * The Focus Catalyst — a consumable enchanting fuel that forces every offer in the enchanting table to
 * be generated at maximum tier (see {@code EnchantmentScreenHandlerMixin}). It guarantees only the
 * generation level, never specific enchantments or levels, and is consumed by a single successful
 * enchant.
 */
public class FocusCatalystItem extends Item {

	public FocusCatalystItem(Settings settings) {
		super(settings);
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("item.enchantingplus.focus_catalyst.tooltip.1").formatted(Formatting.GRAY));
		tooltip.add(Text.translatable("item.enchantingplus.focus_catalyst.tooltip.2").formatted(Formatting.LIGHT_PURPLE));
	}
}
