package dev.variantes.datagen;

import dev.variantes.ModBlocks;
import dev.variantes.Variantes;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

public class ModelProvider extends FabricModelProvider {
	public ModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators g) {
		for (ModBlocks.Family f : ModBlocks.FAMILIES) {
			TextureMapping cube = TextureMapping.cube(new Material(f.texture()));
			// No se usa family()/fullBlock(): emitirian blockstate del bloque base vanilla.
			g.new BlockFamilyProvider(cube).stairs(f.stairs()).wall(f.wall()).fence(f.fence()).fenceGate(f.fenceGate());

			var bottom = ModelTemplates.SLAB_BOTTOM.create(f.slab(), cube, g.modelOutput);
			var top = ModelTemplates.SLAB_TOP.create(f.slab(), cube, g.modelOutput);
			var full = ModelTemplates.CUBE_ALL.create(
					Identifier.fromNamespaceAndPath(Variantes.MOD_ID, "block/" + f.prefix() + "_slab_double"), cube, g.modelOutput);
			g.blockStateOutput.accept(BlockModelGenerators.createSlab(f.slab(),
					BlockModelGenerators.plainVariant(bottom), BlockModelGenerators.plainVariant(top),
					BlockModelGenerators.plainVariant(full)));
			g.registerSimpleItemModel(f.slab(), bottom);

			g.createDoor(f.door());
			g.createOrientableTrapdoor(f.trapdoor());
		}
	}

	@Override
	public void generateItemModels(ItemModelGenerators g) {
	}
}
