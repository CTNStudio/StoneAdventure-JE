package ctn.stoneadventure.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ctn.stoneadventure.common.entity.monster.AbyssWormEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class AbyssWormModel extends EntityModel<AbyssWormEntity> {
   public static final int TEX_WIDTH = 128;
   public static final int TEX_HEIGHT = 128;
   private final ModelPart root;
   private final ModelPart head;
   private final ModelPart[] segments;

   public AbyssWormModel(ModelPart root) {
      this.root = root.getChild("bone");
      this.head = this.root.getChild("head");
      ModelPart seg1 = this.head.getChild("seg_1");
      ModelPart seg2 = seg1.getChild("seg_2");
      ModelPart seg3 = seg2.getChild("seg_3");
      ModelPart seg4 = seg3.getChild("seg_4");
      ModelPart seg5 = seg4.getChild("seg_5");
      ModelPart seg6 = seg5.getChild("seg_6");
      ModelPart tail = seg6.getChild("tail");
      this.segments = new ModelPart[]{seg1, seg2, seg3, seg4, seg5, seg6, tail};
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      PartDefinition bone = root.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition p_head = bone.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, -3.0F, -4.0F, 8.0F, 6.0F, 8.0F, CubeDeformation.NONE)
            .texOffs(32, 0)
            .addBox(-6.0F, -2.0F, -4.0F, 2.0F, 2.0F, 4.0F, CubeDeformation.NONE)
            .texOffs(44, 0)
            .addBox(4.0F, -2.0F, -4.0F, 2.0F, 2.0F, 4.0F, CubeDeformation.NONE)
            .texOffs(56, 0)
            .addBox(-2.0F, -4.0F, -1.0F, 4.0F, 1.0F, 5.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, 20.0F, -9.0F)
      );
      PartDefinition p_seg_1 = p_head.addOrReplaceChild(
         "seg_1", CubeListBuilder.create().texOffs(74, 0).addBox(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 5.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, 4.0F)
      );
      PartDefinition p_seg_2 = p_seg_1.addOrReplaceChild(
         "seg_2", CubeListBuilder.create().texOffs(98, 0).addBox(-3.0F, -2.5F, 0.0F, 6.0F, 5.0F, 5.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, 4.0F)
      );
      PartDefinition p_seg_3 = p_seg_2.addOrReplaceChild(
         "seg_3", CubeListBuilder.create().texOffs(0, 14).addBox(-3.0F, -2.0F, 0.0F, 6.0F, 4.0F, 5.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, 4.0F)
      );
      PartDefinition p_seg_4 = p_seg_3.addOrReplaceChild(
         "seg_4",
         CubeListBuilder.create().texOffs(22, 14).addBox(-2.5F, -1.5F, 0.0F, 5.0F, 3.0F, 5.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, 0.0F, 4.0F)
      );
      PartDefinition p_seg_5 = p_seg_4.addOrReplaceChild(
         "seg_5",
         CubeListBuilder.create().texOffs(42, 14).addBox(-2.0F, -1.0F, 0.0F, 4.0F, 2.0F, 5.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, 0.0F, 4.0F)
      );
      PartDefinition p_seg_6 = p_seg_5.addOrReplaceChild(
         "seg_6",
         CubeListBuilder.create().texOffs(60, 14).addBox(-1.5F, -1.0F, 0.0F, 3.0F, 2.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, 0.0F, 4.0F)
      );
      PartDefinition p_tail = p_seg_6.addOrReplaceChild(
         "tail", CubeListBuilder.create().texOffs(74, 14).addBox(-1.0F, -0.5F, 0.0F, 2.0F, 1.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, 3.0F)
      );
      return LayerDefinition.create(mesh, 128, 128);
   }

   public void setupAnim(AbyssWormEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.head.yRot = Mth.clamp(netHeadYaw, -60.0F, 60.0F) * (float) (Math.PI / 180.0);
      this.head.xRot = headPitch * (float) (Math.PI / 180.0) * 0.5F;
      float amp = 0.1F + limbSwingAmount * 0.3F;
      float speed = 0.3F + limbSwingAmount * 0.35F;

      for (int i = 0; i < this.segments.length; i++) {
         ModelPart part = this.segments[i];
         float phase = ageInTicks * speed - i * 0.85F;
         part.yRot = Mth.sin(phase) * amp;
         part.xRot = Mth.cos(phase * 0.7F) * amp * 0.25F;
      }
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
      this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
   }
}
