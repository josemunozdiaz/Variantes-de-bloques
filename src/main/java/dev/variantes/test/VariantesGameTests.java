package dev.variantes.test;

import dev.variantes.ModBlocks;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import java.util.Collections;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;

public class VariantesGameTests {
	private static void dropsItself(GameTestHelper helper, ModBlocks.Family family) {
		int x = 0;
		for (Block block : family.all()) {
			helper.assertTrue(block.asItem() != Items.AIR, "asItem() es AIR para " + block);
			BlockPos pos = new BlockPos(x++, 1, 1);
			if (block instanceof DoorBlock) {
				helper.setBlock(pos, block.defaultBlockState().setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
				helper.setBlock(pos.above(), block.defaultBlockState().setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
			} else {
				helper.setBlock(pos, block);
			}
			helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
			helper.assertItemEntityCountIs(block.asItem(), pos, 2.0, 1);
		}
		helper.succeed();
	}

	@GameTest public void packedIceDropsItself(GameTestHelper helper) { dropsItself(helper, ModBlocks.PACKED_ICE); }
	@GameTest public void snowDropsItself(GameTestHelper helper) { dropsItself(helper, ModBlocks.SNOW); }
	@GameTest public void calcitePillarDropsItself(GameTestHelper helper) { dropsItself(helper, ModBlocks.CALCITE_PILLAR); }

	@GameTest
	public void doubleSlabDropsTwo(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		Block slab = ModBlocks.PACKED_ICE.slab();
		helper.setBlock(pos, slab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE));
		helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
		helper.assertItemEntityCountIs(slab.asItem(), pos, 2.0, 2);
		helper.succeed();
	}

	// Una cuadrícula llena del bloque base no puede coincidir con dos recetas: la mesa elegiría una y la otra
	// quedaría imposible (por eso muros y losa de nieve van solo al cortapiedras).
	@GameTest
	public void noCraftingConflicts(GameTestHelper helper) {
		var recipes = helper.getLevel().recipeAccess().getRecipes();
		int[][] grids = {{3, 1}, {2, 2}, {3, 2}, {2, 3}};
		for (ModBlocks.Family f : ModBlocks.FAMILIES) {
			for (int[] g : grids) {
				CraftingInput input = CraftingInput.of(g[0], g[1],
						Collections.nCopies(g[0] * g[1], new ItemStack(f.base())));
				long matches = recipes.stream()
						.filter(h -> h.value() instanceof CraftingRecipe r && r.matches(input, helper.getLevel()))
						.count();
				helper.assertTrue(matches <= 1, matches + " recetas para " + g[0] + "x" + g[1] + " de " + f.prefix());
			}
		}
		helper.succeed();
	}
}
