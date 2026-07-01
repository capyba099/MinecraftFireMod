package com.firemod.registry;

import com.firemod.MinecraftFireMod;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModParticles {
	public static final SimpleParticleType ASH = register("ash", false);

	private ModParticles() {
	}

	public static void register() {
	}

	private static SimpleParticleType register(String name, boolean overrideLimiter) {
		return Registry.register(
			BuiltInRegistries.PARTICLE_TYPE,
			MinecraftFireMod.id(name),
			new SimpleParticleType(overrideLimiter) {}
		);
	}
}
