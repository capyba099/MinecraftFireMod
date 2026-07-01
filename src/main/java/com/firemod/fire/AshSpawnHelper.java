package com.firemod.fire;

import com.firemod.registry.ModBlocks;
import com.firemod.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class AshSpawnHelper {
	private AshSpawnHelper() {
	}

	public static void onBlockCharred(Level level, BlockPos pos) {
		if (level.isClientSide) {
			return;
		}
		placeAshLayer((ServerLevel) level, pos.above(), 1);
		spawnAshParticles((ServerLevel) level, pos);
	}

	public static void onFireBurnedOut(ServerLevel level, BlockPos pos) {
		placeAshLayer(level, pos, 2);
		spawnAshBurst(level, pos);
	}

	public static void placeAshLayer(ServerLevel level, BlockPos pos, int amount) {
		if (amount <= 0) {
			return;
		}
		BlockState current = level.getBlockState(pos);
		if (current.isAir()) {
			level.setBlock(pos, ModBlocks.ASH_LAYER.defaultBlockState().setValue(
				com.firemod.block.AshLayerBlock.LAYERS, Math.min(8, amount)
			), Block.UPDATE_ALL);
			return;
		}
		if (current.is(ModBlocks.ASH_LAYER)) {
			int layers = current.getValue(BlockStateProperties.LAYERS) + amount;
			if (layers >= 8) {
				level.setBlock(pos, ModBlocks.ASH.defaultBlockState(), Block.UPDATE_ALL);
			} else {
				level.setBlock(pos, current.setValue(BlockStateProperties.LAYERS, layers), Block.UPDATE_ALL);
			}
		}
	}

	public static void spawnAshParticles(ServerLevel level, BlockPos pos) {
		RandomSource random = level.random;
		ParticleOptions particle = ModParticles.ASH;
		for (int i = 0; i < 8; i++) {
			double x = pos.getX() + 0.2 + random.nextDouble() * 0.6;
			double y = pos.getY() + 0.8 + random.nextDouble() * 0.4;
			double z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
			level.sendParticles(particle, x, y, z, 1, 0.02, 0.04, 0.02, 0.01);
		}
	}

	public static void spawnAshBurst(ServerLevel level, BlockPos pos) {
		RandomSource random = level.random;
		ParticleOptions particle = ModParticles.ASH;
		for (int i = 0; i < 20; i++) {
			double x = pos.getX() + random.nextDouble();
			double y = pos.getY() + random.nextDouble() * 0.5;
			double z = pos.getZ() + random.nextDouble();
			level.sendParticles(particle, x, y, z, 1, 0.0, 0.08, 0.0, 0.02);
		}
	}
}
