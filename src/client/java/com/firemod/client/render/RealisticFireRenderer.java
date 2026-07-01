package com.firemod.client.render;

import com.firemod.block.entity.RealisticFireBlockEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class RealisticFireRenderer implements BlockEntityRenderer<RealisticFireBlockEntity> {
	private static final ResourceLocation[] FRAMES = new ResourceLocation[32];
	private static final ResourceLocation[] SMOLDER_FRAMES = new ResourceLocation[32];

	static {
		for (int i = 0; i < 32; i++) {
			FRAMES[i] = ResourceLocation.fromNamespaceAndPath("minecraftfiremod", "textures/block/realistic_fire/frame_" + String.format("%02d", i) + ".png");
			SMOLDER_FRAMES[i] = ResourceLocation.fromNamespaceAndPath("minecraftfiremod", "textures/block/realistic_fire/smolder_" + String.format("%02d", i) + ".png");
		}
	}

	public RealisticFireRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public void render(RealisticFireBlockEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		int stage = entity.getStage();
		long gameTime = entity.getLevel() == null ? 0L : entity.getLevel().getGameTime();
		int frame = (int) ((gameTime + (long) (partialTick * 2.0f)) % 32L);
		ResourceLocation texture = stage == 0 ? SMOLDER_FRAMES[frame] : FRAMES[frame];
		float intensity = stage == 0 ? 0.55f : stage == 1 ? 0.85f : 1.15f;

		var shader = Minecraft.getInstance().gameRenderer.getShader("minecraftfiremod:realistic_fire");
		if (shader != null) {
			shader.safeGetUniform("GameTime").set((float) gameTime + partialTick);
			shader.safeGetUniform("FireIntensity").set(intensity);
		}

		RenderType renderType = ModRenderTypes.realisticFire(texture);
		RenderSystem.setShaderTexture(0, texture);

		poseStack.pushPose();
		poseStack.translate(0.5, 0.0, 0.5);
		float scale = 1.05f + stage * 0.08f;
		poseStack.scale(scale, scale, scale);

		for (int rotation = 0; rotation < 4; rotation++) {
			poseStack.mulPose(Axis.YP.rotationDegrees(rotation * 45.0f));
			VertexConsumer consumer = bufferSource.getBuffer(renderType);
			drawQuad(poseStack.last().pose(), consumer, packedLight, 0.95f, stage);
			poseStack.mulPose(Axis.YP.rotationDegrees(-rotation * 45.0f));
		}

		if (stage >= 2) {
			poseStack.pushPose();
			poseStack.translate(0.0, 0.15, 0.0);
			poseStack.scale(0.65f, 0.65f, 0.65f);
			VertexConsumer coreConsumer = bufferSource.getBuffer(renderType);
			drawQuad(poseStack.last().pose(), coreConsumer, packedLight, 1.2f, stage + 1);
			poseStack.popPose();
		}

		poseStack.popPose();
	}

	private static void drawQuad(Matrix4f matrix, VertexConsumer consumer, int light, float alpha, int stage) {
		float half = 0.5f;
		float height = 0.85f + stage * 0.08f;
		int r = 255;
		int g = stage == 0 ? 120 : stage == 1 ? 180 : 240;
		int b = stage == 0 ? 80 : stage == 1 ? 100 : 120;
		int a = (int) (255 * Mth.clamp(alpha, 0.0f, 1.0f));

		consumer.addVertex(matrix, -half, 0.0f, 0.0f).setColor(r, g, b, a).setUv(0.0f, 1.0f).setOverlay(0).setLight(light).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, half, 0.0f, 0.0f).setColor(r, g, b, a).setUv(1.0f, 1.0f).setOverlay(0).setLight(light).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, half, height, 0.0f).setColor(255, 255, 220, a).setUv(1.0f, 0.0f).setOverlay(0).setLight(light).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, -half, height, 0.0f).setColor(255, 255, 220, a).setUv(0.0f, 0.0f).setOverlay(0).setLight(light).setNormal(0.0f, 1.0f, 0.0f);
	}

	@Override
	public int getViewDistance() {
		return 64;
	}
}
