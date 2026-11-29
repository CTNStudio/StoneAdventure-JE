package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.SculkStatueEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class SculkStatueRenderer extends MobRenderer<SculkStatueEntity, PlayerModel<SculkStatueEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/sculk_statue.png");

   public SculkStatueRenderer(Context ctx) {
      super(ctx, new PlayerModel(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
   }

   public ResourceLocation getTextureLocation(SculkStatueEntity entity) {
      return TEXTURE;
   }
}
