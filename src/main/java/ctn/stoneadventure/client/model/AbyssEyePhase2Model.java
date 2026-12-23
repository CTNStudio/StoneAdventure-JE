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

/** 深渊之眼 · 第二形态。与第一形态共用实体，单独烘焙模型层并绑定 abyss_eye_phase2.png。 */
public class AbyssEyePhase2Model extends EntityModel<AbyssEyeEntity> {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 128;
    private final ModelPart root, orb, iris, halo, watchR, watchL;
    private final ModelPart[] tendrils = new ModelPart[4];
    private final ModelPart[] bends = new ModelPart[4];
    private final ModelPart[] tips = new ModelPart[4];

    public AbyssEyePhase2Model(ModelPart root) {
        this.root = root.getChild("bone");
        orb = this.root.getChild("orb");
        iris = orb.getChild("iris");
        halo = orb.getChild("halo");
        watchR = orb.getChild("watch_r");
        watchL = orb.getChild("watch_l");
        for (int i = 0; i < 4; i++) {
            String name = "tendril_" + (i + 1);
            tendrils[i] = orb.getChild(name);
            bends[i] = tendrils[i].getChild(name + "_bend");
            tips[i] = bends[i].getChild(name + "_tip");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition bone = root.addOrReplaceChild("bone", CubeListBuilder.create(),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition orb = bone.addOrReplaceChild("orb", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-13F, -11F, -8F, 26F, 22F, 12F, CubeDeformation.NONE)
            .texOffs(76, 0).addBox(-11.5F, -10F, -3F, 23F, 20F, 10F, CubeDeformation.NONE)
            .texOffs(198, 0).addBox(-8.5F, -8F, 3F, 17F, 16F, 7F, CubeDeformation.NONE)
            .texOffs(40, 56).addBox(-5.5F, -5.5F, 9F, 11F, 11F, 2F, CubeDeformation.NONE)
            .texOffs(0, 34).addBox(-12F, -9F, -11F, 24F, 18F, 4F, CubeDeformation.NONE)
            .texOffs(56, 34).addBox(-9.5F, -8.5F, -12F, 19F, 17F, 2F, CubeDeformation.NONE)
            .texOffs(66, 56).addBox(-9.5F, 8.3F, -12F, 19F, 4F, 9F, CubeDeformation.NONE)
            .texOffs(118, 71).addBox(-5F, 10.3F, -13F, 10F, 3F, 5F, CubeDeformation.NONE)
            .texOffs(170, 34).addBox(-10.5F, -12.5F, -11.6F, 21F, 5F, 10F, CubeDeformation.NONE)
            .texOffs(222, 56).addBox(-4.5F, -14.3F, -8.5F, 9F, 3F, 7F, CubeDeformation.NONE)
            .texOffs(158, 56).addBox(-2.5F, -18.8F, -7.6F, 5F, 6F, 5F, CubeDeformation.NONE)
            .texOffs(126, 81).addBox(-1.5F, -20.8F, -6.6F, 3F, 3F, 3F, CubeDeformation.NONE)
            .texOffs(42, 88).addBox(-0.5F, -22.6F, -5.6F, 1F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offset(0F, -13F, 0F));
        orb.addOrReplaceChild("back_sigil", CubeListBuilder.create()
            .texOffs(74, 71).addBox(-3.5F, -3.5F, -0.5F, 7F, 7F, 2F, CubeDeformation.NONE)
            .texOffs(222, 81).addBox(-2F, -2F, 1F, 4F, 4F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 0F, 11F, 0F, 0F, 0.78539816F));
        orb.addOrReplaceChild("iris", CubeListBuilder.create()
            .texOffs(98, 34).addBox(-8F, -8F, -2.5F, 16F, 16F, 3F, CubeDeformation.NONE),
            PartPose.offset(0F, 0F, -12F));
        orb.addOrReplaceChild("forehead", CubeListBuilder.create()
            .texOffs(0, 71).addBox(-3F, -3F, -2F, 6F, 6F, 4F, CubeDeformation.NONE)
            .texOffs(114, 81).addBox(-2F, -2F, -3.3F, 4F, 4F, 2F, CubeDeformation.NONE)
            .texOffs(36, 88).addBox(-1F, -1F, -3.9F, 2F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, -12F, -11F, 0F, 0F, 0.78539816F));
        orb.addOrReplaceChild("cheek_r", CubeListBuilder.create()
            .texOffs(142, 0).addBox(-1.1F, -8F, -5.5F, 3F, 16F, 11F, CubeDeformation.NONE)
            .texOffs(170, 0).addBox(0.4F, -7.5F, -5F, 4F, 15F, 10F, CubeDeformation.NONE)
            .texOffs(232, 34).addBox(2.5F, -7F, -3.5F, 3F, 8F, 7F, CubeDeformation.NONE)
            .texOffs(0, 56).addBox(-1.2F, -5.5F, -8.3F, 3F, 11F, 4F, CubeDeformation.NONE)
            .texOffs(222, 71).addBox(-0.1F, -4F, -8.85F, 1F, 6F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(12F, 0F, -5F, 0F, 0.15707963F, -0.08726646F));
        orb.addOrReplaceChild("upper_lid_r", CubeListBuilder.create()
            .texOffs(20, 71).addBox(-0.5F, -3.3F, -3.5F, 13F, 4F, 6F, CubeDeformation.NONE)
            .texOffs(46, 88).addBox(1.7F, 0F, -3.4F, 11F, 1F, 2F, CubeDeformation.NONE)
            .texOffs(138, 81).addBox(8F, -2.9F, -2.7F, 8F, 2F, 4F, CubeDeformation.NONE)
            .texOffs(72, 88).addBox(15.5F, -2.7F, -1.7F, 3F, 1F, 2F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(3F, -8.1F, -11F, 0F, 0F, -0.31415927F));
        orb.addOrReplaceChild("lower_lid_r", CubeListBuilder.create()
            .texOffs(148, 71).addBox(-0.5F, -0.8F, -2.8F, 11F, 3F, 5F, CubeDeformation.NONE)
            .texOffs(82, 88).addBox(2.5F, -0.95F, -2.9F, 7F, 1F, 2F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(4F, 8.8F, -11F, 0F, 0F, -0.29670597F));
        PartDefinition horn_r = orb.addOrReplaceChild("horn_r", CubeListBuilder.create()
            .texOffs(14, 56).addBox(-3F, -7.4F, -3.5F, 6F, 8F, 7F, CubeDeformation.NONE)
            .texOffs(226, 71).addBox(-2.5F, -8.6F, -2.5F, 5F, 2F, 5F, CubeDeformation.NONE)
            .texOffs(180, 71).addBox(2.2F, -8F, -1.5F, 2F, 5F, 3F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(9F, -10F, -4F, -0.17453293F, 0F, 0.48869219F));
        horn_r.addOrReplaceChild("horn_tip_r", CubeListBuilder.create()
            .texOffs(58, 71).addBox(-2F, -5.6F, -2F, 4F, 6F, 4F, CubeDeformation.NONE)
            .texOffs(0, 81).addBox(-1.9F, -8.5F, -1.5F, 3F, 4F, 3F, CubeDeformation.NONE)
            .texOffs(24, 88).addBox(-1.5F, -10.9F, -0.5F, 1F, 3F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, -8F, 0F, 0F, 0F, -0.61086524F));
        orb.addOrReplaceChild("fang_r", CubeListBuilder.create()
            .texOffs(178, 56).addBox(-2F, -1F, -2.5F, 4F, 6F, 5F, CubeDeformation.NONE)
            .texOffs(162, 81).addBox(-1.5F, 4.5F, -1.5F, 3F, 3F, 3F, CubeDeformation.NONE)
            .texOffs(100, 88).addBox(-0.5F, 7.4F, -0.5F, 1F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(9F, 10F, -7F, 0.10471976F, 0F, -0.40142573F));
        PartDefinition watch_r = orb.addOrReplaceChild("watch_r", CubeListBuilder.create()
            .texOffs(136, 34).addBox(-5F, -5F, -3.5F, 10F, 10F, 7F, CubeDeformation.NONE)
            .texOffs(122, 56).addBox(-4.5F, -4.5F, -5.2F, 9F, 9F, 3F, CubeDeformation.NONE)
            .texOffs(92, 71).addBox(-3.5F, -3.5F, -6.4F, 7F, 7F, 2F, CubeDeformation.NONE)
            .texOffs(12, 81).addBox(-4F, -6F, -4.7F, 8F, 2F, 5F, CubeDeformation.NONE)
            .texOffs(38, 81).addBox(-3.5F, 4F, -4.7F, 7F, 2F, 5F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(26F, 0F, -5F, 0F, -0.15707963F, 0F));
        watch_r.addOrReplaceChild("watch_wingd_r", CubeListBuilder.create()
            .texOffs(196, 56).addBox(-1.5F, -0.5F, -2F, 3F, 7F, 4F, CubeDeformation.NONE)
            .texOffs(232, 81).addBox(-1F, 6.1F, -1F, 2F, 3F, 2F, CubeDeformation.NONE)
            .texOffs(104, 88).addBox(-0.5F, 9F, -0.5F, 1F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(3F, 3F, -1F, 0F, 0F, -0.66322512F));
        watch_r.addOrReplaceChild("watch_wingu_r", CubeListBuilder.create()
            .texOffs(196, 56).addBox(-1.5F, -6.5F, -2F, 3F, 7F, 4F, CubeDeformation.NONE)
            .texOffs(232, 81).addBox(-1F, -9.1F, -1F, 2F, 3F, 2F, CubeDeformation.NONE)
            .texOffs(104, 88).addBox(-0.5F, -11F, -0.5F, 1F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(3F, -3F, -1F, 0F, 0F, 0.66322512F));
        watch_r.addOrReplaceChild("watch_star_r", CubeListBuilder.create()
            .texOffs(190, 71).addBox(-2F, -2F, -2F, 4F, 4F, 4F, CubeDeformation.NONE)
            .texOffs(108, 88).addBox(-1F, -1F, -2.7F, 2F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(6F, 0F, 0F, 0F, 0F, -0.78539816F));
        orb.addOrReplaceChild("cheek_l", CubeListBuilder.create()
            .texOffs(142, 0).addBox(-1.9F, -8F, -5.5F, 3F, 16F, 11F, CubeDeformation.NONE)
            .texOffs(170, 0).addBox(-4.4F, -7.5F, -5F, 4F, 15F, 10F, CubeDeformation.NONE)
            .texOffs(232, 34).addBox(-5.5F, -7F, -3.5F, 3F, 8F, 7F, CubeDeformation.NONE)
            .texOffs(0, 56).addBox(-1.8F, -5.5F, -8.3F, 3F, 11F, 4F, CubeDeformation.NONE)
            .texOffs(222, 71).addBox(-0.9F, -4F, -8.85F, 1F, 6F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-12F, 0F, -5F, 0F, -0.15707963F, 0.08726646F));
        orb.addOrReplaceChild("upper_lid_l", CubeListBuilder.create()
            .texOffs(20, 71).addBox(-12.5F, -3.3F, -3.5F, 13F, 4F, 6F, CubeDeformation.NONE)
            .texOffs(46, 88).addBox(-12.7F, 0F, -3.4F, 11F, 1F, 2F, CubeDeformation.NONE)
            .texOffs(138, 81).addBox(-16F, -2.9F, -2.7F, 8F, 2F, 4F, CubeDeformation.NONE)
            .texOffs(72, 88).addBox(-18.5F, -2.7F, -1.7F, 3F, 1F, 2F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-3F, -8.1F, -11F, 0F, 0F, 0.31415927F));
        orb.addOrReplaceChild("lower_lid_l", CubeListBuilder.create()
            .texOffs(148, 71).addBox(-10.5F, -0.8F, -2.8F, 11F, 3F, 5F, CubeDeformation.NONE)
            .texOffs(82, 88).addBox(-9.5F, -0.95F, -2.9F, 7F, 1F, 2F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-4F, 8.8F, -11F, 0F, 0F, 0.29670597F));
        PartDefinition horn_l = orb.addOrReplaceChild("horn_l", CubeListBuilder.create()
            .texOffs(14, 56).addBox(-3F, -7.4F, -3.5F, 6F, 8F, 7F, CubeDeformation.NONE)
            .texOffs(226, 71).addBox(-2.5F, -8.6F, -2.5F, 5F, 2F, 5F, CubeDeformation.NONE)
            .texOffs(180, 71).addBox(-4.2F, -8F, -1.5F, 2F, 5F, 3F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-9F, -10F, -4F, -0.17453293F, 0F, -0.48869219F));
        horn_l.addOrReplaceChild("horn_tip_l", CubeListBuilder.create()
            .texOffs(58, 71).addBox(-2F, -5.6F, -2F, 4F, 6F, 4F, CubeDeformation.NONE)
            .texOffs(0, 81).addBox(-1.1F, -8.5F, -1.5F, 3F, 4F, 3F, CubeDeformation.NONE)
            .texOffs(24, 88).addBox(0.5F, -10.9F, -0.5F, 1F, 3F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, -8F, 0F, 0F, 0F, 0.61086524F));
        orb.addOrReplaceChild("fang_l", CubeListBuilder.create()
            .texOffs(178, 56).addBox(-2F, -1F, -2.5F, 4F, 6F, 5F, CubeDeformation.NONE)
            .texOffs(162, 81).addBox(-1.5F, 4.5F, -1.5F, 3F, 3F, 3F, CubeDeformation.NONE)
            .texOffs(100, 88).addBox(-0.5F, 7.4F, -0.5F, 1F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-9F, 10F, -7F, 0.10471976F, 0F, 0.40142573F));
        PartDefinition watch_l = orb.addOrReplaceChild("watch_l", CubeListBuilder.create()
            .texOffs(136, 34).addBox(-5F, -5F, -3.5F, 10F, 10F, 7F, CubeDeformation.NONE)
            .texOffs(122, 56).addBox(-4.5F, -4.5F, -5.2F, 9F, 9F, 3F, CubeDeformation.NONE)
            .texOffs(92, 71).addBox(-3.5F, -3.5F, -6.4F, 7F, 7F, 2F, CubeDeformation.NONE)
            .texOffs(12, 81).addBox(-4F, -6F, -4.7F, 8F, 2F, 5F, CubeDeformation.NONE)
            .texOffs(38, 81).addBox(-3.5F, 4F, -4.7F, 7F, 2F, 5F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-26F, 0F, -5F, 0F, 0.15707963F, 0F));
        watch_l.addOrReplaceChild("watch_wingd_l", CubeListBuilder.create()
            .texOffs(196, 56).addBox(-1.5F, -0.5F, -2F, 3F, 7F, 4F, CubeDeformation.NONE)
            .texOffs(232, 81).addBox(-1F, 6.1F, -1F, 2F, 3F, 2F, CubeDeformation.NONE)
            .texOffs(104, 88).addBox(-0.5F, 9F, -0.5F, 1F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-3F, 3F, -1F, 0F, 0F, 0.66322512F));
        watch_l.addOrReplaceChild("watch_wingu_l", CubeListBuilder.create()
            .texOffs(196, 56).addBox(-1.5F, -6.5F, -2F, 3F, 7F, 4F, CubeDeformation.NONE)
            .texOffs(232, 81).addBox(-1F, -9.1F, -1F, 2F, 3F, 2F, CubeDeformation.NONE)
            .texOffs(104, 88).addBox(-0.5F, -11F, -0.5F, 1F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-3F, -3F, -1F, 0F, 0F, -0.66322512F));
        watch_l.addOrReplaceChild("watch_star_l", CubeListBuilder.create()
            .texOffs(190, 71).addBox(-2F, -2F, -2F, 4F, 4F, 4F, CubeDeformation.NONE)
            .texOffs(108, 88).addBox(-1F, -1F, -2.7F, 2F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-6F, 0F, 0F, 0F, 0F, 0.78539816F));
        PartDefinition tendril_1 = orb.addOrReplaceChild("tendril_1", CubeListBuilder.create()
            .texOffs(206, 71).addBox(-2F, -1F, -2F, 4F, 4F, 4F, CubeDeformation.NONE)
            .texOffs(210, 56).addBox(-1.5F, 0F, -1.5F, 3F, 8F, 3F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(10F, 10.6F, -3F, -0.12217305F, 0F, -0.66322512F));
        PartDefinition tendril_1_bend = tendril_1.addOrReplaceChild("tendril_1_bend", CubeListBuilder.create()
            .texOffs(174, 81).addBox(-2F, -1F, -2F, 4F, 2F, 4F, CubeDeformation.NONE)
            .texOffs(110, 71).addBox(-1F, 0F, -1F, 2F, 7F, 2F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 8F, 0F, 0.2443461F, 0F, 0.31415927F));
        tendril_1_bend.addOrReplaceChild("tendril_1_tip", CubeListBuilder.create()
            .texOffs(240, 81).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F, CubeDeformation.NONE)
            .texOffs(190, 81).addBox(-1F, 0F, -1F, 2F, 4F, 2F, CubeDeformation.NONE)
            .texOffs(28, 88).addBox(-0.5F, 3.5F, -0.5F, 1F, 3F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 7F, 0F, 0.12217305F, 0F, 0.80285146F));
        PartDefinition tendril_2 = orb.addOrReplaceChild("tendril_2", CubeListBuilder.create()
            .texOffs(206, 71).addBox(-2F, -1F, -2F, 4F, 4F, 4F, CubeDeformation.NONE)
            .texOffs(146, 56).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(3.5F, 10.6F, -7F, -0.12217305F, 0F, -0.20943951F));
        PartDefinition tendril_2_bend = tendril_2.addOrReplaceChild("tendril_2_bend", CubeListBuilder.create()
            .texOffs(174, 81).addBox(-2F, -1F, -2F, 4F, 2F, 4F, CubeDeformation.NONE)
            .texOffs(110, 71).addBox(-1F, 0F, -1F, 2F, 7F, 2F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 9F, 0F, 0.2443461F, 0F, 0.41887902F));
        tendril_2_bend.addOrReplaceChild("tendril_2_tip", CubeListBuilder.create()
            .texOffs(240, 81).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F, CubeDeformation.NONE)
            .texOffs(190, 81).addBox(-1F, 0F, -1F, 2F, 4F, 2F, CubeDeformation.NONE)
            .texOffs(28, 88).addBox(-0.5F, 3.5F, -0.5F, 1F, 3F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 7F, 0F, 0.12217305F, 0F, -0.45378561F));
        PartDefinition tendril_3 = orb.addOrReplaceChild("tendril_3", CubeListBuilder.create()
            .texOffs(206, 71).addBox(-2F, -1F, -2F, 4F, 4F, 4F, CubeDeformation.NONE)
            .texOffs(210, 56).addBox(-1.5F, 0F, -1.5F, 3F, 8F, 3F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-3.5F, 10.6F, -6F, -0.12217305F, 0F, 0.26179939F));
        PartDefinition tendril_3_bend = tendril_3.addOrReplaceChild("tendril_3_bend", CubeListBuilder.create()
            .texOffs(174, 81).addBox(-2F, -1F, -2F, 4F, 2F, 4F, CubeDeformation.NONE)
            .texOffs(110, 71).addBox(-1F, 0F, -1F, 2F, 7F, 2F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 8F, 0F, 0.2443461F, 0F, -0.50614548F));
        tendril_3_bend.addOrReplaceChild("tendril_3_tip", CubeListBuilder.create()
            .texOffs(240, 81).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F, CubeDeformation.NONE)
            .texOffs(190, 81).addBox(-1F, 0F, -1F, 2F, 4F, 2F, CubeDeformation.NONE)
            .texOffs(28, 88).addBox(-0.5F, 3.5F, -0.5F, 1F, 3F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 7F, 0F, 0.12217305F, 0F, 0.59341195F));
        PartDefinition tendril_4 = orb.addOrReplaceChild("tendril_4", CubeListBuilder.create()
            .texOffs(206, 71).addBox(-2F, -1F, -2F, 4F, 4F, 4F, CubeDeformation.NONE)
            .texOffs(210, 56).addBox(-1.5F, 0F, -1.5F, 3F, 8F, 3F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-10F, 10.6F, -2F, -0.12217305F, 0F, 0.6981317F));
        PartDefinition tendril_4_bend = tendril_4.addOrReplaceChild("tendril_4_bend", CubeListBuilder.create()
            .texOffs(174, 81).addBox(-2F, -1F, -2F, 4F, 2F, 4F, CubeDeformation.NONE)
            .texOffs(110, 71).addBox(-1F, 0F, -1F, 2F, 7F, 2F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 8F, 0F, 0.2443461F, 0F, -0.27925268F));
        tendril_4_bend.addOrReplaceChild("tendril_4_tip", CubeListBuilder.create()
            .texOffs(240, 81).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F, CubeDeformation.NONE)
            .texOffs(190, 81).addBox(-1F, 0F, -1F, 2F, 4F, 2F, CubeDeformation.NONE)
            .texOffs(28, 88).addBox(-0.5F, 3.5F, -0.5F, 1F, 3F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 7F, 0F, 0.12217305F, 0F, -0.89011792F));
        PartDefinition halo = orb.addOrReplaceChild("halo", CubeListBuilder.create(),
            PartPose.offset(0F, -9F, 13F));
        PartDefinition shard_00 = halo.addOrReplaceChild("shard_00", CubeListBuilder.create()
            .texOffs(62, 81).addBox(-4.5F, -31.5F, -2F, 9F, 3F, 4F, CubeDeformation.NONE)
            .texOffs(0, 88).addBox(-4F, -28.98F, -2.25F, 8F, 1F, 4F, CubeDeformation.NONE)
            .texOffs(120, 88).addBox(-3.5F, -30.5F, -2.58F, 7F, 1F, 1F, CubeDeformation.NONE)
            .texOffs(210, 81).addBox(-1.5F, -33.9F, -1.5F, 3F, 3F, 3F, CubeDeformation.NONE)
            .texOffs(32, 88).addBox(-0.5F, -36.3F, -0.5F, 1F, 3F, 1F, CubeDeformation.NONE),
            PartPose.offset(0F, 0F, 0F));
        shard_00.addOrReplaceChild("rune_00", CubeListBuilder.create()
            .texOffs(198, 81).addBox(-2F, -2F, -3.6F, 4F, 4F, 2F, CubeDeformation.NONE)
            .texOffs(114, 88).addBox(-1F, -1F, -4.15F, 2F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, -30F, 0F, 0F, 0F, 0.78539816F));
        halo.addOrReplaceChild("shard_01", CubeListBuilder.create()
            .texOffs(88, 81).addBox(-4.5F, -32.1F, -1.1F, 9F, 3F, 4F, CubeDeformation.NONE)
            .texOffs(0, 88).addBox(-4F, -29.58F, -1.35F, 8F, 1F, 4F, CubeDeformation.NONE)
            .texOffs(120, 88).addBox(-3.5F, -31.1F, -1.68F, 7F, 1F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.33161256F));
        PartDefinition shard_02 = halo.addOrReplaceChild("shard_02", CubeListBuilder.create()
            .texOffs(62, 81).addBox(-4.5F, -31.5F, -2F, 9F, 3F, 4F, CubeDeformation.NONE)
            .texOffs(0, 88).addBox(-4F, -28.98F, -2.25F, 8F, 1F, 4F, CubeDeformation.NONE)
            .texOffs(120, 88).addBox(-3.5F, -30.5F, -2.58F, 7F, 1F, 1F, CubeDeformation.NONE)
            .texOffs(210, 81).addBox(-1.5F, -33.9F, -1.5F, 3F, 3F, 3F, CubeDeformation.NONE)
            .texOffs(32, 88).addBox(-0.5F, -36.3F, -0.5F, 1F, 3F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.66322512F));
        shard_02.addOrReplaceChild("rune_02", CubeListBuilder.create()
            .texOffs(198, 81).addBox(-2F, -2F, -3.6F, 4F, 4F, 2F, CubeDeformation.NONE)
            .texOffs(114, 88).addBox(-1F, -1F, -4.15F, 2F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, -30F, 0F, 0F, 0F, 0.78539816F));
        halo.addOrReplaceChild("shard_03", CubeListBuilder.create()
            .texOffs(88, 81).addBox(-4.5F, -32.1F, -1.1F, 9F, 3F, 4F, CubeDeformation.NONE)
            .texOffs(0, 88).addBox(-4F, -29.58F, -1.35F, 8F, 1F, 4F, CubeDeformation.NONE)
            .texOffs(120, 88).addBox(-3.5F, -31.1F, -1.68F, 7F, 1F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.99483767F));
        PartDefinition shard_04 = halo.addOrReplaceChild("shard_04", CubeListBuilder.create()
            .texOffs(62, 81).addBox(-4.5F, -31.5F, -2F, 9F, 3F, 4F, CubeDeformation.NONE)
            .texOffs(0, 88).addBox(-4F, -28.98F, -2.25F, 8F, 1F, 4F, CubeDeformation.NONE)
            .texOffs(120, 88).addBox(-3.5F, -30.5F, -2.58F, 7F, 1F, 1F, CubeDeformation.NONE)
            .texOffs(210, 81).addBox(-1.5F, -33.9F, -1.5F, 3F, 3F, 3F, CubeDeformation.NONE)
            .texOffs(32, 88).addBox(-0.5F, -36.3F, -0.5F, 1F, 3F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.32645023F));
        shard_04.addOrReplaceChild("rune_04", CubeListBuilder.create()
            .texOffs(198, 81).addBox(-2F, -2F, -3.6F, 4F, 4F, 2F, CubeDeformation.NONE)
            .texOffs(114, 88).addBox(-1F, -1F, -4.15F, 2F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, -30F, 0F, 0F, 0F, 0.78539816F));
        PartDefinition shard_12 = halo.addOrReplaceChild("shard_12", CubeListBuilder.create()
            .texOffs(62, 81).addBox(-4.5F, -31.5F, -2F, 9F, 3F, 4F, CubeDeformation.NONE)
            .texOffs(0, 88).addBox(-4F, -28.98F, -2.25F, 8F, 1F, 4F, CubeDeformation.NONE)
            .texOffs(120, 88).addBox(-3.5F, -30.5F, -2.58F, 7F, 1F, 1F, CubeDeformation.NONE)
            .texOffs(210, 81).addBox(-1.5F, -33.9F, -1.5F, 3F, 3F, 3F, CubeDeformation.NONE)
            .texOffs(32, 88).addBox(-0.5F, -36.3F, -0.5F, 1F, 3F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -1.32645023F));
        shard_12.addOrReplaceChild("rune_12", CubeListBuilder.create()
            .texOffs(198, 81).addBox(-2F, -2F, -3.6F, 4F, 4F, 2F, CubeDeformation.NONE)
            .texOffs(114, 88).addBox(-1F, -1F, -4.15F, 2F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, -30F, 0F, 0F, 0F, 0.78539816F));
        halo.addOrReplaceChild("shard_13", CubeListBuilder.create()
            .texOffs(88, 81).addBox(-4.5F, -32.1F, -1.1F, 9F, 3F, 4F, CubeDeformation.NONE)
            .texOffs(0, 88).addBox(-4F, -29.58F, -1.35F, 8F, 1F, 4F, CubeDeformation.NONE)
            .texOffs(120, 88).addBox(-3.5F, -31.1F, -1.68F, 7F, 1F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.99483767F));
        PartDefinition shard_14 = halo.addOrReplaceChild("shard_14", CubeListBuilder.create()
            .texOffs(62, 81).addBox(-4.5F, -31.5F, -2F, 9F, 3F, 4F, CubeDeformation.NONE)
            .texOffs(0, 88).addBox(-4F, -28.98F, -2.25F, 8F, 1F, 4F, CubeDeformation.NONE)
            .texOffs(120, 88).addBox(-3.5F, -30.5F, -2.58F, 7F, 1F, 1F, CubeDeformation.NONE)
            .texOffs(210, 81).addBox(-1.5F, -33.9F, -1.5F, 3F, 3F, 3F, CubeDeformation.NONE)
            .texOffs(32, 88).addBox(-0.5F, -36.3F, -0.5F, 1F, 3F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.66322512F));
        shard_14.addOrReplaceChild("rune_14", CubeListBuilder.create()
            .texOffs(198, 81).addBox(-2F, -2F, -3.6F, 4F, 4F, 2F, CubeDeformation.NONE)
            .texOffs(114, 88).addBox(-1F, -1F, -4.15F, 2F, 2F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, -30F, 0F, 0F, 0F, 0.78539816F));
        halo.addOrReplaceChild("shard_15", CubeListBuilder.create()
            .texOffs(88, 81).addBox(-4.5F, -32.1F, -1.1F, 9F, 3F, 4F, CubeDeformation.NONE)
            .texOffs(0, 88).addBox(-4F, -29.58F, -1.35F, 8F, 1F, 4F, CubeDeformation.NONE)
            .texOffs(120, 88).addBox(-3.5F, -31.1F, -1.68F, 7F, 1F, 1F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.33161256F));
        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }

    @Override
    public void setupAnim(AbyssEyeEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float f = ageInTicks * ((float) Math.PI / 40.0F);
        float rad = (float) Math.PI / 180.0F;
        float wave = Mth.sin(f);
        orb.y = -13.0F - 1.3F * wave;
        orb.xRot = (Mth.clamp(headPitch, -55.0F, 55.0F) * 0.35F - 2.5F * wave) * rad;
        orb.yRot = Mth.clamp(netHeadYaw, -70.0F, 70.0F) * 0.45F * rad;
        orb.zRot = 1.6F * Mth.cos(f) * rad;
        iris.xScale = iris.yScale = 1.0F + 0.048F * Mth.sin(2.0F * f);
        halo.zRot = 7.0F * wave * rad;
        watchR.y = -1.8F * Mth.sin(2.0F * f);
        watchL.y = -watchR.y;
        for (int i = 0; i < tendrils.length; i++) {
            float phase = f * 2.0F + i * 0.9F;
            tendrils[i].resetPose();
            bends[i].resetPose();
            tips[i].resetPose();
            tendrils[i].xRot -= 6.0F * Mth.sin(phase) * rad;
            tendrils[i].zRot += 5.0F * Mth.cos(phase) * rad;
            bends[i].zRot += 9.0F * Mth.cos(phase - 0.7F) * rad;
            tips[i].zRot += 12.0F * Mth.cos(phase - 1.4F) * rad;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
