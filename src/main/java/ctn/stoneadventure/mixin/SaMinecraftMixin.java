package ctn.stoneadventure.mixin;

import ctn.stoneadventure.client.SaPetrificationClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class SaMinecraftMixin {
   @Inject(method = "tick", at = @At("TAIL"))
   private void sa$tickPetrification(CallbackInfo ci) {
      Minecraft minecraft = (Minecraft) (Object) this;
      if (minecraft.player != null && SaPetrificationClient.isFullyPetrified(minecraft.player)) {
         SaPetrificationClient.clearMovementInput(minecraft.player);
      }
   }
}
