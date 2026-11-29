package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.StoneGuardEntity;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class StoneGuardRenderer extends HumanoidMobRenderer<StoneGuardEntity, ZombieModel<StoneGuardEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/stone_guard.png");

   public StoneGuardRenderer(Context context) {
      super(context, new ZombieModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
   }

   public ResourceLocation getTextureLocation(StoneGuardEntity entity) {
      return TEXTURE;
   }
}
