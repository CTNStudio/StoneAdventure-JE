package ctn.stoneadventure.client.renderer;

import ctn.stoneadventure.common.entity.monster.PaleMartyrEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import static ctn.stoneadventure.StoneAdventure.path;

public class PaleMartyrRenderer extends MobRenderer<PaleMartyrEntity, PlayerModel<PaleMartyrEntity>> {
	private static final ResourceLocation TEXTURE = path("textures/entity/pale_martyr.png");

	public PaleMartyrRenderer(Context context) {
		super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
	}

	@Override
	public ResourceLocation getTextureLocation(PaleMartyrEntity entity) {
		return TEXTURE;
	}

	@Override
	public boolean shouldRender(PaleMartyrEntity entity, Frustum camera, double camX, double camY, double camZ) {
		return entity.isPhaseTwo() && super.shouldRender(entity, camera, camX, camY, camZ);
	}
}
