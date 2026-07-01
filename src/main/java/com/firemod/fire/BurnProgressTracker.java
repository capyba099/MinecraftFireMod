package com.firemod.fire;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class BurnProgressTracker {
	private static final Map<ServerLevel, Map<BlockPos, BurnEntry>> BURN_DATA = new ConcurrentHashMap<>();
	private static final int HEAT_PER_TICK_SMOLDER = 1;
	private static final int HEAT_PER_TICK_FLAME = 3;
	private static final int HEAT_TO_CHAR = 120;

	private BurnProgressTracker() {
	}

	public record BurnEntry(int heat, int stage) {
		public BurnEntry addHeat(int amount) {
			int newHeat = heat + amount;
			int newStage = stage;
			if (newHeat >= 30 && stage < 1) {
				newStage = 1;
			}
			if (newHeat >= 70 && stage < 2) {
				newStage = 2;
			}
			return new BurnEntry(newHeat, newStage);
		}

		public boolean isCharred() {
			return heat >= HEAT_TO_CHAR;
		}
	}

	public static void tickAdjacentFuel(ServerLevel level, BlockPos firePos, int fireStage) {
		if (fireStage <= 0) {
			return;
		}

		int heat = fireStage == 1 ? HEAT_PER_TICK_SMOLDER : HEAT_PER_TICK_FLAME;
		for (BlockPos offset : BlockPos.betweenClosed(firePos.offset(-1, -1, -1), firePos.offset(1, 1, 1))) {
			if (offset.equals(firePos)) {
				continue;
			}
			BlockState state = level.getBlockState(offset);
			if (!CharTransformation.canChar(state)) {
				continue;
			}
			applyHeat(level, offset, heat, fireStage);
		}
	}

	public static void applyHeat(ServerLevel level, BlockPos pos, int heat, int sourceStage) {
		Map<BlockPos, BurnEntry> worldData = BURN_DATA.computeIfAbsent(level, k -> new ConcurrentHashMap<>());
		BurnEntry entry = worldData.getOrDefault(pos, new BurnEntry(0, 0));
		entry = entry.addHeat(heat);
		worldData.put(pos, entry);

		if (entry.isCharred()) {
			CharTransformation.charBlock(level, pos);
			worldData.remove(pos);
			return;
		}

		if (entry.stage() >= 2 && level.getBlockState(pos.above()).isAir()) {
			level.setBlock(pos.above(), com.firemod.registry.ModBlocks.REALISTIC_FIRE.defaultBlockState(), Block.UPDATE_ALL);
		}
	}

	public static void tickWorld(ServerLevel level) {
		Map<BlockPos, BurnEntry> worldData = BURN_DATA.get(level);
		if (worldData == null || worldData.isEmpty()) {
			return;
		}

		Iterator<Map.Entry<BlockPos, BurnEntry>> iterator = worldData.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<BlockPos, BurnEntry> entry = iterator.next();
			BlockPos pos = entry.getKey();
			if (level.getBlockState(pos).isAir()) {
				iterator.remove();
			}
		}
	}

	public static int getBurnStage(ServerLevel level, BlockPos pos) {
		Map<BlockPos, BurnEntry> worldData = BURN_DATA.get(level);
		if (worldData == null) {
			return 0;
		}
		BurnEntry entry = worldData.get(pos);
		return entry == null ? 0 : entry.stage();
	}

	public static void clear(ServerLevel level) {
		BURN_DATA.remove(level);
	}
}
