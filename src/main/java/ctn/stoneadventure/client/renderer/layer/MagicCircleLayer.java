package ctn.stoneadventure.client.renderer.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import ctn.stoneadventure.client.model.AncientStoneTotemModel;
import ctn.stoneadventure.common.entity.monster.AncientStoneTotemEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

import static ctn.stoneadventure.StoneAdventure.path;

/** 古石图腾脚下的旋转魔法阵：水平放置，全亮度自发光，本体外加一层淡光晕 */
public class MagicCircleLayer extends RenderLayer<AncientStoneTotemEntity, AncientStoneTotemModel<AncientStoneTotemEntity>> {
	private static final ResourceLocation MAGIC_CIRCLE = path("textures/entity/magic_circle.png");

	public MagicCircleLayer(RenderLayerParent<AncientStoneTotemEntity, AncientStoneTotemModel<AncientStoneTotemEntity>> parent) {
		super(parent);
	}

	@Override
	public void render(
		PoseStack poseStack,
		MultiBufferSource bufferSource,
		int packedLight,
		AncientStoneTotemEntity entity,
		float limbSwing,
		float limbSwingAmount,
		float partialTicks,
		float ageInTicks,
		float netHeadYaw,
		float headPitch
	) {
		VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(MAGIC_CIRCLE));
		poseStack.pushPose();
		// 抬到图腾中部，放平后按时间旋转
		poseStack.translate(0.0, 1.2, 0.0);
		poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
		poseStack.mulPose(Axis.ZP.rotationDegrees(ageInTicks * 7.5F));
		drawGlowQuad(poseStack, vertexConsumer, 7.0F, 1.0F);
		poseStack.popPose();
	}

	/** 两层叠加的魔法阵：本体 + 1.15 倍的外发光 */
	private void drawGlowQuad(PoseStack poseStack, VertexConsumer vertexConsumer, float baseScale, float baseAlpha) {
		poseStack.pushPose();
		poseStack.scale(baseScale, baseScale, baseScale);
		drawQuad(poseStack, vertexConsumer, baseAlpha);
		poseStack.popPose();
		float glowScale = baseScale * 1.15F;
		poseStack.pushPose();
		poseStack.scale(glowScale, glowScale, glowScale);
		drawQuad(poseStack, vertexConsumer, baseAlpha * 0.35F);
		poseStack.popPose();
	}

	/** 画一个以原点为中心、边长 1 的四边形，alpha 由调用方给 */
	private void drawQuad(PoseStack poseStack, VertexConsumer vertexConsumer, float alpha) {
		Matrix4f matrix = poseStack.last().pose();
		int light = 15728880; // 0xF000F0，满亮度，魔法阵不受场景光照影响
		int a = (int) (alpha * 255.0F);
		vertexConsumer.addVertex(matrix, -0.5F, -0.5F, 0.0F)
			.setColor(255, 255, 255, a)
			.setUv(0.0F, 0.0F)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(light)
			.setNormal(0.0F, 0.0F, 1.0F);
		vertexConsumer.addVertex(matrix, -0.5F, 0.5F, 0.0F)
			.setColor(255, 255, 255, a)
			.setUv(0.0F, 1.0F)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(light)
			.setNormal(0.0F, 0.0F, 1.0F);
		vertexConsumer.addVertex(matrix, 0.5F, 0.5F, 0.0F)
			.setColor(255, 255, 255, a)
			.setUv(1.0F, 1.0F)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(light)
			.setNormal(0.0F, 0.0F, 1.0F);
		vertexConsumer.addVertex(matrix, 0.5F, -0.5F, 0.0F)
			.setColor(255, 255, 255, a)
			.setUv(1.0F, 0.0F)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(light)
			.setNormal(0.0F, 0.0F, 1.0F);
	}
}
