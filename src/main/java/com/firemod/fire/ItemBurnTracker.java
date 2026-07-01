package com.firemod.fire;

import net.minecraft.world.entity.item.ItemEntity;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ItemBurnTracker {
	private static final Map<Integer, Integer> BURN_TICKS = new ConcurrentHashMap<>();

	private ItemBurnTracker() {
	}

	public static int get(ItemEntity entity) {
		return BURN_TICKS.getOrDefault(entity.getId(), 0);
	}

	public static void set(ItemEntity entity, int ticks) {
		if (ticks <= 0) {
			BURN_TICKS.remove(entity.getId());
		} else {
			BURN_TICKS.put(entity.getId(), ticks);
		}
	}

	public static void increment(ItemEntity entity) {
		set(entity, get(entity) + 1);
	}

	public static void clear(ItemEntity entity) {
		BURN_TICKS.remove(entity.getId());
	}

	public static void cleanup() {
		Iterator<Map.Entry<Integer, Integer>> iterator = BURN_TICKS.entrySet().iterator();
		while (iterator.hasNext()) {
			if (iterator.next().getValue() <= 0) {
				iterator.remove();
			}
		}
	}
}
