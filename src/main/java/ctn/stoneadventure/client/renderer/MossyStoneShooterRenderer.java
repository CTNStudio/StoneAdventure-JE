package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.StoneShooterModel;
import ctn.stoneadventure.common.entity.monster.MossyStoneShooterEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class MossyStoneShooterRenderer extends HumanoidMobRenderer<MossyStoneShooterEntity, StoneShooterModel<MossyStoneShooterEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/mossy_stone_shooter.png");

   public MossyStoneShooterRenderer(Context ctx) {
      super(ctx, new StoneShooterModel(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
   }

   public ResourceLocation getTextureLocation(MossyStoneShooterEntity entity) {
      return TEXTURE;
   }
}
