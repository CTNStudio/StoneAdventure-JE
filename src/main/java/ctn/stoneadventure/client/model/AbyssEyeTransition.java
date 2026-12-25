package ctn.stoneadventure.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ctn.stoneadventure.common.entity.monster.AbyssEyeEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import java.util.ArrayList;
import java.util.List;

public final class AbyssEyeTransition extends EntityModel<AbyssEyeEntity> {
    public static final int DURATION_TICKS = AbyssEyeEntity.PHASE_TWO_INTRO_TICKS;
    private float elapsedTicks;
    private MultiBufferSource buffers;
    private RenderType overlapType;
    private static final float RAD = (float) (Math.PI / 180.0);
    private final ModelPart root1 = AbyssEyeModel.createBodyLayer().bakeRoot();
    private final ModelPart root2 = AbyssEyePhase2Model.createBodyLayer().bakeRoot();
    private final AbyssEyeModel model1 = new AbyssEyeModel(root1);
    private final AbyssEyePhase2Model model2 = new AbyssEyePhase2Model(root2);
    private final Rig first = new Rig(root1.getChild("bone"));
    private final Rig second = new Rig(root2.getChild("bone"));

    public AbyssEyeTransition() {
        bindTracks();
    }

    public void beginFrame(int remaining, float partialTick, MultiBufferSource source) {
        elapsedTicks = DURATION_TICKS - remaining + Math.max(0.0F, Math.min(1.0F, partialTick));
        buffers = source;
    }

    public void endFrame() {
        buffers = null;
        overlapType = null;
    }

    public boolean drawsFirst() { return elapsedTicks < 31.0F; }
    private boolean drawsSecond() { return elapsedTicks > 22.0F; }
    public boolean overlaps() { return drawsFirst() && drawsSecond(); }
    public void setOverlapType(RenderType type) { overlapType = type; }

