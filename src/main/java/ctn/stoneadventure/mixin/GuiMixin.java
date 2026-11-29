package ctn.stoneadventure.mixin;

import ctn.stoneadventure.client.PaleMartyrBindingClientData;
import ctn.stoneadventure.client.SaPetrificationClient;
import ctn.stoneadventure.client.SaPetrifyVisualData;
import ctn.stoneadventure.client.hud.StoneHeartHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Gui.class})
public class GuiMixin {
   /** 石化暗角：在 HUD 绘制之前铺满整屏，只压暗世界，物品栏保持原亮度 */
   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   private void stoneadventure$renderPetrifyVignette(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.level == null) {
         return;
      }
      SaPetrificationClient.renderVignette(SaPetrifyVisualData.getPercent(minecraft.player));
   }

   @Inject(
      method = {"renderHealthLevel"},
      at = {@At("RETURN")}
   )
   private void stoneadventure$renderStoneHeart(GuiGraphics guiGraphics, CallbackInfo ci) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && !mc.options.hideGui) {
         if (!mc.player.isCreative() && !mc.player.isSpectator()) {
            Gui gui = (Gui)(Object)this;
            int baseX = guiGraphics.guiWidth() / 2 - 91;
            int baseY = guiGraphics.guiHeight() - gui.leftHeight;
            int usedHeight = StoneHeartHud.render(guiGraphics, baseY, baseX);
            if (usedHeight > 0) {
               gui.leftHeight += usedHeight;
            }
         }
      }
   }

   @Inject(
      method = {"render"},
      at = {@At("TAIL")}
   )
   private void stoneadventure$renderPaleMartyrBinding(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
      if (PaleMartyrBindingClientData.isBound()) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null && !mc.options.hideGui) {
            Component title = Component.translatable("stoneadventure.pale_martyr.binding_hud");
            Component hint = mc.player.experienceLevel >= 55
               ? Component.translatable("stoneadventure.pale_martyr.binding_hint")
               : Component.translatable("stoneadventure.pale_martyr.binding_hint_low");
            int width = Math.max(mc.font.width(title), mc.font.width(hint));
            int x = 8;
            int y = 8;
            guiGraphics.fill(x - 8, y - 4, x + width + 8, y + 22, -1879048192);
            guiGraphics.drawString(mc.font, title, x, y, -1513240, true);
            guiGraphics.drawString(mc.font, hint, x, y + 11, -4671304);
         }
      }
   }
}
