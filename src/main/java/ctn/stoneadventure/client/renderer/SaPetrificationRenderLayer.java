package ctn.stoneadventure.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ctn.stoneadventure.client.SaPetrifyVisualData;
import ctn.stoneadventure.common.petrification.SaPetrificationState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;

/** 石化外壳：复用生物原贴图，由 petrified_entity 着色器灰化；人形分段，四足先腿后身。 */
public class SaPetrificationRenderLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {

	//region 四足部位反射缓存

	/** 四足模型的 6 个部位（protected 字段，同一模型实例复用，缓存一次即可） */
	private static final Map<EntityModel<?>, ModelPart[]> QUAD_CACHE = new WeakHashMap<>();
	private static final Field QUAD_HEAD = field("head");
	private static final Field QUAD_BODY = field("body");
	private static final Field QUAD_LEGS_RH = field("rightHindLeg");
	private static final Field QUAD_LEGS_LH = field("leftHindLeg");
	private static final Field QUAD_LEGS_RF = field("rightFrontLeg");
	private static final Field QUAD_LEGS_LF = field("leftFrontLeg");
	//endregion

	public SaPetrificationRenderLayer(RenderLayerParent<T, M> parent) {
		super(parent);
	}

	//region 渲染入口

	@Override
	public void render(
		PoseStack poseStack,
		MultiBufferSource bufferSource,
		int packedLight,
		T entity,
		float limbSwing,
		float limbSwingAmount,
		float partialTick,
		float ageInTicks,
		float netHeadYaw,
		float headPitch
	) {
		int percent = SaPetrifyVisualData.getPercent(entity);
		if (percent <= 0 || entity.isInvisible()) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (entity == minecraft.player && minecraft.options.getCameraType().isFirstPerson()) {
			return;
		}

		M model = getParentModel();
		int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
		// 使用这只生物自己的原贴图，由 petrified_entity 着色器负责灰白化
		VertexConsumer consumer = bufferSource.getBuffer(
			SaPetrificationShaders.petrifiedEntity(getTextureLocation(entity))
		);

		model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
		model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

		if (model instanceof HumanoidModel<?> humanoid) {
			renderHumanoid(humanoid, percent, poseStack, consumer, packedLight, overlay);
		} else if (model instanceof QuadrupedModel<?> quadruped && QUAD_HEAD != null) {
			renderQuadruped(quadruped, percent, poseStack, consumer, packedLight, overlay);
		} else {
			float ratio = Mth.clamp(percent / (float) SaPetrificationState.FULL_PERCENT, 0.0F, 1.0F);
			model.renderToBuffer(poseStack, consumer, packedLight, overlay, stoneColor(ratio));
		}
	}

	private static int stoneColor(float alphaRatio) {
		int alpha = Mth.clamp((int) (alphaRatio * 255.0F), 0, 255);
		// 顶点色只是把整体压灰，真正的石灰色由 petrified_entity 着色器算出来
		return FastColor.ARGB32.color(alpha, 212, 212, 210);
	}
	//endregion

	//region 分段着色

	/** 人形分三段上色：手臂 → 腿 → 身体，各段 alpha 独立，靠可见性开关分三次画 */
	private void renderHumanoid(
		HumanoidModel<?> humanoid,
		int percent,
		PoseStack poseStack,
		VertexConsumer consumer,
		int packedLight,
		int overlay
	) {
		float armAlpha = Mth.clamp(percent / (float) SaPetrificationState.HAND_PERCENT, 0.0F, 1.0F);
		float legAlpha = Mth.clamp(
			(percent - SaPetrificationState.HAND_PERCENT)
				/ (float) (SaPetrificationState.LEG_PERCENT - SaPetrificationState.HAND_PERCENT), 0.0F, 1.0F);
		float bodyAlpha = Mth.clamp(
			(percent - SaPetrificationState.LEG_PERCENT)
				/ (float) (SaPetrificationState.FULL_PERCENT - SaPetrificationState.LEG_PERCENT), 0.0F, 1.0F);
		if (armAlpha <= 0.0F && legAlpha <= 0.0F && bodyAlpha <= 0.0F) {
			return;
		}

		ModelPart[] parts = {humanoid.head, humanoid.hat, humanoid.body,
			humanoid.rightArm, humanoid.leftArm, humanoid.rightLeg, humanoid.leftLeg};
		boolean[] saved = snapshot(parts);

		if (armAlpha > 0.0F) {
			setHumanoidVisible(humanoid, false, false, true, false);
			humanoid.renderToBuffer(poseStack, consumer, packedLight, overlay, stoneColor(armAlpha));
		}
		if (legAlpha > 0.0F) {
			setHumanoidVisible(humanoid, false, false, false, true);
			humanoid.renderToBuffer(poseStack, consumer, packedLight, overlay, stoneColor(legAlpha));
		}
		if (bodyAlpha > 0.0F) {
			setHumanoidVisible(humanoid, true, true, false, false);
			humanoid.renderToBuffer(poseStack, consumer, packedLight, overlay, stoneColor(bodyAlpha));
		}
		restore(parts, saved);
	}

