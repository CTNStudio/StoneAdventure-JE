package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.AbyssalSentinelModel;
import ctn.stoneadventure.common.entity.monster.AbyssalSentinelEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class AbyssalSentinelRenderer extends MobRenderer<AbyssalSentinelEntity, AbyssalSentinelModel> {
   public static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("stoneadventure", "abyssal_sentinel"), "main");
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/abyssal_sentinel.png");

   public AbyssalSentinelRenderer(Context context) {
      super(context, new AbyssalSentinelModel(context.bakeLayer(LAYER)), 1.1F);
   }

   public ResourceLocation getTextureLocation(AbyssalSentinelEntity entity) {
      return TEXTURE;
   }
}
