package dev.variantes.datagen;

import dev.variantes.ModBlocks;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;

public final class VariantesLang {
	private VariantesLang() {}

	// Mismo orden que Family.all(). Una familia sin entrada en MATERIALS hace fallar runDatagen (NPE), a propósito.
	private static final String[] EN = {"Door", "Trapdoor", "Fence", "Fence Gate", "Wall", "Stairs", "Slab"};
	private static final String[] ES = {"Puerta", "Trampilla", "Valla", "Portón", "Muro", "Escaleras", "Losa"};
	private static final Map<ModBlocks.Family, List<String>> MATERIALS = Map.of(
			ModBlocks.PACKED_ICE, List.of("Packed Ice", "de hielo compacto"),
			ModBlocks.SNOW, List.of("Snow", "de nieve"),
			ModBlocks.CALCITE_PILLAR, List.of("Calcite Pillar", "de pilar de calcita"));

	private static void blocks(FabricLanguageProvider.TranslationBuilder b, boolean es) {
		for (ModBlocks.Family f : ModBlocks.FAMILIES) {
			List<String> material = MATERIALS.get(f);
			List<Block> all = f.all();
			for (int i = 0; i < all.size(); i++) {
				b.add(all.get(i), es ? ES[i] + " " + material.get(1) : material.get(0) + " " + EN[i]);
			}
		}
	}

	public static class EnUs extends FabricLanguageProvider {
		public EnUs(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder b) {
			blocks(b, false);
			b.add("itemGroup.variantes.main", "Block Variants");
		}
	}

	public static class EsCl extends FabricLanguageProvider {
		public EsCl(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, "es_cl", registries);
		}

		@Override
		public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder b) {
			blocks(b, true);
			b.add("itemGroup.variantes.main", "Variantes de bloques");
		}
	}
}
