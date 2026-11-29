package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.StoneShooterModel;
import ctn.stoneadventure.common.entity.monster.MoltenStoneShooterEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class MoltenStoneShooterRenderer extends HumanoidMobRenderer<MoltenStoneShooterEntity, StoneShooterModel<MoltenStoneShooterEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/molten_stone_shooter.png");

   public MoltenStoneShooterRenderer(Context ctx) {
      super(ctx, new StoneShooterModel(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
   }

   public ResourceLocation getTextureLocation(MoltenStoneShooterEntity entity) {
      return TEXTURE;
   }
}
