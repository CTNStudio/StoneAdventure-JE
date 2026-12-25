package ctn.stoneadventure.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import ctn.stoneadventure.client.renderer.SaPetrificationShaders;
import ctn.stoneadventure.common.petrification.SaPetrificationProtection;
import ctn.stoneadventure.common.petrification.SaPetrificationState;
import ctn.stoneadventure.init.SaMobEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.HashSet;
import java.util.Set;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@EventBusSubscriber(modid = SA_ID, value = Dist.CLIENT)
public final class SaPetrificationClient {

	private SaPetrificationClient() {
	}

	//region 石化状态查询

	public static int getPercent(LocalPlayer player) {
		if (player == null || player.isDeadOrDying()) {
			return 0;
		}
		int percent = SaPetrifyVisualData.getPercent(player);
		if (percent > 0 && !player.hasEffect(SaMobEffects.PETRIFICATION) && !player.hasEffect(SaMobEffects.PETRIFYING)) {
			SaPetrifyVisualData.set(player.getId(), 0);
			return 0;
		}
		return percent;
	}

	public static boolean isFullyPetrified(LocalPlayer player) {
		if (player == null || player.isDeadOrDying()) {
			return false;
		}
		int percent = SaPetrifyVisualData.getPercent(player);
		if (percent > 0 && percent < SaPetrificationState.FULL_PERCENT) {
			return false;
		}
		return SaPetrificationState.isFullyPetrified(player);
	}

	public static boolean shouldBlockMouse(LocalPlayer player) {
		return Minecraft.getInstance().screen == null && isFullyPetrified(player);
	}

	public static boolean shouldBlockKeys(LocalPlayer player) {
		return Minecraft.getInstance().screen == null && isFullyPetrified(player);
	}

	public static boolean isProtected(LocalPlayer player) {
		return player != null && SaPetrificationProtection.isProtected(player);
	}
	//endregion

	//region 石化期间的输入锁

	public static void clearMovementInput(LocalPlayer player) {
		if (player == null) {
			return;
		}
		Input input = player.input;
		if (input == null) {
			return;
		}
		input.leftImpulse = 0.0F;
		input.forwardImpulse = 0.0F;
		input.jumping = false;
	}

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return;
		}
		if (getPercent(player) >= SaPetrificationState.LEG_PERCENT) {
			clearMovementInput(player);
		}
		if (isFullyPetrified(player)) {
			player.stopFallFlying();
		}
		if (player.tickCount % 200 == 0 && Minecraft.getInstance().level != null) {
			Set<Integer> alive = new HashSet<>();
			for (Entity entity : Minecraft.getInstance().level.entitiesForRendering()) {
				alive.add(entity.getId());
			}
			SaPetrifyVisualData.retain(alive);
		}
	}
	//endregion

	//region 第一人称暗角

	public static void renderVignette(GuiGraphics graphics, int percent) {
		if (percent <= 0) {
			return;
		}
		float ratio = Mth.clamp(percent / (float) SaPetrificationState.FULL_PERCENT, 0.0F, 1.0F);
		float inner = 1.60F - ratio * 1.28F;
		float strength = 0.10F + ratio * 0.88F;
		ShaderInstance shader = SaPetrificationShaders.getPetrifyVignetteShader();
		if (shader == null || SaShaderCompat.isShaderPackActive()) {
			drawGradientVignette(graphics, strength);
			return;
		}

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.setShader(() -> shader);
		RenderSystem.setShaderColor(Mth.clamp(strength, 0.0F, 1.0F), inner, 0.0F, 1.0F);
		shader.setDefaultUniforms(
			VertexFormat.Mode.QUADS,
			RenderSystem.getModelViewMatrix(),
			RenderSystem.getProjectionMatrix(),
			Minecraft.getInstance().getWindow()
		);

		BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
		builder.addVertex(-1.0F, -1.0F, 0.0F);
		builder.addVertex(1.0F, -1.0F, 0.0F);
		builder.addVertex(1.0F, 1.0F, 0.0F);
		builder.addVertex(-1.0F, 1.0F, 0.0F);
		BufferUploader.drawWithShader(builder.buildOrThrow());

		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.depthMask(true);
		RenderSystem.enableDepthTest();
		RenderSystem.disableBlend();
	}

	private static void drawGradientVignette(GuiGraphics graphics, float strength) {
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		int bands = 20;
		int stepX = Math.max(1, width / 5 / bands);
		int stepY = Math.max(1, height / 5 / bands);
		for (int i = 0; i < bands; i++) {
			float fade = 1.0F - i / (float) bands;
			int alpha = Math.min(26, (int) (strength * 255.0F * 0.055F * fade * fade));
			if (alpha <= 0) {
				continue;
			}
			int color = alpha << 24;
			int top = i * stepY;
			int bottom = height - (i + 1) * stepY;
			int left = i * stepX;
			int right = width - (i + 1) * stepX;
			graphics.fill(0, top, width, top + stepY, color);
			graphics.fill(0, bottom, width, bottom + stepY, color);
			graphics.fill(left, 0, left + stepX, height, color);
			graphics.fill(right, 0, right + stepX, height, color);
		}
	}
	//endregion
}
