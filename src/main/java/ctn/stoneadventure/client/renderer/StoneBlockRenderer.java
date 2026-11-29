package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.StoneBlockModel;
import ctn.stoneadventure.common.entity.monster.StoneBlockEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class StoneBlockRenderer extends MobRenderer<StoneBlockEntity, StoneBlockModel<StoneBlockEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/stone_block.png");

   public StoneBlockRenderer(Context context) {
      super(context, new StoneBlockModel(context.bakeLayer(StoneBlockModel.LAYER_LOCATION)), 0.2F);
   }

   public ResourceLocation getTextureLocation(StoneBlockEntity entity) {
      return TEXTURE;
   }
}
