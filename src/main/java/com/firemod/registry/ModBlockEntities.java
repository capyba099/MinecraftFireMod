package com.firemod.registry;

import com.firemod.MinecraftFireMod;
import com.firemod.block.entity.RealisticFireBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
	public static BlockEntityType<RealisticFireBlockEntity> REALISTIC_FIRE;

	private ModBlockEntities() {
	}

	public static void register() {
		REALISTIC_FIRE = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			MinecraftFireMod.id("realistic_fire"),
			FabricBlockEntityTypeBuilder.create(RealisticFireBlockEntity::new, ModBlocks.REALISTIC_FIRE).build()
		);
	}
}
