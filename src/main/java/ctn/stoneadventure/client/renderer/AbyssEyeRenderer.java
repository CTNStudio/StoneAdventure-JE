package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.AbyssEyeModel;
import ctn.stoneadventure.common.entity.monster.AbyssEyeEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class AbyssEyeRenderer extends MobRenderer<AbyssEyeEntity, AbyssEyeModel> {
   public static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("stoneadventure", "abyss_eye"), "main");
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/abyss_eye.png");

   public AbyssEyeRenderer(Context context) {
      super(context, new AbyssEyeModel(context.bakeLayer(LAYER)), 1.4F);
   }

   public ResourceLocation getTextureLocation(AbyssEyeEntity entity) {
      return TEXTURE;
   }
}
