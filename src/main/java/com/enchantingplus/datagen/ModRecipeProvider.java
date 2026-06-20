package com.enchantingplus.datagen;

import com.enchantingplus.registry.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.data.server.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

/**
 * Generates the mod's crafting recipes.
 *
 * <pre>
 *   Catalyst             Enchantment Lens
 *   L L L  L=Lapis        C G C  C=Catalyst
 *   L A L  A=Amethyst     G L G  G=Glass Pane
 *   L L L                 C G C  L=Lapis Lazuli
 * </pre>
 */
public class ModRecipeProvider extends FabricRecipeProvider {

	public ModRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
		super(output, registriesFuture);
	}

	@Override
	public void generate(RecipeExporter exporter) {
		// Catalyst: amethyst shard ringed by lapis.
		ShapedRecipeJsonBuilder.create(RecipeCategory.MISC, ModItems.CATALYST)
				.pattern("LLL")
				.pattern("LAL")
				.pattern("LLL")
				.input('L', Items.LAPIS_LAZULI)
				.input('A', Items.AMETHYST_SHARD)
				.criterion(hasItem(Items.AMETHYST_SHARD), conditionsFromItem(Items.AMETHYST_SHARD))
				.offerTo(exporter);

		// Enchantment Lens: catalyst corners, glass-pane edges, lapis core.
		ShapedRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.ENCHANTMENT_LENS)
				.pattern("CGC")
				.pattern("GLG")
				.pattern("CGC")
				.input('C', ModItems.CATALYST)
				.input('G', Items.GLASS_PANE)
				.input('L', Items.LAPIS_LAZULI)
				.criterion(hasItem(ModItems.CATALYST), conditionsFromItem(ModItems.CATALYST))
				.offerTo(exporter);

		// Focus Catalyst: a ring of catalysts around a diamond core.
		ShapedRecipeJsonBuilder.create(RecipeCategory.MISC, ModItems.FOCUS_CATALYST)
				.pattern("CCC")
				.pattern("CDC")
				.pattern("CCC")
				.input('C', ModItems.CATALYST)
				.input('D', Items.DIAMOND)
				.criterion(hasItem(ModItems.CATALYST), conditionsFromItem(ModItems.CATALYST))
				.offerTo(exporter);
	}
}
