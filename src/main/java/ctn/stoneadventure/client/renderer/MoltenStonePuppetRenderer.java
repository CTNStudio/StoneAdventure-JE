package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.StonePuppetModel;
import ctn.stoneadventure.common.entity.monster.MoltenStonePuppetEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class MoltenStonePuppetRenderer extends HumanoidMobRenderer<MoltenStonePuppetEntity, StonePuppetModel<MoltenStonePuppetEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/molten_stone_puppet.png");

   public MoltenStonePuppetRenderer(Context ctx) {
      super(ctx, new StonePuppetModel(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
   }

   public ResourceLocation getTextureLocation(MoltenStonePuppetEntity entity) {
      return TEXTURE;
   }
}
