package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.StoneGuardEntity;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

import static ctn.stoneadventure.StoneAdventure.path;

public class StoneGuardRenderer extends HumanoidMobRenderer<StoneGuardEntity, ZombieModel<StoneGuardEntity>> {
	private static final ResourceLocation TEXTURE = path("textures/entity/stone_guard.png");

	public StoneGuardRenderer(Context context) {
		super(context, new ZombieModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
	}

	@Override
	public ResourceLocation getTextureLocation(StoneGuardEntity entity) {
		return TEXTURE;
	}
}
