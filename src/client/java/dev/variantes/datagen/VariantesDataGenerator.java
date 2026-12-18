package dev.variantes.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class VariantesDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		FabricDataGenerator.Pack pack = generator.createPack();
		pack.addProvider(ModelProvider::new);
		pack.addProvider(VariantesRecipeProvider::new);
		pack.addProvider(LootProvider::new);
		TagProviders.Blocks blocks = pack.addProvider(TagProviders.Blocks::new);
		pack.addProvider((out, registries) -> new TagProviders.Items(out, registries, blocks));
		pack.addProvider(VariantesLang.EnUs::new);
		pack.addProvider(VariantesLang.EsCl::new);
	}
}
