package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.ElderStoneGuardEntity;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

import static ctn.stoneadventure.StoneAdventure.path;

public class ElderStoneGuardRenderer extends HumanoidMobRenderer<ElderStoneGuardEntity, ZombieModel<ElderStoneGuardEntity>> {
	private static final ResourceLocation TEXTURE = path("textures/entity/elder_stone_guard.png");

	public ElderStoneGuardRenderer(Context context) {
		super(context, new ZombieModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
	}

	@Override
	public ResourceLocation getTextureLocation(ElderStoneGuardEntity entity) {
		return TEXTURE;
	}
}
