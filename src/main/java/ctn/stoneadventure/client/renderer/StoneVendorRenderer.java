package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.animal.StoneVendorEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import static ctn.stoneadventure.StoneAdventure.path;

public class StoneVendorRenderer extends MobRenderer<StoneVendorEntity, PlayerModel<StoneVendorEntity>> {
	private static final ResourceLocation TEXTURE = path("textures/entity/stone_vendor.png");

	public StoneVendorRenderer(Context context) {
		super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
	}

	@Override
	public ResourceLocation getTextureLocation(StoneVendorEntity entity) {
		return TEXTURE;
	}
}
