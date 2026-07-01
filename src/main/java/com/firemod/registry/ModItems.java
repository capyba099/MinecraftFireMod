package com.firemod.registry;

import com.firemod.MinecraftFireMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public final class ModItems {
	public static final Item CHARRED_STICK = register("charred_stick", new Item(new Item.Properties()));
	public static final Item CHARRED_COAL = register("charred_coal", new Item(new Item.Properties()));
	public static final Item CHARRED_REMAINS = register("charred_remains", new Item(new Item.Properties()));

	private ModItems() {
	}

	public static void register() {
		registerBlockItem(ModBlocks.CHARRED_OAK_PLANKS);
		registerBlockItem(ModBlocks.CHARRED_OAK_LOG);
		registerBlockItem(ModBlocks.CHARRED_SPRUCE_PLANKS);
		registerBlockItem(ModBlocks.CHARRED_BIRCH_PLANKS);
		registerBlockItem(ModBlocks.CHARRED_GENERIC);
	}

	private static void registerBlockItem(net.minecraft.world.level.block.Block block) {
		Registry.register(
			BuiltInRegistries.ITEM,
			MinecraftFireMod.id(BuiltInRegistries.BLOCK.getKey(block).getPath()),
			new BlockItem(block, new Item.Properties())
		);
	}

	private static Item register(String name, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, MinecraftFireMod.id(name), item);
	}
}
