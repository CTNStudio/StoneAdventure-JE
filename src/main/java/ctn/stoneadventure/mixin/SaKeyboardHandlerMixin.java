package ctn.stoneadventure.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import ctn.stoneadventure.client.SaPetrificationClient;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class SaKeyboardHandlerMixin {
	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void sa$blockKeys(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || !SaPetrificationClient.shouldBlockKeys(minecraft.player)) {
			return;
		}
		if (action == 0) {
			return;
		}
		if ((key >= 290 && key <= 301) || key == 256 || key == 84 || key == 47 || key == 71 || key == 82) {
			return;
		}
		if (InputConstants.isKeyDown(window, GLFW.GLFW_KEY_F3)) {
			return;
		}
		ci.cancel();
	}
}
