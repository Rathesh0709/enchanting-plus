package com.enchantingplus.datagen;

import com.enchantingplus.EnchantingPlus;
import com.enchantingplus.registry.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

/**
 * Generates the en_us translations. Kept in sync with the committed static lang file so the strings
 * are reproducible from code.
 */
public class ModLanguageProvider extends FabricLanguageProvider {

	public ModLanguageProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesLookup) {
		super(output, "en_us", registriesLookup);
	}

	@Override
	public void generateTranslations(RegistryWrapper.WrapperLookup lookup, TranslationBuilder b) {
		b.add(ModItems.ENCHANTMENT_LENS, "Enchantment Lens");
		b.add(ModItems.CATALYST, "Catalyst");
		b.add(ModItems.FOCUS_CATALYST, "Focus Catalyst");
		b.add(ModItems.ANCIENT_CATALYST, "Ancient Catalyst");

		b.add("item.enchantingplus.enchantment_lens.tooltip", "Hold in offhand at an enchanting table to reveal all enchantments.");
		b.add("item.enchantingplus.catalyst.charges", "Charges: %s/%s");
		b.add("item.enchantingplus.focus_catalyst.tooltip.1", "Concentrates magical energy.");
		b.add("item.enchantingplus.focus_catalyst.tooltip.2", "All enchantment offers become maximum tier.");
		b.add("item.enchantingplus.ancient_catalyst.tooltip.1", "Hold in your offhand while using an anvil.");
		b.add("item.enchantingplus.ancient_catalyst.tooltip.2", "Lifts the \"Too Expensive!\" limit.");

		b.add("effect.enchantingplus.lucky_enchanter", "Lucky");

		// Brewed-potion display names (vanilla builds these keys from the potion's base name).
		b.add("item.minecraft.potion.effect.lucky_enchanter", "Potion of Lucky Enchanter");
		b.add("item.minecraft.splash_potion.effect.lucky_enchanter", "Splash Potion of Lucky Enchanter");
		b.add("item.minecraft.lingering_potion.effect.lucky_enchanter", "Lingering Potion of Lucky Enchanter");
		b.add("item.minecraft.tipped_arrow.effect.lucky_enchanter", "Arrow of Lucky Enchanter");

		b.add("itemGroup.enchantingplus.general", "Enchanting Plus");

		b.add("screen.enchantingplus.reroll", "Reroll");
		b.add("screen.enchantingplus.reroll.tooltip", "Reroll enchantment offers (%s XP level(s)).");
		b.add("screen.enchantingplus.preview.title", "Enchantment Lens");
		b.add("screen.enchantingplus.preview.slot", "Option %s");
		b.add("screen.enchantingplus.preview.empty", "No enchantments available.");

		b.add("advancements.enchantingplus.better_odds.title", "Better Odds");
		b.add("advancements.enchantingplus.better_odds.description", "Reroll enchantment offers for the first time.");
		b.add("advancements.enchantingplus.arcane_vision.title", "Arcane Vision");
		b.add("advancements.enchantingplus.arcane_vision.description", "Reveal hidden enchantments with the Enchantment Lens.");
		b.add("advancements.enchantingplus.lucky_day.title", "Lucky Day");
		b.add("advancements.enchantingplus.lucky_day.description", "Gain the Lucky Enchanter effect.");
		b.add("advancements.enchantingplus.master_enchanter.title", "Master Enchanter");
		b.add("advancements.enchantingplus.master_enchanter.description", "Enchant an item while under the Lucky Enchanter effect.");
	}
}
