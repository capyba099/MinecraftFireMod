package com.firemod.block;

import com.firemod.block.entity.RealisticFireBlockEntity;
import com.firemod.fire.CharTransformation;
import com.firemod.registry.ModBlockEntities;
import com.firemod.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class RealisticFireBlock extends BaseFireBlock implements EntityBlock {
	public static final MapCodec<RealisticFireBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
		instance.group(
			propertiesCodec(),
			RecordCodecBuilder.point(1.0f)
		).apply(instance, (properties, damage) -> new RealisticFireBlock(properties, damage))
	);

	public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 2);
	public static final IntegerProperty FRAME = IntegerProperty.create("frame", 0, 31);
	public static final IntegerProperty AGE = BlockStateProperties.AGE_15;
	public static final BooleanProperty NORTH = PipeBlock.NORTH;
	public static final BooleanProperty EAST = PipeBlock.EAST;
	public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
	public static final BooleanProperty WEST = PipeBlock.WEST;
	public static final BooleanProperty UP = PipeBlock.UP;

	private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0);

	public RealisticFireBlock(Properties properties, float fireDamage) {
		super(properties, fireDamage);
		registerDefaultState(stateDefinition.any()
			.setValue(STAGE, 0)
			.setValue(FRAME, 0)
			.setValue(AGE, 0)
			.setValue(NORTH, false)
			.setValue(EAST, false)
			.setValue(SOUTH, false)
			.setValue(WEST, false)
			.setValue(UP, false));
	}

	@Override
	public MapCodec<? extends BaseFireBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(STAGE, FRAME, AGE, NORTH, EAST, SOUTH, WEST, UP);
	}

	@Override
	protected boolean canBurn(BlockState state) {
		return CharTransformation.canChar(state);
	}

	public static int getLightLevel(BlockState state) {
		return switch (state.getValue(STAGE)) {
			case 0 -> 4;
			case 1 -> 10;
			default -> 15;
		};
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return canSurviveOnBlock(level.getBlockState(pos.below()));
	}

	public static boolean canSurviveOnBlock(BlockState below) {
		return below.isSolid() || below.is(ModBlocks.REALISTIC_FIRE);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		level.scheduleTick(pos, this, 30 + random.nextInt(10));

		BlockEntity blockEntity = level.getBlockEntity(pos);
		if (!(blockEntity instanceof RealisticFireBlockEntity fireEntity)) {
			return;
		}

		fireEntity.tickSpread(level, pos, state, random);

		int stage = fireEntity.getStage();
		int frame = (int) ((level.getGameTime() / 2L) % 32L);
		BlockState updated = state
			.setValue(STAGE, stage)
			.setValue(FRAME, frame)
			.setValue(AGE, Math.min(15, state.getValue(AGE) + (stage >= 2 ? 1 : 0)));

		updated = updateSideStates(level, pos, updated);
		if (updated != state) {
			level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
		}

		if (stage >= 2 && random.nextInt(3) == 0) {
			trySpread(level, pos, random);
		}

		if (fireEntity.shouldBurnOut(state, random)) {
			com.firemod.fire.AshSpawnHelper.onFireBurnedOut(level, pos);
			level.removeBlock(pos, false);
		}
	}

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		if (!level.isClientSide) {
			level.scheduleTick(pos, this, 30);
			BlockEntity blockEntity = level.getBlockEntity(pos);
			if (blockEntity instanceof RealisticFireBlockEntity fire) {
				fire.resetIgnition();
			}
		}
	}

	private static BlockState updateSideStates(Level level, BlockPos pos, BlockState state) {
		return state
			.setValue(NORTH, canBurnSide(level, pos.north()))
			.setValue(EAST, canBurnSide(level, pos.east()))
			.setValue(SOUTH, canBurnSide(level, pos.south()))
			.setValue(WEST, canBurnSide(level, pos.west()))
			.setValue(UP, canBurnSide(level, pos.above()));
	}

	private static boolean canBurnSide(Level level, BlockPos neighbor) {
		return CharTransformation.canChar(level.getBlockState(neighbor));
	}

	private void trySpread(ServerLevel level, BlockPos origin, RandomSource random) {
		BlockPos target = origin.offset(
			random.nextInt(3) - 1,
			random.nextInt(3) - 1,
			random.nextInt(3) - 1
		);

		if (target.equals(origin) || !level.isEmptyBlock(target)) {
			return;
		}

		if (!canSurviveOnBlock(level.getBlockState(target.below()))) {
			return;
		}

		if (random.nextFloat() > 0.35f) {
			return;
		}

		BlockState existing = level.getBlockState(target);
		if (existing.isAir() || existing.is(this)) {
			level.setBlock(target, defaultBlockState().setValue(STAGE, 0), Block.UPDATE_ALL);
		}
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new RealisticFireBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide || type != ModBlockEntities.REALISTIC_FIRE) {
			return null;
		}
		return (world, pos, blockState, blockEntity) ->
			RealisticFireBlockEntity.serverTick(world, pos, blockState, (RealisticFireBlockEntity) blockEntity);
	}
}