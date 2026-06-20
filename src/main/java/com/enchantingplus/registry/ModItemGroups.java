package com.enchantingplus.registry;

import com.enchantingplus.EnchantingPlus;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;

/**
 * A dedicated creative tab holding every item the mod adds. Using our own group avoids guessing
 * where items "belong" in the vanilla tabs and keeps everything discoverable in one place.
 */
public final class ModItemGroups {

	private ModItemGroups() {}

	public static final RegistryKey<ItemGroup> GROUP_KEY =
			RegistryKey.of(RegistryKeys.ITEM_GROUP, EnchantingPlus.id("general"));

	public static void register() {
		ItemGroup group = ItemGroup.create(ItemGroup.Row.TOP, 0)
				.displayName(Text.translatable("itemGroup.enchantingplus.general"))
				.icon(() -> new ItemStack(ModItems.ENCHANTMENT_LENS))
				.entries((displayContext, entries) -> {
					entries.add(ModItems.ENCHANTMENT_LENS);
					entries.add(ModItems.CATALYST);
					entries.add(ModItems.FOCUS_CATALYST);
					entries.add(ModItems.ANCIENT_CATALYST);
					// Show a sample of each brewed tier so the potions are discoverable.
					entries.add(luckyPotion(Items.POTION, ModPotions.LUCKY_ENCHANTER_1));
					entries.add(luckyPotion(Items.POTION, ModPotions.LUCKY_ENCHANTER_2));
					entries.add(luckyPotion(Items.POTION, ModPotions.LUCKY_ENCHANTER_3));
					entries.add(luckyPotion(Items.SPLASH_POTION, ModPotions.LUCKY_ENCHANTER_3));
				})
				.build();

		Registry.register(Registries.ITEM_GROUP, GROUP_KEY, group);
	}

	/** Builds a potion-item stack carrying the given Lucky Enchanter potion contents. */
	private static ItemStack luckyPotion(net.minecraft.item.Item potionItem,
										 net.minecraft.registry.entry.RegistryEntry<net.minecraft.potion.Potion> potion) {
		ItemStack stack = new ItemStack(potionItem);
		stack.set(DataComponentTypes.POTION_CONTENTS, new PotionContentsComponent(potion));
		return stack;
	}
}
