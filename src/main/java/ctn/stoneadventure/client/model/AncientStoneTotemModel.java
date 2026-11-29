package ctn.stoneadventure.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ctn.stoneadventure.common.entity.monster.AncientStoneTotemEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class AncientStoneTotemModel<T extends AncientStoneTotemEntity> extends EntityModel<T> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
      ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_totem"), "main"
   );
   private final ModelPart bone;
   private final ModelPart bottom;
   private final ModelPart middle;
   private final ModelPart top;

   public AncientStoneTotemModel(ModelPart root) {
      this.bone = root.getChild("bone");
      this.bottom = this.bone.getChild("bottom");
      this.middle = this.bone.getChild("middle");
      this.top = this.bone.getChild("top");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
      PartDefinition bottom = bone.addOrReplaceChild(
         "bottom",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-16.0F, -3.0F, 0.0F, 16.0F, 3.0F, 16.0F, new CubeDeformation(0.0F))
            .texOffs(28, 34)
            .addBox(-14.0F, -5.0F, 2.0F, 12.0F, 2.0F, 12.0F, new CubeDeformation(0.0F)),
         PartPose.offset(8.0F, 0.0F, -8.0F)
      );
      PartDefinition middle = bone.addOrReplaceChild(
         "middle",
         CubeListBuilder.create().texOffs(0, 19).addBox(-13.0F, -22.0F, 3.0F, 10.0F, 17.0F, 10.0F, new CubeDeformation(0.0F)),
         PartPose.offset(8.0F, 0.0F, -8.0F)
      );
      PartDefinition top = bone.addOrReplaceChild(
         "top",
         CubeListBuilder.create().texOffs(40, 19).addBox(-12.0F, -29.0F, 4.0F, 8.0F, 7.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(8.0F, 0.0F, -8.0F)
      );
      return LayerDefinition.create(meshdefinition, 128, 128);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
      poseStack.pushPose();
      float scale = 1.5F;
      poseStack.scale(scale, scale, scale);
      poseStack.translate(0.0, -0.5, 0.0);
      this.bone.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
      poseStack.popPose();
   }
}
