package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.MoltenElderStoneGuardEntity;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class MoltenElderStoneGuardRenderer extends HumanoidMobRenderer<MoltenElderStoneGuardEntity, ZombieModel<MoltenElderStoneGuardEntity>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/molten_elder_stone_guard.png");

   public MoltenElderStoneGuardRenderer(Context context) {
      super(context, new ZombieModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
   }

   public ResourceLocation getTextureLocation(MoltenElderStoneGuardEntity entity) {
      return TEXTURE;
   }
}
