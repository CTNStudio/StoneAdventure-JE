package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.SpireRemnantEntity;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class SpireRemnantRenderer extends MobRenderer<SpireRemnantEntity, ZombieModel<SpireRemnantEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/spire_remnant.png");

   public SpireRemnantRenderer(Context ctx) {
      super(ctx, new ZombieModel(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.6F);
   }

   public ResourceLocation getTextureLocation(SpireRemnantEntity entity) {
      return TEXTURE;
   }
}
