package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.DeepslateStoneGuardEntity;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class DeepslateStoneGuardRenderer extends HumanoidMobRenderer<DeepslateStoneGuardEntity, ZombieModel<DeepslateStoneGuardEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/deepslate_stone_guard.png");

   public DeepslateStoneGuardRenderer(Context context) {
      super(context, new ZombieModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
   }

   public ResourceLocation getTextureLocation(DeepslateStoneGuardEntity entity) {
      return TEXTURE;
   }
}