	/** 四足分两段：先只画四条腿，再只画头和身体 */
	private void renderQuadruped(
		QuadrupedModel<?> quadruped,
		int percent,
		PoseStack poseStack,
		VertexConsumer consumer,
		int packedLight,
		int overlay
	) {
		float legAlpha = Mth.clamp(percent / (float) SaPetrificationState.LEG_PERCENT, 0.0F, 1.0F);
		float bodyAlpha = Mth.clamp(
			(percent - SaPetrificationState.LEG_PERCENT)
				/ (float) (SaPetrificationState.FULL_PERCENT - SaPetrificationState.LEG_PERCENT), 0.0F, 1.0F);
		if (legAlpha <= 0.0F && bodyAlpha <= 0.0F) {
			return;
		}

		ModelPart[] parts = quadParts(quadruped);
		if (parts == null) {
			return;
		}
		boolean[] saved = snapshot(parts);
		// parts: 0 head, 1 body, 2-5 四条腿
		ModelPart head = parts[0];
		ModelPart body = parts[1];

		if (legAlpha > 0.0F) {
			head.visible = false;
			body.visible = false;
			quadruped.renderToBuffer(poseStack, consumer, packedLight, overlay, stoneColor(legAlpha));
		}
		if (bodyAlpha > 0.0F) {
			head.visible = true;
			body.visible = true;
			for (int i = 2; i < parts.length; i++) {
				parts[i].visible = false;
			}
			quadruped.renderToBuffer(poseStack, consumer, packedLight, overlay, stoneColor(bodyAlpha));
		}
		restore(parts, saved);
	}
	//endregion

	//region 反射与可见性工具

	/** 反射取四足模型受保护的 6 个部位，按模型实例缓存（渲染器复用同一个模型对象） */
	private static ModelPart[] quadParts(QuadrupedModel<?> model) {
		synchronized (QUAD_CACHE) {
			ModelPart[] cached = QUAD_CACHE.get(model);
			if (cached != null) {
				return cached;
			}
			try {
				ModelPart[] parts = {
					(ModelPart) QUAD_HEAD.get(model),
					(ModelPart) QUAD_BODY.get(model),
					(ModelPart) QUAD_LEGS_RH.get(model),
					(ModelPart) QUAD_LEGS_LH.get(model),
					(ModelPart) QUAD_LEGS_RF.get(model),
					(ModelPart) QUAD_LEGS_LF.get(model)
				};
				QUAD_CACHE.put(model, parts);
				return parts;
			} catch (Throwable throwable) {
				return null;
			}
		}
	}

	/** 反射拿 QuadrupedModel 的 protected 字段，取不到就返回 null，由调用方降级成整体渲染 */
	private static Field field(String name) {
		try {
			Field field = QuadrupedModel.class.getDeclaredField(name);
			field.setAccessible(true);
			return field;
		} catch (Throwable throwable) {
			return null;
		}
	}

	/** 一次设置人形各部位可见性：头/身/双臂/双腿四组开关 */
	private static void setHumanoidVisible(HumanoidModel<?> m, boolean head, boolean body, boolean arms, boolean legs) {
		m.head.visible = head;
		m.hat.visible = head;
		m.body.visible = body;
		m.rightArm.visible = arms;
		m.leftArm.visible = arms;
		m.rightLeg.visible = legs;
		m.leftLeg.visible = legs;
	}

	/** 记录各部位当前可见性，画完必须还原，避免影响别的图层 */
	private static boolean[] snapshot(ModelPart[] parts) {
		boolean[] saved = new boolean[parts.length];
		for (int i = 0; i < parts.length; i++) {
			saved[i] = parts[i].visible;
		}
		return saved;
	}

	/** 按 snapshot 记录还原可见性 */
	private static void restore(ModelPart[] parts, boolean[] saved) {
		for (int i = 0; i < parts.length && i < saved.length; i++) {
			parts[i].visible = saved[i];
		}
	}
	//endregion
}
