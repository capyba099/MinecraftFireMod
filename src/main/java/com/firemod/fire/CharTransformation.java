package com.firemod.fire;

import com.firemod.registry.ModBlocks;
import com.firemod.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class CharTransformation {
	private static final Map<Block, Block> BLOCK_TO_CHAR = new HashMap<>();
	private static final Map<Item, ItemStack> ITEM_TO_CHAR = new HashMap<>();

	private CharTransformation() {
	}

	public static void init() {
		registerBlock(Blocks.OAK_PLANKS, ModBlocks.CHARRED_OAK_PLANKS);
		registerBlock(Blocks.OAK_LOG, ModBlocks.CHARRED_OAK_LOG);
		registerBlock(Blocks.OAK_WOOD, ModBlocks.CHARRED_OAK_LOG);
		registerBlock(Blocks.STRIPPED_OAK_LOG, ModBlocks.CHARRED_OAK_LOG);
		registerBlock(Blocks.SPRUCE_PLANKS, ModBlocks.CHARRED_SPRUCE_PLANKS);
		registerBlock(Blocks.BIRCH_PLANKS, ModBlocks.CHARRED_BIRCH_PLANKS);
		registerBlock(Blocks.DARK_OAK_PLANKS, ModBlocks.CHARRED_GENERIC);
		registerBlock(Blocks.JUNGLE_PLANKS, ModBlocks.CHARRED_GENERIC);
		registerBlock(Blocks.ACACIA_PLANKS, ModBlocks.CHARRED_GENERIC);
		registerBlock(Blocks.MANGROVE_PLANKS, ModBlocks.CHARRED_GENERIC);
		registerBlock(Blocks.CHERRY_PLANKS, ModBlocks.CHARRED_GENERIC);
		registerBlock(Blocks.BAMBOO_PLANKS, ModBlocks.CHARRED_GENERIC);
		registerBlock(Blocks.CRAFTING_TABLE, ModBlocks.CHARRED_GENERIC);
		registerBlock(Blocks.BOOKSHELF, ModBlocks.CHARRED_GENERIC);
		registerBlock(Blocks.LADDER, ModBlocks.CHARRED_GENERIC);
		registerBlock(Blocks.OAK_FENCE, ModBlocks.CHARRED_GENERIC);
		registerBlock(Blocks.SPRUCE_FENCE, ModBlocks.CHARRED_GENERIC);
		registerBlock(Blocks.BIRCH_FENCE, ModBlocks.CHARRED_GENERIC);

		registerItem(Items.STICK, new ItemStack(ModItems.CHARRED_STICK));
		registerItem(Items.OAK_PLANKS, new ItemStack(ModBlocks.CHARRED_OAK_PLANKS));
		registerItem(Items.SPRUCE_PLANKS, new ItemStack(ModBlocks.CHARRED_SPRUCE_PLANKS));
		registerItem(Items.BIRCH_PLANKS, new ItemStack(ModBlocks.CHARRED_BIRCH_PLANKS));
		registerItem(Items.COAL, new ItemStack(ModItems.CHARRED_COAL));
		registerItem(Items.CHARCOAL, new ItemStack(ModItems.CHARRED_COAL));
	}

	private static void registerBlock(Block source, Block result) {
		BLOCK_TO_CHAR.put(source, result);
	}

	private static void registerItem(Item source, ItemStack result) {
		ITEM_TO_CHAR.put(source, result);
	}

	public static boolean canChar(BlockState state) {
		return BLOCK_TO_CHAR.containsKey(state.getBlock()) || isNaturallyFlammable(state);
	}

	private static boolean isNaturallyFlammable(BlockState state) {
		return state.is(BlockTags.LOGS)
			|| state.is(BlockTags.PLANKS)
			|| state.is(BlockTags.LEAVES)
			|| state.is(BlockTags.WOOL)
			|| state.is(BlockTags.WOOL_CARPETS)
			|| state.is(BlockTags.BAMBOO_BLOCKS)
			|| state.is(BlockTags.FENCES)
			|| state.is(BlockTags.WOODEN_STAIRS)
			|| state.is(BlockTags.WOODEN_SLABS)
			|| state.is(BlockTags.WOODEN_DOORS)
			|| state.is(BlockTags.WOODEN_TRAPDOORS)
			|| state.is(BlockTags.WOODEN_PRESSURE_PLATES)
			|| state.is(BlockTags.WOODEN_BUTTONS)
			|| state.is(BlockTags.WOODEN_FENCES);
	}

	public static Optional<BlockState> getCharredState(BlockState original) {
		Block result = BLOCK_TO_CHAR.get(original.getBlock());
		if (result != null) {
			return Optional.of(result.defaultBlockState());
		}
		if (isNaturallyFlammable(original)) {
			return Optional.of(ModBlocks.CHARRED_GENERIC.defaultBlockState());
		}
		return Optional.empty();
	}

	public static boolean charBlock(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
		BlockState original = level.getBlockState(pos);
		Optional<BlockState> charred = getCharredState(original);
		if (charred.isPresent()) {
			level.setBlock(pos, charred.get(), Block.UPDATE_ALL);
			return true;
		}
		return false;
	}

	public static ItemStack getCharredStack(ItemStack original) {
		ItemStack mapped = ITEM_TO_CHAR.get(original.getItem());
		if (mapped != null) {
			ItemStack result = mapped.copy();
			result.setCount(original.getCount());
			return result;
		}

		Item item = original.getItem();
		ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
		if (id != null && (id.getPath().contains("planks") || id.getPath().contains("log") || id.getPath().contains("wood"))) {
			return new ItemStack(ModBlocks.CHARRED_GENERIC.asItem(), original.getCount());
		}

		if (original.is(net.minecraft.tags.ItemTags.LOGS) || original.is(net.minecraft.tags.ItemTags.PLANKS)) {
			return new ItemStack(ModBlocks.CHARRED_GENERIC.asItem(), original.getCount());
		}

		return new ItemStack(ModItems.CHARRED_REMAINS, original.getCount());
	}

	public static boolean isBurnableItem(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		Item item = stack.getItem();
		if (ITEM_TO_CHAR.containsKey(item)) {
			return true;
		}
		ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
		if (id == null) {
			return false;
		}
		String path = id.getPath();
		return stack.is(net.minecraft.tags.ItemTags.LOGS)
			|| stack.is(net.minecraft.tags.ItemTags.PLANKS)
			|| path.contains("wool")
			|| path.contains("paper")
			|| path.contains("book")
			|| item == Items.STICK;
	}
}
