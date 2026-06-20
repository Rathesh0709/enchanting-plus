package com.enchantingplus.registry;

import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import net.minecraft.recipe.Ingredient;

/**
 * Registers the brewing-stand recipes for the three Lucky Enchanter tiers:
 *
 * <ul>
 *   <li><b>Awkward Potion + Catalyst</b> -> Lucky Enchanter I</li>
 *   <li><b>Lucky Enchanter I + Focus Catalyst</b> -> Lucky Enchanter II</li>
 *   <li><b>Lucky Enchanter II + Focus Catalyst</b> -> Lucky Enchanter III</li>
 *   <li><b>Any tier + Redstone</b> -> its extended-duration ("long") variant</li>
 * </ul>
 *
 * Each recipe is registered for the regular, splash, and lingering potion forms automatically, so
 * Gunpowder -> Splash (and Dragon's Breath -> Lingering) conversion works for every tier with no extra
 * recipes.
 */
public final class ModBrewing {

	private ModBrewing() {}

	public static void register() {
		FabricBrewingRecipeRegistryBuilder.BUILD.register(builder -> {
			Ingredient catalyst = Ingredient.ofItems(ModItems.CATALYST);
			Ingredient focus = Ingredient.ofItems(ModItems.FOCUS_CATALYST);
			Ingredient redstone = Ingredient.ofItems(Items.REDSTONE);

			// Tier progression.
			builder.registerPotionRecipe(Potions.AWKWARD, catalyst, ModPotions.LUCKY_ENCHANTER_1);
			builder.registerPotionRecipe(ModPotions.LUCKY_ENCHANTER_1, focus, ModPotions.LUCKY_ENCHANTER_2);
			builder.registerPotionRecipe(ModPotions.LUCKY_ENCHANTER_2, focus, ModPotions.LUCKY_ENCHANTER_3);

			// Redstone extends each tier's duration.
			builder.registerPotionRecipe(ModPotions.LUCKY_ENCHANTER_1, redstone, ModPotions.LUCKY_ENCHANTER_1_LONG);
			builder.registerPotionRecipe(ModPotions.LUCKY_ENCHANTER_2, redstone, ModPotions.LUCKY_ENCHANTER_2_LONG);
			builder.registerPotionRecipe(ModPotions.LUCKY_ENCHANTER_3, redstone, ModPotions.LUCKY_ENCHANTER_3_LONG);
		});
	}
}
