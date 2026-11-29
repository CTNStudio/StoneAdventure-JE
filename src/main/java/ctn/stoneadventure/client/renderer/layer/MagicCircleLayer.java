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

public class MagicCircleLayer extends RenderLayer<AncientStoneTotemEntity, AncientStoneTotemModel<AncientStoneTotemEntity>> {
   private static final ResourceLocation MAGIC_CIRCLE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/magic_circle.png");

   public MagicCircleLayer(RenderLayerParent<AncientStoneTotemEntity, AncientStoneTotemModel<AncientStoneTotemEntity>> parent) {
      super(parent);
   }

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
      poseStack.translate(0.0, 1.2, 0.0);
      poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
      poseStack.mulPose(Axis.ZP.rotationDegrees(ageInTicks * 7.5F));
      this.drawGlowQuad(poseStack, vertexConsumer, 7.0F, 1.0F);
      poseStack.popPose();
   }

   private void drawGlowQuad(PoseStack poseStack, VertexConsumer vertexConsumer, float baseScale, float baseAlpha) {
      poseStack.pushPose();
      poseStack.scale(baseScale, baseScale, baseScale);
      this.drawQuad(poseStack, vertexConsumer, baseAlpha);
      poseStack.popPose();
      float glowScale = baseScale * 1.15F;
      poseStack.pushPose();
      poseStack.scale(glowScale, glowScale, glowScale);
      this.drawQuad(poseStack, vertexConsumer, baseAlpha * 0.35F);
      poseStack.popPose();
   }

   private void drawQuad(PoseStack poseStack, VertexConsumer vertexConsumer, float alpha) {
      Matrix4f matrix = poseStack.last().pose();
      int light = 15728880;
      int a = (int)(alpha * 255.0F);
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
