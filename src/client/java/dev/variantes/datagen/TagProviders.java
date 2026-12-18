package dev.variantes.datagen;

import dev.variantes.ModBlocks;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;

public final class TagProviders {
	private TagProviders() {}

	private static ResourceKey<Block> key(Block b) {
		return b.builtInRegistryHolder().key();
	}

	public static class Blocks extends FabricTagsProvider.BlockTagsProvider {
		public Blocks(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		protected void addTags(HolderLookup.Provider registries) {
			for (ModBlocks.Family f : ModBlocks.FAMILIES) {
				builder(BlockItemTags.DOORS).add(key(f.door()));
				builder(BlockItemTags.TRAPDOORS).add(key(f.trapdoor()));
				builder(BlockItemTags.FENCES).add(key(f.fence()));
				builder(BlockItemTags.FENCE_GATES).add(key(f.fenceGate()));
				builder(BlockItemTags.WALLS).add(key(f.wall()));
				builder(BlockItemTags.STAIRS).add(key(f.stairs()));
				builder(BlockItemTags.SLABS).add(key(f.slab()));
				var tool = f == ModBlocks.SNOW ? BlockTags.MINEABLE_WITH_SHOVEL : BlockTags.MINEABLE_WITH_PICKAXE;
				f.all().forEach(b -> builder(tool).add(key(b)));
			}
		}
	}

	public static class Items extends FabricTagsProvider.ItemTagsProvider {
		public Items(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries, Blocks blocks) {
			super(output, registries, blocks);
		}

		@Override
		protected void addTags(HolderLookup.Provider registries) {
			copy(BlockItemTags.DOORS);
			copy(BlockItemTags.TRAPDOORS);
			copy(BlockItemTags.FENCES);
			copy(BlockItemTags.FENCE_GATES);
			copy(BlockItemTags.WALLS);
			copy(BlockItemTags.STAIRS);
			copy(BlockItemTags.SLABS);
		}
	}
}
