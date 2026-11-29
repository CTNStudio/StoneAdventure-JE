package ctn.stoneadventure.client;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import ctn.stoneadventure.init.SaFluids;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import static ctn.stoneadventure.StoneAdventure.SA_ID;
import static ctn.stoneadventure.StoneAdventure.path;

/** 石油的客户端表现：贴图、潜水式屏幕滤镜、视野内的黑雾。 */
@EventBusSubscriber(
	modid = SA_ID,
	value = {Dist.CLIENT}
)
public class SaClientFluidExtensions {
	private static final ResourceLocation OIL_STILL = path("block/oil_still");
	private static final ResourceLocation OIL_FLOWING = path("block/oil_flow");
	private static final ResourceLocation OIL_OVERLAY = path("textures/misc/oil_overlay.png");

	@SubscribeEvent
	public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
		event.registerFluidType(new OilClientExtensions(), SaFluids.OIL_TYPE.get());
	}

	/** 光影会接管原版雾，这里在 GUI 层补一层石油黑幕，保证“被油包住”的观感还在。 */
	public static void renderShaderCompatOil(GuiGraphics graphics) {
		if (!SaShaderCompat.isShaderPackActive()) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || !mc.player.isEyeInFluidType(SaFluids.OIL_TYPE.get())) {
			return;
		}
		BlockPos eyePos = BlockPos.containing(mc.player.getEyePosition());
		float brightness = LightTexture.getBrightness(
			mc.level.dimensionType(), mc.level.getMaxLocalRawBrightness(eyePos));
		int alpha = (int) ((0.72F - 0.34F * brightness) * 255.0F);
		graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), alpha << 24);
	}

	/** 石油的客户端扩展：流体贴图、潜水式屏幕滤镜、视野内的黑雾 */
	private static final class OilClientExtensions implements IClientFluidTypeExtensions {
		@Override
		public ResourceLocation getStillTexture() {
			return OIL_STILL;
		}

		@Override
		public ResourceLocation getFlowingTexture() {
			return OIL_FLOWING;
		}

		@Override
		public ResourceLocation getRenderOverlayTexture(Minecraft mc) {
			return OIL_OVERLAY;
		}

		@Override
		public void renderOverlay(Minecraft mc, PoseStack poseStack) {
			if (mc.player == null || mc.level == null) {
				return;
			}
			BlockPos eyePos = BlockPos.containing(mc.player.getX(), mc.player.getEyeY(), mc.player.getZ());
			float brightness = LightTexture.getBrightness(
				mc.level.dimensionType(), mc.level.getMaxLocalRawBrightness(eyePos));

			RenderSystem.setShader(GameRenderer::getPositionTexShader);
			RenderSystem.setShaderTexture(0, OIL_OVERLAY);
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
			// 比水面浑浊得多：暖调黑褐色、高不透明度，越亮的地方越能看穿一点
			float b = 0.42F + 0.58F * brightness;
			RenderSystem.setShaderColor(0.19F * b, 0.155F * b, 0.10F * b, 0.74F);

			float scale = 3.0F;
			float rotU = -mc.player.getYRot() / 64.0F;
			float rotV = mc.player.getXRot() / 64.0F;
			Matrix4f matrix = poseStack.last().pose();

			BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
			buffer.addVertex(matrix, -1.0F, -1.0F, -0.5F).setUv(scale + rotU, scale + rotV);
			buffer.addVertex(matrix, 1.0F, -1.0F, -0.5F).setUv(rotU, scale + rotV);
			buffer.addVertex(matrix, 1.0F, 1.0F, -0.5F).setUv(rotU, rotV);
			buffer.addVertex(matrix, -1.0F, 1.0F, -0.5F).setUv(scale + rotU, rotV);
			BufferUploader.drawWithShader(buffer.buildOrThrow());

			RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
			RenderSystem.disableBlend();
		}

		@Override
		public Vector3f modifyFogColor(
			Camera camera,
			float partialTick,
			ClientLevel level,
			int renderDistance,
			float darkenWorldAmount,
			Vector3f fluidFogColor
		) {
			// 石油里的雾几乎是黑的，只留一点点暖色
			return fluidFogColor.set(0.055F, 0.042F, 0.026F);
		}

		@Override
		public void modifyFogRender(
			Camera camera,
			FogRenderer.FogMode mode,
			float renderDistance,
			float partialTick,
			float nearDistance,
			float farDistance,
			FogShape shape
		) {
			// 视野压到十来格，和岩浆/水下一样有明显的"被包住"压迫感
			RenderSystem.setShaderFogStart(-2.0F);
			RenderSystem.setShaderFogEnd(mode == FogRenderer.FogMode.FOG_SKY ? renderDistance * 0.4F : 13.0F);
			RenderSystem.setShaderFogShape(FogShape.CYLINDER);
		}
	}
}
