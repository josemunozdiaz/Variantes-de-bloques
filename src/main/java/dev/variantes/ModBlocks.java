package dev.variantes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.data.BlockFamily;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
	public record Family(String prefix, Block base, Identifier texture,
			Block door, Block trapdoor, Block fence, Block fenceGate, Block wall, Block stairs, Block slab) {
		public List<Block> all() {
			return List.of(door, trapdoor, fence, fenceGate, wall, stairs, slab);
		}

		public BlockFamily blockFamily() {
			return new BlockFamily.Builder(base).door(door).trapdoor(trapdoor).fence(fence).fenceGate(fenceGate)
					.wall(wall).stairs(stairs).slab(slab).getFamily();
		}
	}

	public static final Family PACKED_ICE = family("packed_ice", Blocks.PACKED_ICE,
			Identifier.withDefaultNamespace("block/packed_ice"), BlockSoundSets.PACKED_ICE);
	public static final Family SNOW = family("snow", Blocks.SNOW_BLOCK,
			Identifier.withDefaultNamespace("block/snow"), BlockSoundSets.SNOW);
	public static final Family CALCITE_PILLAR = family("calcite_pillar", Blocks.CALCITE_PILLAR,
			Identifier.withDefaultNamespace("block/calcite_pillar_side"), BlockSoundSets.CALCITE);
	public static final List<Family> FAMILIES = List.of(PACKED_ICE, SNOW, CALCITE_PILLAR);

	public static final ResourceKey<CreativeModeTab> TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB,
			Identifier.fromNamespaceAndPath(Variantes.MOD_ID, "main"));

	private ModBlocks() {}

	static Family family(String prefix, Block base, Identifier texture, ResourceKey<BlockSoundSet> sound) {
		BlockSetType set = new BlockSetType(true, true, false, BlockSetType.PressurePlateSensitivity.EVERYTHING, sound,
				SoundEvents.IRON_DOOR_CLOSE, SoundEvents.IRON_DOOR_OPEN,
				SoundEvents.IRON_TRAPDOOR_CLOSE, SoundEvents.IRON_TRAPDOOR_OPEN,
				SoundEvents.STONE_PRESSURE_PLATE_CLICK_OFF, SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON,
				SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON);
		WoodType wood = new WoodType(prefix, set, sound, BlockSoundSets.HANGING_SIGN,
				SoundEvents.FENCE_GATE_CLOSE, SoundEvents.FENCE_GATE_OPEN);
		return new Family(prefix, base, texture,
				reg(prefix + "_door", p -> new DoorBlock(set, p), Properties.ofFullCopy(base).noOcclusion().pushReaction(PushReaction.POPPED)),
				reg(prefix + "_trapdoor", p -> new TrapDoorBlock(set, p), Properties.ofFullCopy(base).noOcclusion()),
				reg(prefix + "_fence", FenceBlock::new, Properties.ofFullCopy(base)),
				reg(prefix + "_fence_gate", p -> new FenceGateBlock(wood, p), Properties.ofFullCopy(base)),
				reg(prefix + "_wall", WallBlock::new, Properties.ofFullCopy(base)),
				reg(prefix + "_stairs", p -> new StairBlock(base.defaultBlockState(), p), Properties.ofFullCopy(base)),
				reg(prefix + "_slab", SlabBlock::new, Properties.ofFullCopy(base)));
	}

	private static Block reg(String id, Function<Properties, Block> factory, Properties props) {
		Identifier key = Identifier.fromNamespaceAndPath(Variantes.MOD_ID, id);
		ResourceKey<Block> bk = ResourceKey.create(Registries.BLOCK, key);
		ResourceKey<Item> ik = ResourceKey.create(Registries.ITEM, key);
		Block block = Registry.register(BuiltInRegistries.BLOCK, bk, factory.apply(props.setId(bk)));
		Item.Properties ip = new Item.Properties().setId(ik).useBlockDescriptionPrefix();
		BlockItem item = block instanceof DoorBlock ? new DoubleHighBlockItem(block, ip) : new BlockItem(block, ip);
		Registry.register(BuiltInRegistries.ITEM, ik, item);
		item.registerBlocks(Item.BY_BLOCK, item); // BlockItem ctor no rellena BY_BLOCK; sin esto asItem() = AIR
		return block;
	}

	public static void init() {
		List<Block> all = new ArrayList<>();
		FAMILIES.forEach(f -> all.addAll(f.all()));
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB, FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.variantes.main"))
				.icon(() -> new ItemStack(PACKED_ICE.door()))
				.displayItems((params, out) -> all.forEach(out::accept))
				.build());
	}
}
