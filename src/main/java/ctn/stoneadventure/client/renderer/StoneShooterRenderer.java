package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.StoneShooterModel;
import ctn.stoneadventure.common.entity.monster.StoneShooterEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class StoneShooterRenderer extends HumanoidMobRenderer<StoneShooterEntity, StoneShooterModel<StoneShooterEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/stone_shooter.png");

   public StoneShooterRenderer(Context ctx) {
      super(ctx, new StoneShooterModel(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
   }

   public ResourceLocation getTextureLocation(StoneShooterEntity entity) {
      return TEXTURE;
   }
}
