package com.firemod.block.entity;

import com.firemod.fire.BurnProgressTracker;
import com.firemod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.entity.BlockEntity;

public class RealisticFireBlockEntity extends BlockEntity {
	private static final int SMOLDER_TICKS = 60;
	private static final int FLAME_TICKS = 40;

	private int ignitionTicks;
	private int stage;

	public RealisticFireBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.REALISTIC_FIRE, pos, state);
	}

	public void resetIgnition() {
		ignitionTicks = 0;
		stage = 0;
	}

	public int getStage() {
		return stage;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, RealisticFireBlockEntity entity) {
		if (level.isClientSide) {
			return;
		}
		entity.ignitionTicks++;
		int previousStage = entity.stage;
		if (entity.ignitionTicks < SMOLDER_TICKS) {
			entity.stage = 0;
		} else if (entity.ignitionTicks < SMOLDER_TICKS + FLAME_TICKS) {
			entity.stage = 1;
		} else {
			entity.stage = 2;
		}

		if (entity.stage != previousStage) {
			level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
		}

		if (level instanceof ServerLevel serverLevel) {
			entity.spawnParticles(serverLevel, pos);
			BurnProgressTracker.tickAdjacentFuel(serverLevel, pos, entity.stage);
		}
	}

	private void spawnParticles(ServerLevel level, BlockPos pos) {
		RandomSource random = level.random;
		double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
		double y = pos.getY() + 0.2 + random.nextDouble() * 0.5;
		double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4;

		if (stage == 0) {
			if (random.nextInt(3) == 0) {
				level.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0.0, 0.05, 0.0, 0.01);
			}
			if (random.nextInt(8) == 0) {
				level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.2, z, 1, 0.0, 0.02, 0.0, 0.005);
			}
		} else if (stage == 1) {
			level.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0.0, 0.04, 0.0, 0.015);
			if (random.nextInt(2) == 0) {
				level.sendParticles(ParticleTypes.FLAME, x, y + 0.3, z, 1, 0.0, 0.02, 0.0, 0.01);
			}
		} else {
			level.sendParticles(ParticleTypes.FLAME, x, y + 0.4, z, 2, 0.0, 0.03, 0.0, 0.02);
			if (random.nextInt(4) == 0) {
				level.sendParticles(ParticleTypes.LAVA, x, y + 0.1, z, 1, 0.0, 0.0, 0.0, 0.0);
			}
			if (random.nextInt(6) == 0) {
				level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.6, z, 1, 0.0, 0.05, 0.0, 0.01);
			}
		}
	}

	public void tickSpread(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
		if (stage < 2) {
			return;
		}
		int age = state.getValue(com.firemod.block.RealisticFireBlock.AGE);
		if (age > 12 && random.nextInt(4) == 0) {
			if (level instanceof ServerLevel serverLevel) {
				com.firemod.fire.AshSpawnHelper.onFireBurnedOut(serverLevel, pos);
			}
			level.removeBlock(pos, false);
		}
	}

	public boolean shouldBurnOut(BlockState state, RandomSource random) {
		return stage >= 2 && state.getValue(com.firemod.block.RealisticFireBlock.AGE) >= 15 && random.nextInt(10) == 0;
	}

	@Override
	protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("IgnitionTicks", ignitionTicks);
		tag.putInt("Stage", stage);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		ignitionTicks = tag.getInt("IgnitionTicks");
		stage = tag.getInt("Stage");
	}
}
