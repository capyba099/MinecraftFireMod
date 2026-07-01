package com.firemod.registry;

import com.firemod.MinecraftFireMod;
import com.firemod.block.CharredWoodBlock;
import com.firemod.block.RealisticFireBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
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

	public static final Block CHARRED_OAK_PLANKS = registerCharred("charred_oak_planks", MapColor.COLOR_BLACK);
	public static final Block CHARRED_OAK_LOG = registerCharred("charred_oak_log", MapColor.COLOR_BLACK);
	public static final Block CHARRED_SPRUCE_PLANKS = registerCharred("charred_spruce_planks", MapColor.COLOR_BLACK);
	public static final Block CHARRED_BIRCH_PLANKS = registerCharred("charred_birch_planks", MapColor.COLOR_BROWN);
	public static final Block CHARRED_GENERIC = registerCharred("charred_generic", MapColor.COLOR_GRAY);

	private ModBlocks() {
	}

	public static void register() {
	}

	private static Block register(String name, Block block) {
		return Registry.register(BuiltInRegistries.BLOCK, MinecraftFireMod.id(name), block);
	}

	private static Block registerCharred(String name, MapColor color) {
		return register(name, new CharredWoodBlock(BlockBehaviour.Properties.of()
			.mapColor(color)
			.strength(1.5f, 2.0f)
			.sound(SoundType.WOOD)
			.ignitedByLava()));
	}
}
