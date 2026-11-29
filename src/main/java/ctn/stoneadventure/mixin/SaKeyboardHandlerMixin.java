package ctn.stoneadventure.mixin;

import ctn.stoneadventure.client.SaPetrificationClient;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 全身石化时只放行 F1-F12、ESC 与 T；界面（暂停/死亡/断线/聊天）内完全不拦截。 */
@Mixin(KeyboardHandler.class)
public class SaKeyboardHandlerMixin {
   @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
   private void sa$blockKeys(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || !SaPetrificationClient.shouldBlockKeys(minecraft.player)) {
         return;
      }
      if (action == 0) {
         return; // 松开事件放行，避免按键卡住
      }
      if ((key >= 290 && key <= 301) || key == 256 || key == 84) {
         return;
      }
      ci.cancel();
   }
}
