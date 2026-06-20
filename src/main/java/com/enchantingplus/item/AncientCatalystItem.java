package com.enchantingplus.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * The Ancient Catalyst — a rare end-game item. While held in the offhand at an anvil it lifts the
 * vanilla "Too Expensive!" level cap, revealing and allowing the true XP cost (see
 * {@code AnvilScreenHandlerMixin} and the client {@code AnvilScreenMixin}). It is consumed only when
 * such an operation actually completes, and changes nothing else about anvil mechanics.
 */
public class AncientCatalystItem extends Item {

	public AncientCatalystItem(Settings settings) {
		super(settings);
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("item.enchantingplus.ancient_catalyst.tooltip.1").formatted(Formatting.GRAY));
		tooltip.add(Text.translatable("item.enchantingplus.ancient_catalyst.tooltip.2").formatted(Formatting.GOLD));
	}
}
