package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.StoneBlockModel;
import ctn.stoneadventure.common.entity.monster.StoneBlockEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import static ctn.stoneadventure.StoneAdventure.path;

public class StoneBlockRenderer extends MobRenderer<StoneBlockEntity, StoneBlockModel<StoneBlockEntity>> {
	private static final ResourceLocation TEXTURE = path("textures/entity/stone_block.png");

	public StoneBlockRenderer(Context context) {
		super(context, new StoneBlockModel(context.bakeLayer(StoneBlockModel.LAYER_LOCATION)), 0.2F);
	}

	@Override
	public ResourceLocation getTextureLocation(StoneBlockEntity entity) {
		return TEXTURE;
	}
}
