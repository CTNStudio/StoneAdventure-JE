package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.StoneShooterModel;
import ctn.stoneadventure.common.entity.monster.SandstoneShooterEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class SandstoneShooterRenderer extends HumanoidMobRenderer<SandstoneShooterEntity, StoneShooterModel<SandstoneShooterEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/sandstone_shooter.png");

   public SandstoneShooterRenderer(Context ctx) {
      super(ctx, new StoneShooterModel(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
   }

   public ResourceLocation getTextureLocation(SandstoneShooterEntity entity) {
      return TEXTURE;
   }
}
