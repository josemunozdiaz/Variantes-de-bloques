package dev.variantes.test;

import dev.variantes.ModBlocks;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.item.Items;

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
}
