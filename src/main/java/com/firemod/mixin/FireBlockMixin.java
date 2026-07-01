package com.firemod.mixin;

import com.firemod.fire.CharTransformation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FireBlock.class)
public abstract class FireBlockMixin {
	@Redirect(
		method = "tick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"
		)
	)
	private boolean minecraftfiremod$charInsteadOfRemove(Level level, BlockPos pos, boolean move) {
		if (level instanceof ServerLevel && CharTransformation.charBlock(level, pos)) {
			return true;
		}
		return level.removeBlock(pos, move);
	}

}
