package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.AbyssWormModel;
import ctn.stoneadventure.common.entity.monster.AbyssWormEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class AbyssWormRenderer extends MobRenderer<AbyssWormEntity, AbyssWormModel> {
   public static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("stoneadventure", "abyss_worm"), "main");
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/abyss_worm.png");

   public AbyssWormRenderer(Context context) {
      super(context, new AbyssWormModel(context.bakeLayer(LAYER)), 0.4F);
   }

   public ResourceLocation getTextureLocation(AbyssWormEntity entity) {
      return TEXTURE;
   }
}
