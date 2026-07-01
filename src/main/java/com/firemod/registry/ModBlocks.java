package com.firemod.registry;

import com.firemod.MinecraftFireMod;
import com.firemod.block.AshBlock;
import com.firemod.block.AshLayerBlock;
import com.firemod.block.RealisticFireBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
	public static final Block REALISTIC_FIRE = register(
		"realistic_fire",
		new RealisticFireBlock(BlockBehaviour.Properties.of()
			.noOcclusion()
			.instabreak()
			.lightLevel(state -> RealisticFireBlock.getLightLevel(state))
			.replaceable()
			.noCollission()
			.isValidSpawn(Blocks::never)
			.isRedstoneConductor(Blocks::never)
			.isSuffocating(Blocks::never)
			.isViewBlocking(Blocks::never)
			.ignitedByLava(),
			1.0f)
	);

	public static final Block ASH = register(
		"ash",
		new AshBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_LIGHT_GRAY)
			.strength(0.4f)
			.sound(SoundType.SAND)
			.noOcclusion())
	);

	public static final Block ASH_LAYER = register(
		"ash_layer",
		new AshLayerBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_LIGHT_GRAY)
			.strength(0.2f)
			.sound(SoundType.SAND)
			.noCollission()
			.noOcclusion()
			.replaceable())
	);

	private ModBlocks() {
	}

	public static void register() {
		CharredBlockRegistry.bootstrap();
	}

	private static Block register(String name, Block block) {
		return Registry.register(BuiltInRegistries.BLOCK, MinecraftFireMod.id(name), block);
	}

	static void registerAshItems() {
		registerBlockItem("ash", ASH);
	}

	private static void registerBlockItem(String name, Block block) {
		Registry.register(
			BuiltInRegistries.ITEM,
			MinecraftFireMod.id(name),
			new BlockItem(block, new Item.Properties())
		);
	}
}
