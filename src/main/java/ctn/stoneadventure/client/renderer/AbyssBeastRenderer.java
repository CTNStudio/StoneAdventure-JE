package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.AbyssBeastModel;
import ctn.stoneadventure.common.entity.monster.AbyssBeastEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import static ctn.stoneadventure.StoneAdventure.path;

public class AbyssBeastRenderer extends MobRenderer<AbyssBeastEntity, AbyssBeastModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(path("abyss_beast"), "main");
	private static final ResourceLocation TEXTURE = path("textures/entity/abyss_beast.png");

	public AbyssBeastRenderer(Context context) {
		super(context, new AbyssBeastModel(context.bakeLayer(LAYER)), 1.1F);
	}

	@Override
	public ResourceLocation getTextureLocation(AbyssBeastEntity entity) {
		return TEXTURE;
	}
}