package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.StonePuppetModel;
import ctn.stoneadventure.common.entity.monster.StonePuppetEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

import static ctn.stoneadventure.StoneAdventure.path;

public class StonePuppetRenderer extends HumanoidMobRenderer<StonePuppetEntity, StonePuppetModel<StonePuppetEntity>> {
	private static final ResourceLocation TEXTURE = path("textures/entity/stone_puppet.png");

	public StonePuppetRenderer(Context ctx) {
		super(ctx, new StonePuppetModel(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
	}

	@Override
	public ResourceLocation getTextureLocation(StonePuppetEntity entity) {
		return TEXTURE;
	}
}
