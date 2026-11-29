package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.SandstoneGuardEntity;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class SandstoneGuardRenderer extends HumanoidMobRenderer<SandstoneGuardEntity, ZombieModel<SandstoneGuardEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/sandstone_guard.png");

   public SandstoneGuardRenderer(Context context) {
      super(context, new ZombieModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
   }

   public ResourceLocation getTextureLocation(SandstoneGuardEntity entity) {
      return TEXTURE;
   }
}
