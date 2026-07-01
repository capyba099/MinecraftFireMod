package com.firemod.event;

import com.firemod.fire.BurnProgressTracker;
import com.firemod.fire.CharTransformation;
import com.firemod.fire.ItemBurnTracker;
import com.firemod.registry.ModBlocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class FireEventHandler {
	private static final int ITEM_BURN_TICKS = 80;

	private FireEventHandler() {
	}

	public static void register() {
		ServerTickEvents.END_WORLD_TICK.register(world -> {
			if (world instanceof ServerLevel serverLevel) {
				BurnProgressTracker.tickWorld(serverLevel);
				tickItemBurning(serverLevel);
			}
		});

		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			if (world.isClientSide) {
				return InteractionResult.PASS;
			}

			if (player.getItemInHand(hand).is(Items.FLINT_AND_STEEL)) {
				BlockPos pos = hitResult.getBlockPos();
				BlockState target = world.getBlockState(pos);
				BlockPos firePos = target.isSolidRender(world, pos) ? pos.above() : pos;

				if (world.isEmptyBlock(firePos) && RealisticFirePlacement.canPlace(world, firePos)) {
					world.setBlock(firePos, ModBlocks.REALISTIC_FIRE.defaultBlockState(), 11);
					world.playSound(null, firePos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f, world.random.nextFloat() * 0.4f + 0.8f);
					if (!player.getAbilities().instabuild) {
						EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
						player.getItemInHand(hand).hurtAndBreak(1, player, slot);
					}
					return InteractionResult.SUCCESS;
				}
			}
			return InteractionResult.PASS;
		});
	}

	private static void tickItemBurning(ServerLevel level) {
		for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(-30000000, level.getMinBuildHeight(), -30000000, 30000000, level.getMaxBuildHeight(), 30000000))) {
			if (!entity.isAlive() || entity.getItem().isEmpty()) {
				ItemBurnTracker.clear(entity);
				continue;
			}

			if (!CharTransformation.isBurnableItem(entity.getItem())) {
				ItemBurnTracker.clear(entity);
				continue;
			}

			if (!isInFireZone(level, entity)) {
				ItemBurnTracker.clear(entity);
				continue;
			}

			ItemBurnTracker.increment(entity);
			entity.setRemainingFireTicks(Math.max(entity.getRemainingFireTicks(), 20));
			entity.hurtMarked = true;

			if (ItemBurnTracker.get(entity) >= ITEM_BURN_TICKS) {
				entity.setItem(CharTransformation.getCharredStack(entity.getItem()));
				ItemBurnTracker.clear(entity);
				entity.clearFire();
			}
		}

		ItemBurnTracker.cleanup();
	}

	private static boolean isInFireZone(Level level, ItemEntity entity) {
		BlockPos pos = entity.blockPosition();
		for (BlockPos check : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 1, 1))) {
			BlockState state = level.getBlockState(check);
			if (state.is(Blocks.FIRE) || state.is(ModBlocks.REALISTIC_FIRE) || state.is(Blocks.LAVA) || state.is(Blocks.SOUL_FIRE)) {
				return true;
			}
		}
		return entity.isOnFire();
	}

	private static final class RealisticFirePlacement {
		static boolean canPlace(Level level, BlockPos pos) {
			BlockState below = level.getBlockState(pos.below());
			return com.firemod.block.RealisticFireBlock.canSurviveOnBlock(below);
		}
	}
}
