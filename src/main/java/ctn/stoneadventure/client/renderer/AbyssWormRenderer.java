package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.client.model.AbyssWormModel;
import ctn.stoneadventure.common.entity.monster.AbyssWormEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import static ctn.stoneadventure.StoneAdventure.path;

public class AbyssWormRenderer extends MobRenderer<AbyssWormEntity, AbyssWormModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(path("abyss_worm"), "main");
	private static final ResourceLocation TEXTURE = path("textures/entity/abyss_worm.png");

	public AbyssWormRenderer(Context context) {
		super(context, new AbyssWormModel(context.bakeLayer(LAYER)), 0.4F);
	}

	@Override
	public ResourceLocation getTextureLocation(AbyssWormEntity entity) {
		return TEXTURE;
	}
}
