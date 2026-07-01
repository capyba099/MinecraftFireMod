package com.firemod.client;

import com.firemod.client.particle.AshParticle;
import com.firemod.client.render.RealisticFireRenderer;
import com.firemod.registry.ModBlockEntities;
import com.firemod.registry.ModBlocks;
import com.firemod.registry.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;

public class MinecraftFireModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.REALISTIC_FIRE, RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.ASH_LAYER, RenderType.cutout());
		BlockEntityRendererRegistry.register(ModBlockEntities.REALISTIC_FIRE, RealisticFireRenderer::new);
		ParticleFactoryRegistry.getInstance().register(ModParticles.ASH, AshParticle.Provider::new);
	}
}
