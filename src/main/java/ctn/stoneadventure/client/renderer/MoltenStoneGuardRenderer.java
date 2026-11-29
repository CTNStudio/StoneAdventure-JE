package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.MoltenStoneGuardEntity;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class MoltenStoneGuardRenderer extends HumanoidMobRenderer<MoltenStoneGuardEntity, ZombieModel<MoltenStoneGuardEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/molten_stone_guard.png");

   public MoltenStoneGuardRenderer(Context context) {
      super(context, new ZombieModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
   }

   public ResourceLocation getTextureLocation(MoltenStoneGuardEntity entity) {
      return TEXTURE;
   }
}
