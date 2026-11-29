package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.AbyssEyeModel;
import ctn.stoneadventure.common.entity.monster.AbyssEyeEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import static ctn.stoneadventure.StoneAdventure.path;

public class AbyssEyeRenderer extends MobRenderer<AbyssEyeEntity, AbyssEyeModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(path("abyss_eye"), "main");
	private static final ResourceLocation TEXTURE = path("textures/entity/abyss_eye.png");

	public AbyssEyeRenderer(Context context) {
		super(context, new AbyssEyeModel(context.bakeLayer(LAYER)), 1.4F);
	}

	@Override
	public ResourceLocation getTextureLocation(AbyssEyeEntity entity) {
		return TEXTURE;
	}
}
