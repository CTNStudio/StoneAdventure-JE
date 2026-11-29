package ctn.stoneadventure.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ctn.stoneadventure.common.entity.monster.AbyssalSentinelEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class AbyssalSentinelModel extends EntityModel<AbyssalSentinelEntity> {
   public static final int TEX_WIDTH = 128;
   public static final int TEX_HEIGHT = 128;
   private final ModelPart root;
   private final ModelPart body;
   private final ModelPart head;
   private final ModelPart armR;
   private final ModelPart armL;
   private final ModelPart legR;
   private final ModelPart legL;

   public AbyssalSentinelModel(ModelPart root) {
      this.root = root.getChild("bone");
      this.body = this.root.getChild("body");
      this.head = this.body.getChild("head");
      this.armR = this.body.getChild("arm_r");
      this.armL = this.body.getChild("arm_l");
      this.legR = this.root.getChild("leg_r");
      this.legL = this.root.getChild("leg_l");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      PartDefinition bone = root.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition p_body = bone.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 76)
            .addBox(-8.0F, 0.0F, -4.0F, 16.0F, 6.0F, 8.0F, CubeDeformation.NONE)
            .texOffs(0, 0)
            .addBox(-6.0F, -16.0F, -4.0F, 12.0F, 16.0F, 9.0F, CubeDeformation.NONE)
            .texOffs(60, 76)
            .addBox(-3.0F, -12.0F, -5.0F, 6.0F, 9.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(28, 46)
            .addBox(-12.0F, -17.0F, -5.0F, 7.0F, 6.0F, 10.0F, CubeDeformation.NONE)
            .texOffs(62, 46)
            .addBox(5.0F, -17.0F, -5.0F, 7.0F, 6.0F, 10.0F, CubeDeformation.NONE)
            .texOffs(0, 90)
            .addBox(-12.0F, -21.0F, -2.0F, 3.0F, 4.0F, 4.0F, CubeDeformation.NONE)
            .texOffs(14, 90)
            .addBox(9.0F, -21.0F, -2.0F, 3.0F, 4.0F, 4.0F, CubeDeformation.NONE)
            .texOffs(92, 76)
            .addBox(-3.0F, -18.0F, -3.0F, 6.0F, 3.0F, 6.0F, CubeDeformation.NONE)
            .texOffs(48, 76)
            .addBox(-2.0F, -15.0F, 5.0F, 4.0F, 10.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(92, 90)
            .addBox(-5.0F, -13.0F, 5.0F, 2.0F, 4.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(100, 90)
            .addBox(3.0F, -13.0F, 5.0F, 2.0F, 4.0F, 2.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, 3.0F, 0.0F)
      );
      PartDefinition p_head = p_body.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 25)
            .addBox(-6.0F, -11.0F, -5.0F, 12.0F, 11.0F, 10.0F, CubeDeformation.NONE)
            .texOffs(32, 98)
            .addBox(-6.0F, -11.0F, -6.0F, 12.0F, 3.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(108, 90)
            .addBox(-3.0F, 0.0F, -7.0F, 6.0F, 3.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(74, 76)
            .addBox(-2.0F, -16.0F, 0.0F, 4.0F, 5.0F, 5.0F, CubeDeformation.NONE)
            .texOffs(28, 90)
            .addBox(-7.5F, -12.0F, 2.0F, 3.0F, 4.0F, 3.0F, CubeDeformation.NONE)
            .texOffs(40, 90)
            .addBox(4.5F, -12.0F, 2.0F, 3.0F, 4.0F, 3.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, -17.0F, 0.0F)
      );
      PartDefinition p_arm_r = p_body.addOrReplaceChild(
         "arm_r",
         CubeListBuilder.create()
            .texOffs(44, 25)
            .addBox(-5.0F, -1.0F, -3.0F, 6.0F, 12.0F, 6.0F, CubeDeformation.NONE)
            .texOffs(92, 25)
            .addBox(-5.0F, 11.0F, -3.0F, 6.5F, 9.0F, 7.0F, CubeDeformation.NONE)
            .texOffs(96, 46)
            .addBox(-5.5F, 20.0F, -4.0F, 7.0F, 5.0F, 9.0F, CubeDeformation.NONE)
            .texOffs(52, 90)
            .addBox(-5.0F, 25.0F, -5.0F, 6.0F, 3.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(-6.5F, -12.0F, 0.0F)
      );
      PartDefinition p_arm_l = p_body.addOrReplaceChild(
         "arm_l",
         CubeListBuilder.create()
            .texOffs(68, 25)
            .addBox(-1.0F, -1.0F, -3.0F, 6.0F, 12.0F, 6.0F, CubeDeformation.NONE)
            .texOffs(0, 46)
            .addBox(-1.5F, 11.0F, -3.0F, 6.5F, 9.0F, 7.0F, CubeDeformation.NONE)
            .texOffs(0, 62)
            .addBox(-1.5F, 20.0F, -4.0F, 7.0F, 5.0F, 9.0F, CubeDeformation.NONE)
            .texOffs(72, 90)
            .addBox(-1.0F, 25.0F, -5.0F, 6.0F, 3.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(6.5F, -12.0F, 0.0F)
      );
      PartDefinition p_leg_r = bone.addOrReplaceChild(
         "leg_r",
         CubeListBuilder.create()
            .texOffs(42, 0)
            .addBox(-3.5F, -1.0F, -4.0F, 7.0F, 13.0F, 8.0F, CubeDeformation.NONE)
            .texOffs(32, 62)
            .addBox(-4.0F, 11.0F, -5.0F, 8.0F, 4.0F, 10.0F, CubeDeformation.NONE)
            .texOffs(0, 98)
            .addBox(-3.0F, 13.0F, -7.0F, 6.0F, 2.0F, 2.0F, CubeDeformation.NONE),
         PartPose.offset(-4.0F, 9.0F, 0.0F)
      );
      PartDefinition p_leg_l = bone.addOrReplaceChild(
         "leg_l",
         CubeListBuilder.create()
            .texOffs(72, 0)
            .addBox(-3.5F, -1.0F, -4.0F, 7.0F, 13.0F, 8.0F, CubeDeformation.NONE)
            .texOffs(68, 62)
            .addBox(-4.0F, 11.0F, -5.0F, 8.0F, 4.0F, 10.0F, CubeDeformation.NONE)
            .texOffs(16, 98)
            .addBox(-3.0F, 13.0F, -7.0F, 6.0F, 2.0F, 2.0F, CubeDeformation.NONE),
         PartPose.offset(4.0F, 9.0F, 0.0F)
      );
      return LayerDefinition.create(mesh, 128, 128);
   }

   public void setupAnim(AbyssalSentinelEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float partial = ageInTicks - Mth.floor(ageInTicks);
      float slam = entity.getSlamPose(partial);
      float shriek = entity.getShriekPose(partial);
      float swing = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
      float breathe = Mth.sin(ageInTicks * 0.06F) * 0.025F;
      this.head.yRot = netHeadYaw * (float) (Math.PI / 180.0);
      this.head.xRot = headPitch * (float) (Math.PI / 180.0) - shriek * 0.45F;
      this.body.xRot = 0.06F + breathe - slam * 0.25F - shriek * 0.12F;
      this.body.zRot = Mth.sin(ageInTicks * 0.04F) * 0.015F;
      this.legR.xRot = swing * 0.6F;
      this.legL.xRot = -swing * 0.6F;
      float armRWalk = -swing * 0.45F + 0.06F;
      float armLWalk = swing * 0.45F + 0.06F;
      this.armR.xRot = Mth.lerp(slam, armRWalk, -2.55F);
      this.armL.xRot = Mth.lerp(slam, armLWalk, -2.55F);
      this.armR.zRot = Mth.lerp(slam, -0.07F - breathe, -0.5F);
      this.armL.zRot = Mth.lerp(slam, 0.07F + breathe, 0.5F);
      this.armR.yRot = Mth.lerp(shriek, 0.0F, -0.35F);
      this.armL.yRot = Mth.lerp(shriek, 0.0F, 0.35F);
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
      this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
   }
}
