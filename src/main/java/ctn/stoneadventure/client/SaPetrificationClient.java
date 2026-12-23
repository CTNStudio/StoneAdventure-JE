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

/** 石化客户端：第一人称暗角随进度加深，50% 锁移动输入，100% 再锁操作。 */
@EventBusSubscriber(modid = SA_ID, value = Dist.CLIENT)
public final class SaPetrificationClient {

	private SaPetrificationClient() {
	}

	//region 石化状态查询

	/** 取本地玩家的石化百分比；死亡或未登录时按 0 处理 */
	public static int getPercent(LocalPlayer player) {
		if (player == null || player.isDeadOrDying()) {
			return 0;
		}
		int percent = SaPetrifyVisualData.getPercent(player);
		// 服务端已清除但归零包丢失时的兜底：身上没有任何石化效果就不再锁操作。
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
		// 50% 只是腿锁死，不能因为残留的 1 级 buff 继续按完全石化处理。
		if (percent > 0 && percent < SaPetrificationState.FULL_PERCENT) {
			return false;
		}
		return SaPetrificationState.isFullyPetrified(player);
	}

	/** 只在游戏内锁鼠标，ESC 菜单/死亡界面里放行 */
	public static boolean shouldBlockMouse(LocalPlayer player) {
		return Minecraft.getInstance().screen == null && isFullyPetrified(player);
	}

	public static boolean shouldBlockKeys(LocalPlayer player) {
		return Minecraft.getInstance().screen == null && isFullyPetrified(player);
	}

	/** 该玩家是否被石化保护（免除石化） */
	public static boolean isProtected(LocalPlayer player) {
		return player != null && SaPetrificationProtection.isProtected(player);
	}
	//endregion

	//region 石化期间的输入锁

	/** 清掉移动输入，防止石化后仍能走动 */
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
		// 每 200 tick 清一次缓存，丢掉已经不在场景里的实体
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

	/** 全屏暗角：优先走自定义着色器，光影或着色器缺失时退化为 GUI 渐变。 */
	public static void renderVignette(GuiGraphics graphics, int percent) {
		if (percent <= 0) {
			return;
		}
		float ratio = Mth.clamp(percent / (float) SaPetrificationState.FULL_PERCENT, 0.0F, 1.0F);
		// inner 从 1.60（四角都碰不到）收到 0.32（只剩中间一小块），strength 逐渐拉满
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
		// 手动把 ColorModulator（强度/半径）刷进 uniform，GUI 阶段不会自动走 setDefaultUniforms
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

	/** 光影下的替代方案：逐层加深的黑色边框，不依赖任何自定义着色器，强度压得比着色器版更低。 */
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