    @Override
    public void setupAnim(AbyssEyeEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        if (drawsFirst()) {
            first.reset();
            if (elapsedTicks < 7) model1.setupAnim(entity, 0, 0, ageInTicks, netHeadYaw, headPitch);
            first.pose(elapsedTicks, smooth(elapsedTicks / 7.0F));
        }
        if (drawsSecond()) {
            second.reset();
            if (elapsedTicks > 61) model2.setupAnim(entity, 0, 0, ageInTicks, netHeadYaw, headPitch);
            second.pose(elapsedTicks, smooth((DURATION_TICKS - elapsedTicks) / 11.0F));
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        if (drawsFirst()) first.root.render(poseStack, buffer, light, overlay, color);
        if (drawsSecond()) {
            if (overlaps()) buffer = buffers.getBuffer(overlapType);
            second.root.render(poseStack, buffer, light, overlay, color);
        }
    }

    private static float smooth(float x) {
        float t = Math.max(0.0F, Math.min(1.0F, x));
        return t * t * (3.0F - 2.0F * t);
    }

    private static final class Rig {
        final ModelPart root;
        final List<Joint> joints = new ArrayList<>();
        Rig(ModelPart root) { this.root = root; }
        void reset() {
            for (Joint joint : joints) {
                ModelPart p = joint.part;
                p.resetPose();
                p.xScale = p.yScale = p.zScale = 1.0F;
            }
        }
        void pose(float tick, float weight) {
            for (Joint joint : joints) joint.apply(tick, weight);
        }
    }

    // 关键帧 [刻数, X, Y, Z]，位移/角度相对绑定姿态，缩放为绝对倍数，角度为度
    private static final class Joint {
        final ModelPart part;
        final float x, y, z, rx, ry, rz;
        float[] position, rotation, scale;
        float ax, ay, az;

        Joint(ModelPart p) {
            part = p;
            x = p.x; y = p.y; z = p.z;
            rx = p.xRot; ry = p.yRot; rz = p.zRot;
        }
        void sample(float[] keys, float t) {
            int i = 0;
            while (i + 4 < keys.length && t >= keys[i + 4]) i += 4;
            int j = Math.min(i + 4, keys.length - 4);
            float u = i == j || t <= keys[i] ? 0 : (t - keys[i]) / (keys[j] - keys[i]);
            ax = keys[i+1] + u * (keys[j+1] - keys[i+1]);
            ay = keys[i+2] + u * (keys[j+2] - keys[i+2]);
            az = keys[i+3] + u * (keys[j+3] - keys[i+3]);
        }
        void apply(float t, float weight) {
            if (position != null) {
                sample(position, t);
                part.x += weight * (x + ax - part.x);
                part.y += weight * (y + ay - part.y);
                part.z += weight * (z + az - part.z);
            }
            if (rotation != null) {
                sample(rotation, t);
                part.xRot += weight * (rx + ax * RAD - part.xRot);
                part.yRot += weight * (ry + ay * RAD - part.yRot);
                part.zRot += weight * (rz + az * RAD - part.zRot);
            }
            if (scale != null) {
                sample(scale, t);
                part.xScale += weight * (ax - part.xScale);
                part.yScale += weight * (ay - part.yScale);
                part.zScale += weight * (az - part.zScale);
            }
        }
    }

    private void bindTracks() {
        Joint joint;
        joint = new Joint(second.root.getChild("orb"));
        joint.position = new float[] {
            0, -0F, 13.0F, 0F,
            22, -0F, 16.0F, 1.2F,
            24, -0F, 14.6F, 0.8F,
            26, -0F, 11.0F, 0F,
            28, -0F, 6.0F, -0.8F,
            30, -0F, 1.5F, -1.1F,
            32, -0F, -1.4F, -1.2F,
            35, -0F, -3.2F, -0.6F,
            38, -0F, -3.6F, 0.1F,
            43, -0F, -1.4F, 0.5F,
            48, -0F, 0.6F, 0.1F,
            52, -0F, 0.8F, 0F,
            55, -0F, -0.7F, -0.6F,
            58, -0F, -1.3F, -1.3F,
            61, -0F, -0.9F, -0.9F,
            66, -0F, 0.4F, 0.1F,
            69, -0F, 0.27F, 0F,
            72, -0F, -0F, 0F
        };
        joint.rotation = new float[] {
            22, -15.0F, -0F, -3.0F,
            24, -9.0F, -0F, 1.0F,
            26, -2.0F, -0F, 0F,
            30, 7.0F, -0F, -3.0F,
            35, 12.0F, -2.0F, -5.0F,
            41, 5.0F, -4.0F, 2.0F,
            48, -4.0F, 3.0F, 4.0F,
            53, -6.0F, -0F, 1.0F,
            57, 5.0F, -0F, -2.0F,
            63, -2.0F, -0F, 0.4F,
            69, -0.6F, -0F, 1.45F,
            72, -0F, -0F, 1.6F
        };
        joint.scale = new float[] {
            0, 0.0001F, 0.0001F, 0.0001F,
            22, 0.0001F, 0.0001F, 0.0001F,
            24, 0.32F, 0.32F, 0.32F,
            26, 0.69F, 0.74F, 0.72F,
            28, 0.88F, 0.97F, 0.92F,
            31, 0.98F, 1.095F, 1.03F,
            35, 1.05F, 1.05F, 1.05F,
            40, 1.0F, 1.0F, 1.0F,
            49, 0.987F, 0.987F, 0.987F,
            53, 0.97F, 0.97F, 0.97F,
            56, 1.048F, 1.048F, 1.048F,
            59, 1.025F, 1.025F, 1.025F,
            64, 0.995F, 0.995F, 0.995F,
            69, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("back_sigil"));
        joint.rotation = new float[] {
            27, -0F, -0F, -90.0F,
            36, -0F, -0F, 5.0F,
            42, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            27, 0.0001F, 0.0001F, 0.0001F,
            35, 1.08F, 1.08F, 1.08F,
            40, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("iris"));
        joint.position = new float[] {
            26, -0F, -0F, -0.5F,
            32, -0F, -0F, -0.7F,
            38, -0F, -0F, -1.2F,
            44, -0F, -0F, 0F,
            53, -0F, -0F, 0.3F,
            56, -0F, -0F, -1.0F,
            62, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            23, 0.05F, 0.42F, 0.8F,
            27, 0.18F, 0.83F, 1.0F,
            30, 0.09F, 0.95F, 1.0F,
            33, 0.12F, 1.0F, 1.0F,
            36, 0.74F, 1.05F, 1.0F,
            38, 1.1F, 1.08F, 1.0F,
            41, 0.99F, 0.99F, 0.99F,
            45, 0.94F, 0.94F, 0.94F,
            50, 0.98F, 0.98F, 0.98F,
            53, 0.85F, 1.03F, 1.0F,
            56, 1.13F, 1.13F, 1.13F,
            59, 1.04F, 1.04F, 1.04F,
            63, 0.932F, 0.932F, 0.932F,
            67, 0.966F, 0.966F, 0.966F,
            72, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("forehead"));
        joint.rotation = new float[] {
            30, -0F, -0F, -135.0F,
            35, -0F, -0F, -66.0F,
            39, -0F, -0F, 9.0F,
            44, -0F, -0F, -3.0F,
            48, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            30, 0.0001F, 0.0001F, 0.0001F,
            34, 0.35F, 0.35F, 0.35F,
            39, 1.25F, 1.25F, 1.25F,
            44, 0.92F, 0.92F, 0.92F,
            47, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("cheek_r"));
        joint.scale = new float[] {
            24, 0.0001F, 0.0001F, 0.0001F,
            26, 0.27F, 0.27F, 0.27F,
            31, 1.09F, 1.09F, 1.09F,
            36, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("upper_lid_r"));
        joint.position = new float[] {
            25, -0F, 4.0F, -1.0F,
            30, -0F, 4.8F, -1.2F,
            33, -0F, 4.4F, -1.1F,
            37, -0F, -0.9F, -0.3F,
            41, -0F, -0F, 0F,
            51, -0F, 0.6F, 0F,
            56, -0F, -0.5F, 0F,
            62, -0F, -0F, 0F
        };
        joint.rotation = new float[] {
            26, -0F, -0F, 17.0F,
            32, -0F, -0F, 19.0F,
            38, -0F, -0F, -7.0F,
            43, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            24, 0.0001F, 0.0001F, 0.0001F,
            27, 0.86F, 0.86F, 0.86F,
            30, 1.02F, 1.02F, 1.02F,
            36, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("lower_lid_r"));
        joint.position = new float[] {
            25, -0F, -4.0F, -1.0F,
            30, -0F, -4.8F, -1.2F,
            33, -0F, -4.4F, -1.1F,
            37, -0F, 0.9F, -0.3F,
            41, -0F, -0F, 0F,
            51, -0F, -0.6F, 0F,
            56, -0F, 0.5F, 0F,
            62, -0F, -0F, 0F
        };
        joint.rotation = new float[] {
            26, -0F, -0F, 16.0F,
            32, -0F, -0F, 17.0F,
            38, -0F, -0F, 7.0F,
            43, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            24, 0.0001F, 0.0001F, 0.0001F,
            27, 0.86F, 0.86F, 0.86F,
            30, 1.02F, 1.02F, 1.02F,
            36, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("horn_r"));
        joint.rotation = new float[] {
            27, -0F, -0F, -31.0F,
            35, -0F, -0F, 17.0F,
            40, -0F, -0F, -4.0F,
            45, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            27, 0.0001F, 0.0001F, 0.0001F,
            30, 0.65F, 0.28F, 0.65F,
            35, 1.0F, 1.16F, 1.0F,
            40, 0.965F, 0.965F, 0.965F,
            44, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("horn_r").getChild("horn_tip_r"));
        joint.rotation = new float[] {
            32, -0F, -0F, 52.0F,
            40, -0F, -0F, -12.0F,
            46, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            32, 0.0001F, 0.0001F, 0.0001F,
            35, 0.8F, 0.46F, 0.8F,
            39, 1.0F, 1.17F, 1.0F,
            44, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("fang_r"));
        joint.rotation = new float[] {
            30, -0F, -0F, 29.0F,
            39, -0F, -0F, -14.0F,
            45, -0F, -0F, 4.0F,
            50, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            30, 0.0001F, 0.0001F, 0.0001F,
            32, 0.27F, 0.27F, 0.27F,
            39, 1.09F, 1.09F, 1.09F,
            45, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("watch_r"));
        joint.position = new float[] {
            40, -0F, -17.0F, 18.0F,
            44, -0F, -16.5F, 16.0F,
            47, -0F, -12.0F, 10.0F,
            51, -0F, -1.0F, 2.0F,
            54, -0F, 3.0F, -1.5F,
            57, -0F, 2.0F, -0.7F,
            61, -0F, -1.0F, 0F,
            65, -0F, 1.0F, 0F,
            69, -0F, 0.8F, 0F,
            72, -0F, -0F, 0F
        };
        joint.rotation = new float[] {
            41, -0F, -58.0F, -120.0F,
            46, -0F, -32.0F, -74.0F,
            51, -0F, -8.0F, -15.0F,
            55, -0F, 6.0F, 10.0F,
            62, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            41, 0.0001F, 0.0001F, 0.0001F,
            45, 0.4F, 0.4F, 0.4F,
            49, 0.83F, 0.83F, 0.83F,
            54, 1.115F, 1.115F, 1.115F,
            58, 0.975F, 0.975F, 0.975F,
            62, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("watch_r").getChild("watch_wingd_r"));
        joint.rotation = new float[] {
            48, -0F, -0F, -48.0F,
            56, -0F, -0F, 17.0F,
            61, -0F, -0F, -5.0F,
            66, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            48, 0.0001F, 0.0001F, 0.0001F,
            52, 0.8F, 0.45F, 0.8F,
            56, 1.05F, 1.15F, 1.05F,
            61, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("watch_r").getChild("watch_wingu_r"));
        joint.rotation = new float[] {
            48, -0F, -0F, 48.0F,
            56, -0F, -0F, -17.0F,
            61, -0F, -0F, 5.0F,
            66, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            48, 0.0001F, 0.0001F, 0.0001F,
            52, 0.8F, 0.45F, 0.8F,
            56, 1.05F, 1.15F, 1.05F,
            61, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("watch_r").getChild("watch_star_r"));
        joint.rotation = new float[] {
            50, -0F, -0F, -90.0F,
            57, -0F, -0F, 8.0F,
            62, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            50, 0.0001F, 0.0001F, 0.0001F,
            56, 1.25F, 1.25F, 1.25F,
            61, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("cheek_l"));
        joint.scale = new float[] {
            25, 0.0001F, 0.0001F, 0.0001F,
            27, 0.27F, 0.27F, 0.27F,
            32, 1.09F, 1.09F, 1.09F,
            37, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("upper_lid_l"));
        joint.position = new float[] {
            25, -0F, 4.0F, -1.0F,
            30, -0F, 4.8F, -1.2F,
            33, -0F, 4.4F, -1.1F,
            37, -0F, -0.9F, -0.3F,
            41, -0F, -0F, 0F,
            51, -0F, 0.6F, 0F,
            56, -0F, -0.5F, 0F,
            62, -0F, -0F, 0F
        };
        joint.rotation = new float[] {
            26, -0F, -0F, -17.0F,
            32, -0F, -0F, -19.0F,
            38, -0F, -0F, 7.0F,
            43, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            24, 0.0001F, 0.0001F, 0.0001F,
            27, 0.86F, 0.86F, 0.86F,
            30, 1.02F, 1.02F, 1.02F,
            36, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("lower_lid_l"));
        joint.position = new float[] {
            25, -0F, -4.0F, -1.0F,
            30, -0F, -4.8F, -1.2F,
            33, -0F, -4.4F, -1.1F,
            37, -0F, 0.9F, -0.3F,
            41, -0F, -0F, 0F,
            51, -0F, -0.6F, 0F,
            56, -0F, 0.5F, 0F,
            62, -0F, -0F, 0F
        };
        joint.rotation = new float[] {
            26, -0F, -0F, -16.0F,
            32, -0F, -0F, -17.0F,
            38, -0F, -0F, -7.0F,
            43, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            24, 0.0001F, 0.0001F, 0.0001F,
            27, 0.86F, 0.86F, 0.86F,
            30, 1.02F, 1.02F, 1.02F,
            36, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("horn_l"));
        joint.rotation = new float[] {
            27, -0F, -0F, 31.0F,
            35, -0F, -0F, -17.0F,
            40, -0F, -0F, 4.0F,
            45, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            28, 0.0001F, 0.0001F, 0.0001F,
            31, 0.65F, 0.28F, 0.65F,
            36, 1.0F, 1.16F, 1.0F,
            41, 0.965F, 0.965F, 0.965F,
            45, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("horn_l").getChild("horn_tip_l"));
        joint.rotation = new float[] {
            32, -0F, -0F, -52.0F,
            40, -0F, -0F, 12.0F,
            46, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            33, 0.0001F, 0.0001F, 0.0001F,
            36, 0.8F, 0.46F, 0.8F,
            40, 1.0F, 1.17F, 1.0F,
            45, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("fang_l"));
        joint.rotation = new float[] {
            30, -0F, -0F, -29.0F,
            39, -0F, -0F, 14.0F,
            45, -0F, -0F, -4.0F,
            50, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            31, 0.0001F, 0.0001F, 0.0001F,
            33, 0.27F, 0.27F, 0.27F,
            40, 1.09F, 1.09F, 1.09F,
            46, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("watch_l"));
        joint.position = new float[] {
            42, -0F, -17.0F, 18.0F,
            46, -0F, -16.5F, 16.0F,
            49, -0F, -12.0F, 10.0F,
            53, -0F, -1.0F, 2.0F,
            56, -0F, 3.0F, -1.5F,
            59, -0F, 2.0F, -0.7F,
            63, -0F, -1.0F, 0F,
            67, -0F, -1.0F, 0F,
            69, -0F, -0.8F, 0F,
            72, -0F, -0F, 0F
        };
        joint.rotation = new float[] {
            43, -0F, 58.0F, 120.0F,
            48, -0F, 32.0F, 74.0F,
            53, -0F, 8.0F, 15.0F,
            57, -0F, -6.0F, -10.0F,
            64, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            43, 0.0001F, 0.0001F, 0.0001F,
            47, 0.4F, 0.4F, 0.4F,
            51, 0.83F, 0.83F, 0.83F,
            56, 1.115F, 1.115F, 1.115F,
            60, 0.975F, 0.975F, 0.975F,
            64, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("watch_l").getChild("watch_wingd_l"));
        joint.rotation = new float[] {
            50, -0F, -0F, 48.0F,
            58, -0F, -0F, -17.0F,
            63, -0F, -0F, 5.0F,
            68, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            50, 0.0001F, 0.0001F, 0.0001F,
            54, 0.8F, 0.45F, 0.8F,
            58, 1.05F, 1.15F, 1.05F,
            63, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("watch_l").getChild("watch_wingu_l"));
        joint.rotation = new float[] {
            50, -0F, -0F, -48.0F,
            58, -0F, -0F, 17.0F,
            63, -0F, -0F, -5.0F,
            68, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            50, 0.0001F, 0.0001F, 0.0001F,
            54, 0.8F, 0.45F, 0.8F,
            58, 1.05F, 1.15F, 1.05F,
            63, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("watch_l").getChild("watch_star_l"));
        joint.rotation = new float[] {
            52, -0F, -0F, 90.0F,
            59, -0F, -0F, -8.0F,
            64, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            52, 0.0001F, 0.0001F, 0.0001F,
            58, 1.25F, 1.25F, 1.25F,
            63, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("tendril_1"));
        joint.rotation = new float[] {
            25, -24.0F, -0F, 37.0F,
            33, 14.0F, -0F, -29.0F,
            40, -10.0F, -0F, 10.0F,
            47, 5.0F, -0F, -5.8F,
            53, -2.0F, -0F, 3.5F,
            72, -0F, -0F, 5.0F
        };
        joint.scale = new float[] {
            25, 0.0001F, 0.0001F, 0.0001F,
            28, 0.93F, 0.49F, 0.93F,
            32, 1.0F, 1.12F, 1.0F,
            36, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("tendril_1").getChild("tendril_1_bend"));
        joint.rotation = new float[] {
            29, -24.0F, -0F, -68.0F,
            37, 14.0F, -0F, 25.0F,
            44, -10.0F, -0F, -22.0F,
            51, 5.0F, -0F, 12.76F,
            57, -2.0F, -0F, -7.7F,
            72, -0F, -0F, 6.88358F
        };
        joint.scale = new float[] {
            29, 0.0001F, 0.0001F, 0.0001F,
            32, 0.93F, 0.49F, 0.93F,
            36, 1.0F, 1.12F, 1.0F,
            40, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("tendril_1").getChild("tendril_1_bend").getChild("tendril_1_tip"));
        joint.rotation = new float[] {
            33, -24.0F, -0F, -92.0F,
            41, 14.0F, -0F, 41.0F,
            48, -10.0F, -0F, -23.0F,
            55, 5.0F, -0F, 13.34F,
            61, -2.0F, -0F, -8.05F,
            72, -0F, -0F, 2.03961F
        };
        joint.scale = new float[] {
            33, 0.0001F, 0.0001F, 0.0001F,
            36, 0.93F, 0.49F, 0.93F,
            40, 1.0F, 1.12F, 1.0F,
            44, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("tendril_2"));
        joint.rotation = new float[] {
            28, -24.0F, -0F, 37.0F,
            36, 14.0F, -0F, -29.0F,
            43, -10.0F, -0F, 10.0F,
            50, 5.0F, -0F, -5.8F,
            56, -2.0F, -0F, 3.5F,
            72, -4.69996F, -0F, 3.10805F
        };
        joint.scale = new float[] {
            28, 0.0001F, 0.0001F, 0.0001F,
            31, 0.93F, 0.49F, 0.93F,
            35, 1.0F, 1.12F, 1.0F,
            39, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("tendril_2").getChild("tendril_2_bend"));
        joint.rotation = new float[] {
            32, -24.0F, -0F, -68.0F,
            40, 14.0F, -0F, 25.0F,
            47, -10.0F, -0F, -22.0F,
            54, 5.0F, -0F, 12.76F,
            60, -2.0F, -0F, -7.7F,
            72, -0F, -0F, 8.8206F
        };
        joint.scale = new float[] {
            32, 0.0001F, 0.0001F, 0.0001F,
            35, 0.93F, 0.49F, 0.93F,
            39, 1.0F, 1.12F, 1.0F,
            43, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("tendril_2").getChild("tendril_2_bend").getChild("tendril_2_tip"));
        joint.rotation = new float[] {
            36, -24.0F, -0F, -92.0F,
            44, 14.0F, -0F, 41.0F,
            51, -10.0F, -0F, -23.0F,
            58, 5.0F, -0F, 13.34F,
            64, -2.0F, -0F, -8.05F,
            72, -0F, -0F, 10.53099F
        };
        joint.scale = new float[] {
            36, 0.0001F, 0.0001F, 0.0001F,
            39, 0.93F, 0.49F, 0.93F,
            43, 1.0F, 1.12F, 1.0F,
            47, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("tendril_3"));
        joint.rotation = new float[] {
            29, -24.0F, -0F, -37.0F,
            37, 14.0F, -0F, 29.0F,
            44, -10.0F, -0F, -10.0F,
            51, 5.0F, -0F, 5.8F,
            57, -2.0F, -0F, -3.5F,
            72, -5.84309F, -0F, -1.13601F
        };
        joint.scale = new float[] {
            29, 0.0001F, 0.0001F, 0.0001F,
            32, 0.93F, 0.49F, 0.93F,
            36, 1.0F, 1.12F, 1.0F,
            40, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("tendril_3").getChild("tendril_3_bend"));
        joint.rotation = new float[] {
            33, -24.0F, -0F, 68.0F,
            41, 14.0F, -0F, -25.0F,
            48, -10.0F, -0F, 22.0F,
            55, 5.0F, -0F, -12.76F,
            61, -2.0F, -0F, 7.7F,
            72, -0F, -0F, 4.08237F
        };
        joint.scale = new float[] {
            33, 0.0001F, 0.0001F, 0.0001F,
            36, 0.93F, 0.49F, 0.93F,
            40, 1.0F, 1.12F, 1.0F,
            44, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("tendril_3").getChild("tendril_3_bend").getChild("tendril_3_tip"));
        joint.rotation = new float[] {
            37, -24.0F, -0F, 92.0F,
            45, 14.0F, -0F, -41.0F,
            52, -10.0F, -0F, 23.0F,
            59, 5.0F, -0F, -13.34F,
            65, -2.0F, -0F, 8.05F,
            72, -0F, -0F, 11.05273F
        };
        joint.scale = new float[] {
            37, 0.0001F, 0.0001F, 0.0001F,
            40, 0.93F, 0.49F, 0.93F,
            44, 1.0F, 1.12F, 1.0F,
            48, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("tendril_4"));
        joint.rotation = new float[] {
            26, -24.0F, -0F, -37.0F,
            34, 14.0F, -0F, 29.0F,
            41, -10.0F, -0F, -10.0F,
            48, 5.0F, -0F, 5.8F,
            54, -2.0F, -0F, -3.5F,
            72, -2.56428F, -0F, -4.52036F
        };
        joint.scale = new float[] {
            26, 0.0001F, 0.0001F, 0.0001F,
            29, 0.93F, 0.49F, 0.93F,
            33, 1.0F, 1.12F, 1.0F,
            37, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("tendril_4").getChild("tendril_4_bend"));
        joint.rotation = new float[] {
            30, -24.0F, -0F, 68.0F,
            38, 14.0F, -0F, -25.0F,
            45, -10.0F, -0F, 22.0F,
            52, 5.0F, -0F, -12.76F,
            58, -2.0F, -0F, 7.7F,
            72, -0F, -0F, -3.74532F
        };
        joint.scale = new float[] {
            30, 0.0001F, 0.0001F, 0.0001F,
            33, 0.93F, 0.49F, 0.93F,
            37, 1.0F, 1.12F, 1.0F,
            41, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("tendril_4").getChild("tendril_4_bend").getChild("tendril_4_tip"));
        joint.rotation = new float[] {
            34, -24.0F, -0F, 92.0F,
            42, 14.0F, -0F, -41.0F,
            49, -10.0F, -0F, 23.0F,
            56, 5.0F, -0F, -13.34F,
            62, -2.0F, -0F, 8.05F,
            72, -0F, -0F, 3.20999F
        };
        joint.scale = new float[] {
            34, 0.0001F, 0.0001F, 0.0001F,
            37, 0.93F, 0.49F, 0.93F,
            41, 1.0F, 1.12F, 1.0F,
            45, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo"));
        joint.rotation = new float[] {
            28, -49.0F, -0F, -31.0F,
            34, -24.0F, -0F, -16.0F,
            40, 7.0F, -0F, 6.0F,
            46, -3.0F, -0F, -3.0F,
            52, -0F, -0F, 0F,
            56, 7.0F, -0F, 2.0F,
            62, -2.0F, -0F, -3.0F,
            68, -0F, -0F, -2.0F,
            72, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            28, 0.0001F, 0.0001F, 0.0001F,
            32, 0.32F, 0.32F, 0.32F,
            36, 0.79F, 0.79F, 0.79F,
            40, 1.025F, 1.025F, 1.025F,
            45, 0.975F, 0.975F, 0.975F,
            50, 1.0F, 1.0F, 1.0F,
            54, 0.97F, 0.97F, 0.97F,
            57, 1.08F, 1.08F, 1.08F,
            61, 1.01F, 1.01F, 1.01F,
            66, 0.99F, 0.99F, 0.99F,
            72, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_00"));
        joint.rotation = new float[] {
            29, -0F, -0F, -14.0F,
            36, -0F, -0F, 3.0F,
            41, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            29, 0.0001F, 0.0001F, 0.0001F,
            32, 0.62F, 0.62F, 0.62F,
            36, 1.12F, 1.12F, 1.12F,
            40, 0.98F, 0.98F, 0.98F,
            44, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_00").getChild("rune_00"));
        joint.rotation = new float[] {
            34, -0F, -0F, -90.0F,
            41, -0F, -0F, 8.0F,
            45, -0F, -0F, 0F,
            54, -0F, -0F, 0F,
            60, -0F, -0F, 90.0F,
            66, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            34, 0.0001F, 0.0001F, 0.0001F,
            40, 1.25F, 1.25F, 1.25F,
            45, 1.0F, 1.0F, 1.0F,
            54, 1.0F, 1.0F, 1.0F,
            57, 1.36F, 1.36F, 1.36F,
            62, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_01"));
        joint.rotation = new float[] {
            31, -0F, -0F, -14.0F,
            38, -0F, -0F, 3.0F,
            43, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            31, 0.0001F, 0.0001F, 0.0001F,
            34, 0.62F, 0.62F, 0.62F,
            38, 1.12F, 1.12F, 1.12F,
            42, 0.98F, 0.98F, 0.98F,
            46, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_02"));
        joint.rotation = new float[] {
            33, -0F, -0F, -14.0F,
            40, -0F, -0F, 3.0F,
            45, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            33, 0.0001F, 0.0001F, 0.0001F,
            36, 0.62F, 0.62F, 0.62F,
            40, 1.12F, 1.12F, 1.12F,
            44, 0.98F, 0.98F, 0.98F,
            48, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_02").getChild("rune_02"));
        joint.rotation = new float[] {
            38, -0F, -0F, -90.0F,
            45, -0F, -0F, 8.0F,
            49, -0F, -0F, 0F,
            54, -0F, -0F, 0F,
            60, -0F, -0F, 90.0F,
            66, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            38, 0.0001F, 0.0001F, 0.0001F,
            44, 1.25F, 1.25F, 1.25F,
            49, 1.0F, 1.0F, 1.0F,
            54, 1.0F, 1.0F, 1.0F,
            57, 1.36F, 1.36F, 1.36F,
            62, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_03"));
        joint.rotation = new float[] {
            35, -0F, -0F, -14.0F,
            42, -0F, -0F, 3.0F,
            47, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            35, 0.0001F, 0.0001F, 0.0001F,
            38, 0.62F, 0.62F, 0.62F,
            42, 1.12F, 1.12F, 1.12F,
            46, 0.98F, 0.98F, 0.98F,
            50, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_04"));
        joint.rotation = new float[] {
            37, -0F, -0F, -14.0F,
            44, -0F, -0F, 3.0F,
            49, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            37, 0.0001F, 0.0001F, 0.0001F,
            40, 0.62F, 0.62F, 0.62F,
            44, 1.12F, 1.12F, 1.12F,
            48, 0.98F, 0.98F, 0.98F,
            52, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_04").getChild("rune_04"));
        joint.rotation = new float[] {
            42, -0F, -0F, -90.0F,
            49, -0F, -0F, 8.0F,
            53, -0F, -0F, 0F,
            54, -0F, -0F, 0F,
            60, -0F, -0F, 90.0F,
            66, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            42, 0.0001F, 0.0001F, 0.0001F,
            48, 1.25F, 1.25F, 1.25F,
            53, 1.0F, 1.0F, 1.0F,
            54, 1.0F, 1.0F, 1.0F,
            57, 1.36F, 1.36F, 1.36F,
            62, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_12"));
        joint.rotation = new float[] {
            37, -0F, -0F, 14.0F,
            44, -0F, -0F, -3.0F,
            49, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            37, 0.0001F, 0.0001F, 0.0001F,
            40, 0.62F, 0.62F, 0.62F,
            44, 1.12F, 1.12F, 1.12F,
            48, 0.98F, 0.98F, 0.98F,
            52, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_12").getChild("rune_12"));
        joint.rotation = new float[] {
            42, -0F, -0F, 90.0F,
            49, -0F, -0F, -8.0F,
            53, -0F, -0F, 0F,
            54, -0F, -0F, 0F,
            60, -0F, -0F, -90.0F,
            66, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            42, 0.0001F, 0.0001F, 0.0001F,
            48, 1.25F, 1.25F, 1.25F,
            53, 1.0F, 1.0F, 1.0F,
            54, 1.0F, 1.0F, 1.0F,
            57, 1.36F, 1.36F, 1.36F,
            62, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_13"));
        joint.rotation = new float[] {
            35, -0F, -0F, 14.0F,
            42, -0F, -0F, -3.0F,
            47, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            35, 0.0001F, 0.0001F, 0.0001F,
            38, 0.62F, 0.62F, 0.62F,
            42, 1.12F, 1.12F, 1.12F,
            46, 0.98F, 0.98F, 0.98F,
            50, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_14"));
        joint.rotation = new float[] {
            33, -0F, -0F, 14.0F,
            40, -0F, -0F, -3.0F,
            45, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            33, 0.0001F, 0.0001F, 0.0001F,
            36, 0.62F, 0.62F, 0.62F,
            40, 1.12F, 1.12F, 1.12F,
            44, 0.98F, 0.98F, 0.98F,
            48, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_14").getChild("rune_14"));
        joint.rotation = new float[] {
            38, -0F, -0F, 90.0F,
            45, -0F, -0F, -8.0F,
            49, -0F, -0F, 0F,
            54, -0F, -0F, 0F,
            60, -0F, -0F, -90.0F,
            66, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            38, 0.0001F, 0.0001F, 0.0001F,
            44, 1.25F, 1.25F, 1.25F,
            49, 1.0F, 1.0F, 1.0F,
            54, 1.0F, 1.0F, 1.0F,
            57, 1.36F, 1.36F, 1.36F,
            62, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(second.root.getChild("orb").getChild("halo").getChild("shard_15"));
        joint.rotation = new float[] {
            31, -0F, -0F, 14.0F,
            38, -0F, -0F, -3.0F,
            43, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            31, 0.0001F, 0.0001F, 0.0001F,
            34, 0.62F, 0.62F, 0.62F,
            38, 1.12F, 1.12F, 1.12F,
            42, 0.98F, 0.98F, 0.98F,
            46, 1.0F, 1.0F, 1.0F
        };
        second.joints.add(joint);

        joint = new Joint(first.root.getChild("orb"));
        joint.position = new float[] {
            0, -0F, -0F, 0F,
            5, -0F, -0.5F, 0F,
            9, -0F, -1.5F, -0.4F,
            12, -0F, -1.6F, -0.4F,
            16, -0F, -0.1F, 0.1F,
            20, -0F, 2.7F, 1.0F,
            22, -0F, 3.0F, 1.2F,
            24, -0F, 1.6F, 0.8F,
            26, -0F, -2.0F, 0F,
            28, -0F, -7.0F, -0.8F,
            30, -0F, -11.5F, -1.1F,
            32, -0F, -14.4F, -1.2F,
            36, -0F, -16.0F, 0F,
            46, -0F, -13.0F, 0F
        };
        joint.rotation = new float[] {
            0, -0F, -0F, 0F,
            6, -1.0F, 4.0F, -3.0F,
            11, 3.0F, -5.0F, 3.0F,
            17, -8.0F, -1.0F, -4.0F,
            20, -13.0F, -0F, 5.0F,
            22, -15.0F, -0F, -3.0F,
            24, -9.0F, -0F, 1.0F,
            26, -2.0F, -0F, 0F,
            30, 7.0F, -0F, -3.0F,
            36, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            0, 1.0F, 1.0F, 1.0F,
            5, 1.015F, 1.015F, 1.015F,
            10, 1.08F, 1.08F, 1.08F,
            14, 1.04F, 1.04F, 1.04F,
            20, 1.08F, 0.85F, 1.02F,
            22, 1.12F, 0.78F, 1.04F,
            25, 0.93F, 0.89F, 0.92F,
            27, 0.74F, 0.79F, 0.72F,
            29, 0.48F, 0.48F, 0.48F,
            31, 0.0001F, 0.0001F, 0.0001F
        };
        first.joints.add(joint);

        joint = new Joint(first.root.getChild("orb").getChild("iris"));
        joint.position = new float[] {
            0, -0F, -0F, 0F,
            8, -0F, -0.5F, -0.5F,
            12, -0F, -0F, 0F,
            22, -0F, 0.3F, -0.8F,
            26, -0F, -0F, -1.3F,
            29, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            0, 1.0F, 1.0F, 1.0F,
            4, 0.91F, 0.91F, 0.91F,
            8, 1.24F, 1.24F, 1.24F,
            11, 1.32F, 1.32F, 1.32F,
            14, 0.48F, 1.13F, 1.0F,
            17, 0.68F, 1.2F, 1.0F,
            20, 0.19F, 1.08F, 1.0F,
            22, 0.09F, 0.82F, 1.0F,
            24, 0.23F, 1.11F, 1.0F,
            26, 0.25F, 1.14F, 1.0F,
            27, 0.29F, 1.48F, 1.0F,
            29, 0.01F, 0.01F, 0.01F
        };
        first.joints.add(joint);

        joint = new Joint(first.root.getChild("orb").getChild("tendril_1"));
        joint.rotation = new float[] {
            0, 0F, -0F, 5.7296F,
            8, -9.0F, -0F, 13.0F,
            15, 11.0F, -0F, -8.0F,
            21, -14.0F, -0F, 34.0F,
            27, 15.0F, -0F, -25.0F,
            31, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            11, 1.0F, 1.0F, 1.0F,
            17, 1.1F, 1.17F, 1.1F,
            24, 1.35F, 0.34F, 1.25F,
            29, 0.0001F, 0.0001F, 0.0001F
        };
        first.joints.add(joint);

        joint = new Joint(first.root.getChild("orb").getChild("tendril_2"));
        joint.rotation = new float[] {
            0, 7.181F, -0F, 4.3075F,
            7, -9.0F, -0F, 13.0F,
            14, 11.0F, -0F, -8.0F,
            20, -14.0F, -0F, 34.0F,
            26, 15.0F, -0F, -25.0F,
            31, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            10, 1.0F, 1.0F, 1.0F,
            16, 1.1F, 1.17F, 1.1F,
            23, 1.35F, 0.34F, 1.25F,
            28, 0.0001F, 0.0001F, 0.0001F
        };
        first.joints.add(joint);

        joint = new Joint(first.root.getChild("orb").getChild("tendril_3"));
        joint.rotation = new float[] {
            0, 8.9276F, -0F, 0.7473F,
            9, -9.0F, -0F, -13.0F,
            16, 11.0F, -0F, 8.0F,
            22, -14.0F, -0F, -34.0F,
            28, 15.0F, -0F, 25.0F,
            31, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            12, 1.0F, 1.0F, 1.0F,
            18, 1.1F, 1.17F, 1.1F,
            25, 1.35F, 0.34F, 1.25F,
            30, 0.0001F, 0.0001F, 0.0001F
        };
        first.joints.add(joint);

        joint = new Joint(first.root.getChild("orb").getChild("tendril_4"));
        joint.rotation = new float[] {
            0, 3.9179F, -0F, -3.1839F,
            8, -9.0F, -0F, -13.0F,
            15, 11.0F, -0F, 8.0F,
            21, -14.0F, -0F, -34.0F,
            27, 15.0F, -0F, 25.0F,
            31, -0F, -0F, 0F
        };
        joint.scale = new float[] {
            11, 1.0F, 1.0F, 1.0F,
            17, 1.1F, 1.17F, 1.1F,
            24, 1.35F, 0.34F, 1.25F,
            29, 0.0001F, 0.0001F, 0.0001F
        };
        first.joints.add(joint);
    }
}
