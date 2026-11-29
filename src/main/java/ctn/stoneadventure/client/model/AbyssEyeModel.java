package ctn.stoneadventure.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ctn.stoneadventure.common.entity.monster.AbyssEyeEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class AbyssEyeModel extends EntityModel<AbyssEyeEntity> {
   public static final int TEX_WIDTH = 128;
   public static final int TEX_HEIGHT = 128;
   private static final float ORB_Y = 0.0F;
   private final ModelPart root;
   private final ModelPart orb;
   private final ModelPart iris;
   private final ModelPart[] tendrils;

   public AbyssEyeModel(ModelPart root) {
      this.root = root.getChild("bone");
      this.orb = this.root.getChild("orb");
      this.iris = this.orb.getChild("iris");
      this.tendrils = new ModelPart[]{
         this.orb.getChild("tendril_1"), this.orb.getChild("tendril_2"), this.orb.getChild("tendril_3"), this.orb.getChild("tendril_4")
      };
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      PartDefinition bone = root.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition p_orb = bone.addOrReplaceChild(
         "orb",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-13.0F, -11.0F, -8.0F, 26.0F, 22.0F, 12.0F, CubeDeformation.NONE)
            .texOffs(0, 34)
            .addBox(-10.0F, -12.0F, -11.0F, 20.0F, 4.0F, 7.0F, CubeDeformation.NONE)
            .texOffs(54, 34)
            .addBox(-10.0F, 8.0F, -11.0F, 20.0F, 4.0F, 7.0F, CubeDeformation.NONE)
            .texOffs(0, 45)
            .addBox(-14.0F, -8.0F, -11.0F, 4.0F, 16.0F, 7.0F, CubeDeformation.NONE)
            .texOffs(22, 45)
            .addBox(10.0F, -8.0F, -11.0F, 4.0F, 16.0F, 7.0F, CubeDeformation.NONE)
            .texOffs(44, 45)
            .addBox(-16.0F, -9.0F, -9.0F, 3.0F, 3.0F, 9.0F, CubeDeformation.NONE)
            .texOffs(68, 45)
            .addBox(13.0F, -9.0F, -9.0F, 3.0F, 3.0F, 9.0F, CubeDeformation.NONE)
            .texOffs(92, 45)
            .addBox(-2.0F, -16.0F, -9.0F, 4.0F, 4.0F, 8.0F, CubeDeformation.NONE)
            .texOffs(0, 68)
            .addBox(-9.0F, -8.0F, -10.0F, 18.0F, 16.0F, 2.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition p_iris = p_orb.addOrReplaceChild(
         "iris",
         CubeListBuilder.create()
            .texOffs(40, 68)
            .addBox(-5.0F, -5.0F, -1.0F, 10.0F, 10.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(64, 68)
            .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 1.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, 0.0F, -11.0F)
      );
      PartDefinition p_tendril_1 = p_orb.addOrReplaceChild(
         "tendril_1",
         CubeListBuilder.create().texOffs(74, 68).addBox(0.0F, 0.0F, 0.0F, 2.0F, 7.0F, 2.0F, CubeDeformation.NONE),
         PartPose.offset(-11.0F, 12.0F, -6.0F)
      );
      PartDefinition p_tendril_2 = p_orb.addOrReplaceChild(
         "tendril_2",
         CubeListBuilder.create().texOffs(82, 68).addBox(0.0F, 0.0F, 0.0F, 2.0F, 10.0F, 2.0F, CubeDeformation.NONE),
         PartPose.offset(-4.0F, 12.0F, -8.0F)
      );
      PartDefinition p_tendril_3 = p_orb.addOrReplaceChild(
         "tendril_3",
         CubeListBuilder.create().texOffs(90, 68).addBox(0.0F, 0.0F, 0.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
         PartPose.offset(3.0F, 12.0F, -7.0F)
      );
      PartDefinition p_tendril_4 = p_orb.addOrReplaceChild(
         "tendril_4",
         CubeListBuilder.create().texOffs(98, 68).addBox(0.0F, 0.0F, 0.0F, 2.0F, 5.0F, 2.0F, CubeDeformation.NONE),
         PartPose.offset(9.0F, 12.0F, -5.0F)
      );
      return LayerDefinition.create(mesh, 128, 128);
   }

   public void setupAnim(AbyssEyeEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.orb.y = 0.0F + Mth.sin(ageInTicks * 0.06F) * 1.4F;
      this.orb.xRot = Mth.sin(ageInTicks * 0.031F) * 0.05F + headPitch * (float) (Math.PI / 180.0) * 0.35F;
      this.orb.yRot = Mth.clamp(netHeadYaw, -70.0F, 70.0F) * (float) (Math.PI / 180.0) * 0.45F;
      this.orb.zRot = Mth.sin(ageInTicks * 0.023F) * 0.03F;
      float pulse = 1.0F + Mth.sin(ageInTicks * 0.09F) * 0.07F;
      this.iris.xScale = pulse;
      this.iris.yScale = pulse;
      this.iris.zScale = 1.0F;

      for (int i = 0; i < this.tendrils.length; i++) {
         float phase = ageInTicks * 0.11F + i * 0.9F;
         this.tendrils[i].xRot = Mth.sin(phase) * 0.16F;
         this.tendrils[i].zRot = Mth.cos(phase * 0.8F) * 0.1F;
      }
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
      this.root.render(poseStack, buffer, packedLight, packedOverlay);
   }
}
