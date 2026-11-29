package ctn.stoneadventure.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Mob;

public class StonePuppetModel<T extends Mob> extends HumanoidModel<T> {
   public StonePuppetModel(ModelPart root) {
      super(root);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
      if (entity.isAggressive()) {
         this.rightArm.xRot = (float) (-Math.PI / 2);
         this.rightArm.yRot = 0.0F;
         this.rightArm.zRot = 0.0F;
         this.leftArm.xRot = (float) (-Math.PI / 2);
         this.leftArm.yRot = 0.0F;
         this.leftArm.zRot = 0.0F;
      }
   }
}
