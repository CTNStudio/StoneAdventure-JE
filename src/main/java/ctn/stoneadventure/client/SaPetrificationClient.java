package ctn.stoneadventure.client;

import ctn.stoneadventure.client.renderer.SaPetrificationShaders;
import ctn.stoneadventure.common.petrification.SaPetrificationProtection;
import ctn.stoneadventure.event.SaPetrificationEvents;
import ctn.stoneadventure.init.SaMobEffects;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** 石化客户端：第一人称暗角随进度加深，50% 锁移动输入，100% 再锁操作。 */
@EventBusSubscriber(modid = "stoneadventure", value = Dist.CLIENT)
public final class SaPetrificationClient {

   private SaPetrificationClient() {
   }

   public static int getPercent(LocalPlayer player) {
      return player == null || player.isDeadOrDying() ? 0 : SaPetrifyVisualData.getPercent(player);
   }

   public static boolean isFullyPetrified(LocalPlayer player) {
      return player != null && !player.isDeadOrDying() && SaPetrificationEvents.isFullyPetrified(player);
   }

   /** 只在游戏内锁鼠标，ESC 菜单/死亡界面里放行 */
   public static boolean shouldBlockMouse(LocalPlayer player) {
      return Minecraft.getInstance().screen == null && isFullyPetrified(player);
   }

   public static boolean shouldBlockKeys(LocalPlayer player) {
      return Minecraft.getInstance().screen == null && isFullyPetrified(player);
   }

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
      input.shiftKeyDown = false;
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return;
      }
      if (getPercent(player) >= SaPetrificationEvents.LEG_PERCENT) {
         clearMovementInput(player);
      }
      if (isFullyPetrified(player)) {
         player.stopFallFlying();
      }
      if (player.tickCount % 200 == 0 && Minecraft.getInstance().level != null) {
         java.util.Set<Integer> alive = new java.util.HashSet<>();
         for (net.minecraft.world.entity.Entity entity : Minecraft.getInstance().level.entitiesForRendering()) {
            alive.add(entity.getId());
         }
         SaPetrifyVisualData.retain(alive);
      }
   }

   @SubscribeEvent
   public static void onRenderGuiPost(RenderGuiEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player == null) {
         return;
      }
      if (player.hasEffect(SaMobEffects.TOTEM_WARD)) {
         renderTotemWardHud(event.getGuiGraphics(), player, minecraft);
      }
   }

   /** 全屏暗角：NDC 铺满 quad，着色器按到中心的距离算暗角。 */
   public static void renderVignette(int percent) {
      if (percent <= 0) {
         return;
      }
      ShaderInstance shader = SaPetrificationShaders.getPetrifyVignetteShader();
      if (shader == null) {
         return;
      }
      float ratio = Mth.clamp(percent / (float) SaPetrificationEvents.FULL_PERCENT, 0.0F, 1.0F);
      // inner 从 1.60（四角都碰不到）收到 0.32（只剩中间一小块），strength 逐渐拉满
      float inner = 1.60F - ratio * 1.28F;
      float strength = 0.10F + ratio * 0.88F;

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

   private static void renderTotemWardHud(GuiGraphics guiGraphics, LocalPlayer player, Minecraft minecraft) {
      MobEffectInstance ward = player.getEffect(SaMobEffects.TOTEM_WARD);
      if (ward == null) {
         return;
      }
      int durationSeconds = Math.max(0, ward.getDuration() / 20);
      String time = String.format("%02d:%02d", durationSeconds / 60, durationSeconds % 60);
      String label = ward.getEffect().value().getDisplayName().getString();
      String text = label + " " + time;

      // 右上角，纯文字倒计时，和参考图一致
      int x = guiGraphics.guiWidth() - minecraft.font.width(text) - 8;
      int y = 8;
      guiGraphics.drawString(minecraft.font, text, x, y, 0xFFFFC24A, true);
   }


   public static boolean isProtected(LocalPlayer player) {
      return player != null && SaPetrificationProtection.isProtected(player);
   }
}
