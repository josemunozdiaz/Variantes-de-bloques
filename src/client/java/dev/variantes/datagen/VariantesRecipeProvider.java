package dev.variantes.datagen;

import dev.variantes.ModBlocks;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

public class VariantesRecipeProvider extends FabricRecipeProvider {
	public VariantesRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries,
			BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				for (ModBlocks.Family f : ModBlocks.FAMILIES) {
					var base = f.base();
					var in = Ingredient.of(base);
					var has = has(base);
					var name = getHasName(base);
					doorBuilder(f.door(), in).unlockedBy(name, has).save(output);
					trapdoorBuilder(f.trapdoor(), in).unlockedBy(name, has).save(output);
					fenceBuilder(f.fence(), in).unlockedBy(name, has).save(output);
					fenceGateBuilder(f.fenceGate(), in).unlockedBy(name, has).save(output);
					stairBuilder(f.stairs(), in).unlockedBy(name, has).save(output);
					// muro y losa de nieve solo en cortapiedras: en mesa chocan con trampilla (###/###) y capas de nieve (###)
					if (f != ModBlocks.SNOW) slab(RecipeCategory.BUILDING_BLOCKS, f.slab(), base);
					stonecutterResultFromBase(RecipeCategory.DECORATIONS, f.wall(), base);
					stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, f.stairs(), base);
					stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, f.slab(), base, 2);
				}
			}
		};
	}

	@Override
	public String getName() {
		return "Variantes recipes";
	}
}
