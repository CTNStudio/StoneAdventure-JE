package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.PaleMartyrShardEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class PaleMartyrShardRenderer extends MobRenderer<PaleMartyrShardEntity, PlayerModel<PaleMartyrShardEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/pale_martyr_shard.png");

   public PaleMartyrShardRenderer(Context context) {
      super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.15F);
   }

   public ResourceLocation getTextureLocation(PaleMartyrShardEntity entity) {
      return TEXTURE;
   }
}
