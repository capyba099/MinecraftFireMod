package com.firemod.registry;

import com.firemod.MinecraftFireMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

public final class ModItems {
	public static final Item CHARRED_STICK = register("charred_stick", new Item(new Item.Properties()));
	public static final Item CHARRED_COAL = register("charred_coal", new Item(new Item.Properties()));
	public static final Item CHARRED_REMAINS = register("charred_remains", new Item(new Item.Properties()));

	private ModItems() {
	}

	public static void register() {
		ModBlocks.registerAshItems();
	}

	private static Item register(String name, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, MinecraftFireMod.id(name), item);
	}
}
