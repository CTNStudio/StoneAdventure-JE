package ctn.stoneadventure.mixin;

import ctn.stoneadventure.client.SaPetrificationClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class SaMouseHandlerMixin {
   @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
   private void sa$blockPress(long window, int button, int action, int modifiers, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && SaPetrificationClient.shouldBlockMouse(minecraft.player)) {
         ci.cancel();
      }
   }

   @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
   private void sa$blockScroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && SaPetrificationClient.shouldBlockMouse(minecraft.player)) {
         ci.cancel();
      }
   }

   @Inject(method = "onMove", at = @At("HEAD"), cancellable = true)
   private void sa$blockLook(long window, double x, double y, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && SaPetrificationClient.shouldBlockMouse(minecraft.player)) {
         ci.cancel();
      }
   }
}
