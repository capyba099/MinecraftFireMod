package com.firemod.fire;

import com.firemod.registry.CharredBlockRegistry;
import com.firemod.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class CharTransformation {
	private static final Map<Item, ItemStack> ITEM_TO_CHAR = new HashMap<>();

	private CharTransformation() {
	}

	public static void init() {
		registerItem(Items.STICK, new ItemStack(ModItems.CHARRED_STICK));
		registerItem(Items.COAL, new ItemStack(ModItems.CHARRED_COAL));
		registerItem(Items.CHARCOAL, new ItemStack(ModItems.CHARRED_COAL));

		CharredBlockRegistry.sourceToCharMap().forEach((source, charred) -> {
			Item sourceItem = source.asItem();
			if (sourceItem != Items.AIR) {
				registerItem(sourceItem, new ItemStack(charred));
			}
		});
	}

	private static void registerItem(Item source, ItemStack result) {
		ITEM_TO_CHAR.put(source, result);
	}

	public static boolean canChar(BlockState state) {
		return CharredBlockRegistry.getCharredBlock(state.getBlock()) != null || isNaturallyFlammable(state);
	}

	public static boolean isNaturallyFlammable(BlockState state) {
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
		Block result = CharredBlockRegistry.getCharredBlock(original.getBlock());
		if (result != null) {
			return Optional.of(result.defaultBlockState());
		}
		return Optional.empty();
	}

	public static boolean charBlock(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
		BlockState original = level.getBlockState(pos);
		Optional<BlockState> charred = getCharredState(original);
		if (charred.isPresent()) {
			level.setBlock(pos, charred.get(), Block.UPDATE_ALL);
			AshSpawnHelper.onBlockCharred(level, pos);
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

		ResourceLocation id = BuiltInRegistries.ITEM.getKey(original.getItem());
		if (id != null) {
			Block sourceBlock = BuiltInRegistries.BLOCK.get(id);
			Block charred = CharredBlockRegistry.getCharredBlock(sourceBlock);
			if (charred != null) {
				return new ItemStack(charred, original.getCount());
			}
		}

		return new ItemStack(ModItems.CHARRED_REMAINS, original.getCount());
	}

	public static boolean isBurnableItem(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		if (ITEM_TO_CHAR.containsKey(stack.getItem())) {
			return true;
		}
		ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
		if (id == null) {
			return false;
		}
		String path = id.getPath();
		return stack.is(net.minecraft.tags.ItemTags.LOGS)
			|| stack.is(net.minecraft.tags.ItemTags.PLANKS)
			|| path.contains("wool")
			|| path.contains("paper")
			|| path.contains("book")
			|| stack.getItem() == Items.STICK;
	}
}
