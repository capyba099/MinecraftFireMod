package com.firemod.mixin;

import com.firemod.fire.CharTransformation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
	@Inject(method = "tick", at = @At("HEAD"))
	private void minecraftfiremod$preventInstantFireDestruction(CallbackInfo ci) {
		ItemEntity self = (ItemEntity) (Object) this;
		if (self.level().isClientSide || self.getItem().isEmpty()) {
			return;
		}

		if (!CharTransformation.isBurnableItem(self.getItem())) {
			return;
		}

		if (self.isOnFire() || self.getRemainingFireTicks() > 0) {
			self.setRemainingFireTicks(Math.max(self.getRemainingFireTicks(), 40));
		}
	}

	@Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
	private void minecraftfiremod$preventFireDamage(DamageSource damageSource, float amount, CallbackInfoReturnable<Boolean> cir) {
		ItemEntity self = (ItemEntity) (Object) this;
		if (self.level().isClientSide || self.getItem().isEmpty()) {
			return;
		}

		if (CharTransformation.isBurnableItem(self.getItem()) && damageSource.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) {
			self.setRemainingFireTicks(Math.max(self.getRemainingFireTicks(), 40));
			cir.setReturnValue(false);
		}
	}
}
