package com.firemod.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public class AshParticle extends TextureSheetParticle {
	protected AshParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
		super(level, x, y, z, xSpeed, ySpeed, zSpeed);
		lifetime = 30 + random.nextInt(25);
		quadSize = 0.08f + random.nextFloat() * 0.08f;
		rCol = 0.65f + random.nextFloat() * 0.15f;
		gCol = 0.62f + random.nextFloat() * 0.12f;
		bCol = 0.58f + random.nextFloat() * 0.1f;
		alpha = 0.85f;
		gravity = 0.02f;
		hasPhysics = true;
	}

	@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}

	@Override
	public void tick() {
		super.tick();
		alpha = Math.max(0.0f, alpha - 0.02f);
		if (onGround) {
			yd *= 0.5;
			lifetime = Math.min(lifetime, age + 8);
		}
	}

	public static class Provider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;

		public Provider(SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
			AshParticle particle = new AshParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
			particle.pickSprite(sprites);
			return particle;
		}
	}
}
