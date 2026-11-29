package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.ElderStoneGuardEntity;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class ElderStoneGuardRenderer extends HumanoidMobRenderer<ElderStoneGuardEntity, ZombieModel<ElderStoneGuardEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/elder_stone_guard.png");

   public ElderStoneGuardRenderer(Context context) {
      super(context, new ZombieModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
   }

   public ResourceLocation getTextureLocation(ElderStoneGuardEntity entity) {
      return TEXTURE;
   }
}
