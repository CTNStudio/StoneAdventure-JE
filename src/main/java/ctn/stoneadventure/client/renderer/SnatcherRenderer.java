package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.renderer.layer.SnatcherItemLayer;
import ctn.stoneadventure.common.entity.monster.SnatcherEntity;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import static ctn.stoneadventure.StoneAdventure.path;

public class SnatcherRenderer extends MobRenderer<SnatcherEntity, IllagerModel<SnatcherEntity>> {
	private static final ResourceLocation TEXTURE = path("textures/entity/snatcher.png");

	public SnatcherRenderer(Context context) {
		super(context, new IllagerModel(context.bakeLayer(ModelLayers.VINDICATOR)), 0.5F);
		addLayer(new SnatcherItemLayer(this, context));
	}

	@Override
	public ResourceLocation getTextureLocation(SnatcherEntity entity) {
		return TEXTURE;
	}
}
