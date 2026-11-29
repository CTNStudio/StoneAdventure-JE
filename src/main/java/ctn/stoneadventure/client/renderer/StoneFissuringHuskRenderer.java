package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.StoneFissuringHuskEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

import static ctn.stoneadventure.StoneAdventure.path;

public class StoneFissuringHuskRenderer extends HumanoidMobRenderer<StoneFissuringHuskEntity, PlayerModel<StoneFissuringHuskEntity>> {
	private static final ResourceLocation TEXTURE = path("textures/entity/stone_fissuring_husk.png");

	public StoneFissuringHuskRenderer(Context ctx) {
		super(ctx, new PlayerModel(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
	}

	@Override
	public ResourceLocation getTextureLocation(StoneFissuringHuskEntity entity) {
		return TEXTURE;
	}
}
