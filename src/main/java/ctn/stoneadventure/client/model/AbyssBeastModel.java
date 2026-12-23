package ctn.stoneadventure.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ctn.stoneadventure.common.entity.monster.AbyssBeastEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** 深渊兽，Minecraft 1.21.1。仅供客户端使用。 */
public final class AbyssBeastModel extends EntityModel<AbyssBeastEntity> {
	public static final int TEX_WIDTH = 128, TEX_HEIGHT = 128;
	private final ModelPart root, body, head, leftArm, rightArm, leftPaw, rightPaw, leftLeg, rightLeg;

	public AbyssBeastModel(ModelPart bakedRoot) {
		root = bakedRoot.getChild("root");
		body = root.getChild("body");
		head = body.getChild("head");
		leftArm = body.getChild("arm_l");
		rightArm = body.getChild("arm_r");
		leftPaw = leftArm.getChild("paw_l");
		rightPaw = rightArm.getChild("paw_r");
		leftLeg = root.getChild("leg_l");
		rightLeg = root.getChild("leg_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition base = mesh.getRoot();
		PartDefinition root = base.addOrReplaceChild("root", CubeListBuilder.create(),
			PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
			.texOffs(0, 0).addBox(-7F, -15F, -6.8F, 14F, 14F, 12F)
			.texOffs(0, 26).addBox(-6F, -4.4F, -4.5F, 12F, 8F, 10F),
			PartPose.offsetAndRotation(0F, -12F, 2F, 0F, 0F, 0F));
		body.addOrReplaceChild("mantle", CubeListBuilder.create()
			.texOffs(44, 26).addBox(-6F, -4.8F, -0.8F, 12F, 12F, 6F)
			.texOffs(108, 44).addBox(-3F, -2.2F, 3.8F, 6F, 10F, 3F),
			PartPose.offsetAndRotation(0F, -12F, 2F, -0.3316126F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
			.texOffs(52, 0).addBox(-9F, -10.4F, -11.6F, 18F, 14F, 12F)
			.texOffs(0, 61).addBox(-6F, 1.2F, -12F, 12F, 4F, 8F)
			.texOffs(40, 61).addBox(-8F, -11F, -13F, 16F, 4F, 8F)
			.texOffs(58, 73).addBox(-6.5F, 1.1F, -12.98F, 2F, 4F, 2F)
			.texOffs(22, 44).addBox(-9.94F, -5.8F, -8.7F, 3F, 8F, 8F)
			.texOffs(58, 73).addBox(4.5F, 1.1F, -12.98F, 2F, 4F, 2F)
			.texOffs(22, 44).addBox(6.94F, -5.8F, -8.7F, 3F, 8F, 8F),
			PartPose.offsetAndRotation(0F, -12.8F, -4F, 0F, 0F, 0F));
		head.addOrReplaceChild("horn_l", CubeListBuilder.create()
			.texOffs(88, 61).addBox(-2F, -5.6F, -2.5F, 4F, 7F, 5F)
			.texOffs(48, 73).addBox(-1.02F, -8.9F, -0.8F, 2F, 4F, 3F),
			PartPose.offsetAndRotation(-7.3F, -7.2F, -5.6F, -0.5061455F, 0F, -0.3839724F));
		PartDefinition arm_l = body.addOrReplaceChild("arm_l", CubeListBuilder.create()
			.texOffs(0, 44).addBox(-3.4F, -1.5F, -3F, 5F, 11F, 6F),
			PartPose.offsetAndRotation(-8.1F, -11.2F, -2F, 0.3316126F, 0F, 0.1570796F));
		arm_l.addOrReplaceChild("paw_l", CubeListBuilder.create()
			.texOffs(80, 26).addBox(-3.86F, -1.4F, -4F, 7F, 10F, 8F)
			.texOffs(24, 73).addBox(0.56F, 7.56F, -3.6F, 2F, 4F, 4F)
			.texOffs(36, 73).addBox(-3.28F, 7.56F, -3.6F, 2F, 4F, 4F),
			PartPose.offsetAndRotation(-1.1F, 8.2F, 0F, -0.837758F, 0F, -0.1047198F));
		root.addOrReplaceChild("leg_l", CubeListBuilder.create()
			.texOffs(44, 44).addBox(-3.5F, -1.2F, -5.1F, 7F, 8F, 8F)
			.texOffs(0, 73).addBox(-3.2F, 4.3F, -1.86F, 6F, 6F, 6F)
			.texOffs(74, 44).addBox(-3.78F, 8.5F, -6.72F, 7F, 4F, 10F),
			PartPose.offsetAndRotation(-3.88F, -12.5F, 2F, 0F, 0F, 0F));
		head.addOrReplaceChild("horn_r", CubeListBuilder.create()
			.texOffs(88, 61).addBox(-2F, -5.6F, -2.5F, 4F, 7F, 5F)
			.texOffs(48, 73).addBox(-0.98F, -8.9F, -0.8F, 2F, 4F, 3F),
			PartPose.offsetAndRotation(7.3F, -7.2F, -5.6F, -0.5061455F, 0F, 0.3839724F));
		PartDefinition arm_r = body.addOrReplaceChild("arm_r", CubeListBuilder.create()
			.texOffs(0, 44).addBox(-1.6F, -1.5F, -3F, 5F, 11F, 6F),
			PartPose.offsetAndRotation(8.1F, -11.2F, -2F, 0.3316126F, 0F, -0.1570796F));
		arm_r.addOrReplaceChild("paw_r", CubeListBuilder.create()
			.texOffs(80, 26).addBox(-3.14F, -1.4F, -4F, 7F, 10F, 8F)
			.texOffs(24, 73).addBox(-2.56F, 7.56F, -3.6F, 2F, 4F, 4F)
			.texOffs(36, 73).addBox(1.28F, 7.56F, -3.6F, 2F, 4F, 4F),
			PartPose.offsetAndRotation(1.1F, 8.2F, 0F, -0.837758F, 0F, 0.1047198F));
		root.addOrReplaceChild("leg_r", CubeListBuilder.create()
			.texOffs(44, 44).addBox(-3.5F, -1.2F, -5.1F, 7F, 8F, 8F)
			.texOffs(0, 73).addBox(-2.8F, 4.3F, -1.86F, 6F, 6F, 6F)
			.texOffs(74, 44).addBox(-3.22F, 8.5F, -6.72F, 7F, 4F, 10F),
			PartPose.offsetAndRotation(3.88F, -12.5F, 2F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
	}

	private static void step(ModelPart leg, float swing, float lift) {
		leg.xRot = -swing;
		float s = Mth.sin(swing);
		float rise = 6.25F * (Mth.cos(swing) - 1F) + Math.max(1.64F * s, -3.36F * s);
		leg.y -= 2F * (rise + Math.max(0F, lift) * 1.25F);
	}

	@Override
	public void setupAnim(AbyssBeastEntity entity, float limbSwing, float amount, float age, float yaw, float pitch) {
		root.getAllParts().forEach(ModelPart::resetPose);
		float rad = (float) Math.PI / 180F;
		float move = Mth.clamp(amount, 0F, 1F);
		float phase = limbSwing * 0.78F;
		float cycle = Mth.cos(phase) * move;
		float lift = Mth.sin(phase) * move;
		float idle = Mth.sin(age * ((float) Math.PI / 30F)) * (1F - move);
		body.y -= 0.5F * idle + 0.7F * lift * lift;
		head.yRot = (Mth.clamp(yaw, -32F, 32F) - 6F * idle - 3F * cycle) * rad;
		head.xRot = (Mth.clamp(pitch, -22F, 24F) + 3F * lift * lift
			- 3F * Mth.cos(age * ((float) Math.PI / 30F)) * (1F - move)) * rad;
		step(leftLeg, 23F * rad * cycle, lift);
		step(rightLeg, -23F * rad * cycle, -lift);
		leftArm.xRot += 21F * rad * cycle;
		rightArm.xRot -= 21F * rad * cycle;
		leftPaw.xRot -= 5F * rad * (lift + idle);
		rightPaw.xRot -= 5F * rad * (idle - lift);
		// 渲染器提供的挥击进度。攻击持续时间由实体决定。
		float t = Mth.clamp(attackTime, 0F, 1F) * 12F;
		if (t > 0F) {
			float swing = strike(t, -26F, 75F, 48F);
			float bend = strike(t, -12F, -19F, -8F);
			body.z += 2F * strike(t, 0.65F, -1.4F, -0.8F);
			head.xRot -= rad * strike(t, 6F, -9F, -6F);
			leftArm.xRot -= rad * swing;
			rightArm.xRot -= rad * swing;
			leftPaw.xRot -= rad * bend;
			rightPaw.xRot -= rad * bend;
		}
		// 砸地与尖啸的蓄力姿态：沿用实体同步的姿势值，和模型自身的行走/挥击叠加。
		float partial = age - Mth.floor(age);
		float slam = entity.getSlamPose(partial);
		float shriek = entity.getShriekPose(partial);
		if (slam > 0F) {
			leftArm.xRot = Mth.lerp(slam, leftArm.xRot, -2.35F);
			rightArm.xRot = Mth.lerp(slam, rightArm.xRot, -2.35F);
			leftArm.zRot -= 0.45F * slam;
			rightArm.zRot += 0.45F * slam;
			leftPaw.xRot = Mth.lerp(slam, leftPaw.xRot, -0.3F);
			rightPaw.xRot = Mth.lerp(slam, rightPaw.xRot, -0.3F);
			body.xRot -= 0.25F * slam;
		}
		if (shriek > 0F) {
			head.xRot -= 0.45F * shriek;
			body.xRot -= 0.12F * shriek;
			leftArm.yRot = Mth.lerp(shriek, leftArm.yRot, -0.35F);
			rightArm.yRot = Mth.lerp(shriek, rightArm.yRot, 0.35F);
			leftArm.zRot -= 0.25F * shriek;
			rightArm.zRot += 0.25F * shriek;
		}
	}

	private static float strike(float t, float a, float b, float c) {
		if (t < 4F) return Mth.lerp(t / 4F, 0F, a);
		if (t < 7F) return Mth.lerp((t - 4F) / 3F, a, b);
		if (t < 9F) return Mth.lerp((t - 7F) / 2F, b, c);
		return Mth.lerp((t - 9F) / 3F, c, 0F);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
		// 轴心在脚底；缩放几何但保持 UV 像素尺寸。
		root.xScale = root.yScale = root.zScale = 0.5F;
		root.render(poseStack, consumer, light, overlay, color);
	}
}