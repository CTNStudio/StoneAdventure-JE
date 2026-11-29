package ctn.stoneadventure.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BowItem;

public class StoneShooterModel<T extends Mob> extends HumanoidModel<T> {
	public StoneShooterModel(ModelPart root) {
		super(root);
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
		if (entity.isAggressive() && entity.getMainHandItem().getItem() instanceof BowItem) {
			boolean rightHanded = entity.getMainArm() == HumanoidArm.RIGHT;
			// TODO - 左右手两个分支的赋值完全相同，疑似原实现想镜像双臂姿态，待与原版核对后再定
			if (rightHanded) {
				this.rightArm.xRot = -1.5F;
				this.rightArm.yRot = -0.2F;
				this.leftArm.xRot = -1.5F;
				this.leftArm.yRot = 0.2F;
			} else {
				this.leftArm.xRot = -1.5F;
				this.leftArm.yRot = 0.2F;
				this.rightArm.xRot = -1.5F;
				this.rightArm.yRot = -0.2F;
			}
		}
	}
}
