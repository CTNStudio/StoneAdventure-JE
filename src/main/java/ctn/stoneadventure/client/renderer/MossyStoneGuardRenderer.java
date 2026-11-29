package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.MossyStoneGuardEntity;
import net.minecraft.client.model.DrownedModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class MossyStoneGuardRenderer extends HumanoidMobRenderer<MossyStoneGuardEntity, DrownedModel<MossyStoneGuardEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/mossy_stone_guard.png");

   public MossyStoneGuardRenderer(Context ctx) {
      super(ctx, new DrownedModel(ctx.bakeLayer(ModelLayers.DROWNED)), 0.5F);
   }

   public ResourceLocation getTextureLocation(MossyStoneGuardEntity entity) {
      return TEXTURE;
   }
}
