package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.AncientStoneTotemModel;
import ctn.stoneadventure.client.renderer.layer.MagicCircleLayer;
import ctn.stoneadventure.common.entity.monster.AncientStoneTotemEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class AncientStoneTotemRenderer extends MobRenderer<AncientStoneTotemEntity, AncientStoneTotemModel<AncientStoneTotemEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/ancient_stone_totem.png");

   public AncientStoneTotemRenderer(Context context) {
      super(context, new AncientStoneTotemModel(context.bakeLayer(AncientStoneTotemModel.LAYER_LOCATION)), 0.5F);
      this.addLayer(new MagicCircleLayer(this));
   }

   public ResourceLocation getTextureLocation(AncientStoneTotemEntity entity) {
      return TEXTURE;
   }
}
