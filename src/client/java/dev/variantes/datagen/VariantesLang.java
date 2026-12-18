package dev.variantes.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

/** Traducciones de los 21 bloques de variantes y de la pestaña creativa. */
public final class VariantesLang {
    private VariantesLang() {
    }

    private static final String[] PREFIXES = {"packed_ice", "snow", "calcite_pillar"};
    private static final String[] SUFFIXES = {"_door", "_trapdoor", "_fence", "_fence_gate", "_wall", "_stairs", "_slab"};

    private static final String[] EN_PREFIXES = {"Packed Ice", "Snow", "Calcite Pillar"};
    private static final String[] EN_NAMES = {"Door", "Trapdoor", "Fence", "Fence Gate", "Wall", "Stairs", "Slab"};

    private static final String[] ES_PREFIXES = {"de hielo compacto", "de nieve", "de pilar de calcita"};
    private static final String[] ES_NAMES = {"Puerta", "Trampilla", "Valla", "Portón", "Muro", "Escaleras", "Losa"};

    public static class EnUs extends FabricLanguageProvider {
        public EnUs(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder b) {
            for (int p = 0; p < PREFIXES.length; p++) {
                for (int s = 0; s < SUFFIXES.length; s++) {
                    b.add("block.variantes." + PREFIXES[p] + SUFFIXES[s], EN_PREFIXES[p] + " " + EN_NAMES[s]);
                }
            }
            b.add("itemGroup.variantes.main", "Block Variants");
        }
    }

    public static class EsCl extends FabricLanguageProvider {
        public EsCl(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, "es_cl", registries);
        }

        @Override
        public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder b) {
            for (int p = 0; p < PREFIXES.length; p++) {
                for (int s = 0; s < SUFFIXES.length; s++) {
                    b.add("block.variantes." + PREFIXES[p] + SUFFIXES[s], ES_NAMES[s] + " " + ES_PREFIXES[p]);
                }
            }
            b.add("itemGroup.variantes.main", "Variantes de bloques");
        }
    }
}
