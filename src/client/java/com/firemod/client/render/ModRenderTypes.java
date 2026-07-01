package com.firemod.client.render;

import com.firemod.MinecraftFireMod;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public final class ModRenderTypes {
	private static RenderType realisticFire;

	private ModRenderTypes() {
	}

	public static RenderType realisticFire() {
		if (realisticFire == null) {
			realisticFire = RenderType.create(
				"minecraftfiremod_realistic_fire",
				DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
				VertexFormat.Mode.QUADS,
				256,
				false,
				true,
				RenderType.CompositeState.builder()
					.setShaderState(new RenderStateShard.ShaderStateShard(() ->
						net.minecraft.client.Minecraft.getInstance().gameRenderer.getShader("minecraftfiremod:realistic_fire")))
					.setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY)
					.setCullState(RenderStateShard.NO_CULL)
					.setLightmapState(RenderStateShard.LIGHTMAP)
					.setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
					.createCompositeState(false)
			);
		}
		return realisticFire;
	}
}
