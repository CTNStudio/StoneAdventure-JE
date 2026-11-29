package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.StoneShooterModel;
import ctn.stoneadventure.common.entity.monster.StoneVagabondEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class StoneVagabondRenderer extends HumanoidMobRenderer<StoneVagabondEntity, StoneShooterModel<StoneVagabondEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/stone_vagabond.png");

   public StoneVagabondRenderer(Context ctx) {
      super(ctx, new StoneShooterModel(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
   }

   public ResourceLocation getTextureLocation(StoneVagabondEntity entity) {
      return TEXTURE;
   }
}
