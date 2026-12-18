package dev.variantes.datagen;

import dev.variantes.ModBlocks;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;

public class LootProvider extends FabricBlockLootSubProvider {
	public LootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		for (ModBlocks.Family f : ModBlocks.FAMILIES) {
			add(f.door(), createDoorTable(f.door()));
			add(f.slab(), createSlabItemTable(f.slab()));
			dropSelf(f.trapdoor());
			dropSelf(f.fence());
			dropSelf(f.fenceGate());
			dropSelf(f.wall());
			dropSelf(f.stairs());
		}
	}
}
