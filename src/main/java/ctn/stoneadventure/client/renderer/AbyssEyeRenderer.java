package ctn.stoneadventure.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import ctn.stoneadventure.client.model.AbyssEyeModel;
import ctn.stoneadventure.client.model.AbyssEyePhase2Model;
import ctn.stoneadventure.client.model.AbyssEyeTransition;
import ctn.stoneadventure.common.entity.monster.AbyssEyeEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import static ctn.stoneadventure.StoneAdventure.path;

public class AbyssEyeRenderer extends MobRenderer<AbyssEyeEntity, EntityModel<AbyssEyeEntity>> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(path("abyss_eye"), "main");
	public static final ModelLayerLocation PHASE2_LAYER = new ModelLayerLocation(path("abyss_eye_phase2"), "main");
	private static final ResourceLocation TEXTURE = path("textures/entity/abyss_eye.png");
	private static final ResourceLocation TEXTURE_PHASE2 = path("textures/entity/abyss_eye_phase2.png");
	private final AbyssEyeModel phaseOne;
	private final AbyssEyePhase2Model phaseTwo;
	private final AbyssEyeTransition transition = new AbyssEyeTransition();

	public AbyssEyeRenderer(Context context) {
		super(context, new AbyssEyeModel(context.bakeLayer(LAYER)), 1.4F);
		this.phaseOne = (AbyssEyeModel)this.model;
		this.phaseTwo = new AbyssEyePhase2Model(context.bakeLayer(PHASE2_LAYER));
	}

	@Override
	public void render(AbyssEyeEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		this.model = entity.isSecondPhase() ? this.phaseTwo : this.phaseOne;
		int left = entity.getPhaseIntroLeft();
		if (left <= 0) {
			super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
			return;
		}

		this.transition.beginFrame(left, partialTick, buffer);
		this.model = this.transition;
		try {
			super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
		} finally {
			this.transition.endFrame();
			this.model = this.phaseTwo;
		}
	}

	@Override
	protected RenderType getRenderType(AbyssEyeEntity entity, boolean visible, boolean translucent, boolean glowing) {
		RenderType primary = super.getRenderType(entity, visible, translucent, glowing);
		if (primary != null && this.model == this.transition && this.transition.overlaps()) {
			this.transition.setOverlapType(translucent ? RenderType.itemEntityTranslucentCull(TEXTURE_PHASE2)
				: visible ? this.phaseTwo.renderType(TEXTURE_PHASE2) : RenderType.outline(TEXTURE_PHASE2));
		}
		return primary;
	}

	@Override
	public ResourceLocation getTextureLocation(AbyssEyeEntity entity) {
		if (this.model == this.transition && this.transition.drawsFirst()) return TEXTURE;
		return entity.isSecondPhase() ? TEXTURE_PHASE2 : TEXTURE;
	}
}