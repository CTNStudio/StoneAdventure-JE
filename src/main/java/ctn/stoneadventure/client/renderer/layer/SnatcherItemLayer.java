package ctn.stoneadventure.client.renderer.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import ctn.stoneadventure.common.entity.monster.SnatcherEntity;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose;

public class SnatcherItemLayer<T extends SnatcherEntity, M extends IllagerModel<T>> extends ItemInHandLayer<T, M> {
   public SnatcherItemLayer(RenderLayerParent<T, M> renderer, Context context) {
      super(renderer, context.getItemInHandRenderer());
   }

   public void render(
      PoseStack poseStack,
      MultiBufferSource buffer,
      int packedLight,
      T entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      if (entity.getArmPose() != IllagerArmPose.CROSSED) {
         super.render(poseStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
      }
   }
}
