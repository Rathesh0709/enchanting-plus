package com.enchantingplus.registry;

import com.enchantingplus.EnchantingPlus;
import com.enchantingplus.config.EnchantingPlusConfig;
import com.enchantingplus.item.AncientCatalystItem;
import com.enchantingplus.item.CatalystItem;
import com.enchantingplus.item.EnchantmentLensItem;
import com.enchantingplus.item.FocusCatalystItem;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

/**
 * Item registration. Durability comes from {@link EnchantingPlusConfig} (loaded before this class)
 * so nothing is hardcoded at the registration site.
 *
 * <p>The Lucky Enchanter brews are no longer items — they are brewed vanilla potions (see
 * {@code ModPotions}/{@code ModBrewing}). The {@link #CATALYST} is the magical brewing ingredient
 * and also the core component of the Enchantment Lens recipe.
 */
public final class ModItems {

	private ModItems() {}

	private static final EnchantingPlusConfig CONFIG = EnchantingPlusConfig.get();

	/** Enchantment Lens — uncommon, durable, single-stack, permanent enchant glint. */
	public static final Item ENCHANTMENT_LENS = register("enchantment_lens",
			new EnchantmentLensItem(new Item.Settings()
					.maxDamage(CONFIG.lensDurability)
					.rarity(Rarity.UNCOMMON)
					.component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true)));

	/**
	 * Catalyst — amethyst bound in lapis. Serves as a brewing ingredient, a crafting component, and a
	 * reusable enchanting fuel that carries {@link CatalystItem#maxCharges()} charges by default.
	 */
	public static final Item CATALYST = register("catalyst",
			new CatalystItem(new Item.Settings()
					.rarity(Rarity.UNCOMMON)
					.component(com.enchantingplus.registry.ModComponents.CHARGES, CatalystItem.maxCharges())));

	/** Focus Catalyst — forces all enchanting offers to maximum tier; consumed on enchant. */
	public static final Item FOCUS_CATALYST = register("focus_catalyst",
			new FocusCatalystItem(new Item.Settings()
					.rarity(Rarity.RARE)
					.maxCount(16)
					.component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true)));

	/** Ancient Catalyst — lifts the anvil "Too Expensive!" cap from the offhand; not craftable. */
	public static final Item ANCIENT_CATALYST = register("ancient_catalyst",
			new AncientCatalystItem(new Item.Settings()
					.rarity(Rarity.EPIC)
					.maxCount(1)
					.component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true)));

	private static Item register(String name, Item item) {
		return Registry.register(Registries.ITEM, Identifier.of(EnchantingPlus.MOD_ID, name), item);
	}

	/** Forces class-load so the static fields register. Called from the main entrypoint. */
	public static void register() {
		EnchantingPlus.LOGGER.debug("Registered items.");
	}
}
