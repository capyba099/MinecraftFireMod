package com.firemod.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

public final class ModRenderTypes {
	private static RenderType realisticFire;
	private static boolean shaderChecked;
	private static boolean shaderAvailable;

	private ModRenderTypes() {
	}

	public static RenderType realisticFire(ResourceLocation texture) {
		if (!shaderChecked) {
			shaderChecked = true;
			var shader = Minecraft.getInstance().gameRenderer.getShader("minecraftfiremod:realistic_fire");
			shaderAvailable = shader != null;
		}

		if (!shaderAvailable) {
			return RenderType.entityCutout(texture);
		}

		if (realisticFire == null) {
			realisticFire = RenderType.create(
				"minecraftfiremod_realistic_fire",
				DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
				VertexFormat.Mode.QUADS,
				256,
				false,
				true,
				RenderType.CompositeState.builder()
					.setShaderState(new RenderStateShard.ShaderStateShard(safeShader()))
					.setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY)
					.setCullState(RenderStateShard.NO_CULL)
					.setLightmapState(RenderStateShard.LIGHTMAP)
					.setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
					.createCompositeState(false)
			);
		}
		return realisticFire;
	}

	private static Supplier<net.minecraft.client.renderer.ShaderInstance> safeShader() {
		return () -> Minecraft.getInstance().gameRenderer.getShader("minecraftfiremod:realistic_fire");
	}
}
