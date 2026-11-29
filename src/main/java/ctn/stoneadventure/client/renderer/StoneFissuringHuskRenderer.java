package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.StoneFissuringHuskEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class StoneFissuringHuskRenderer extends HumanoidMobRenderer<StoneFissuringHuskEntity, PlayerModel<StoneFissuringHuskEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/stone_fissuring_husk.png");

   public StoneFissuringHuskRenderer(Context ctx) {
      super(ctx, new PlayerModel(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
   }

   public ResourceLocation getTextureLocation(StoneFissuringHuskEntity entity) {
      return TEXTURE;
   }
}
