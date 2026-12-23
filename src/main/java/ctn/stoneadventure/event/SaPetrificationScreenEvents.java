package ctn.stoneadventure.event;

import ctn.stoneadventure.client.SaPetrificationClient;
import ctn.stoneadventure.common.petrification.SaPetrificationState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.debug.GameModeSwitcherScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent.Opening;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 手部石化后禁用物品栏；全身石化后除 ESC、死亡、断线、聊天外全部禁用。 */
@EventBusSubscriber(modid = SA_ID, value = Dist.CLIENT)
public final class SaPetrificationScreenEvents {
	private SaPetrificationScreenEvents() {
	}

	@SubscribeEvent
	public static void onScreenOpening(Opening event) {
		if (event.getNewScreen() == null) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) {
			return;
		}

		// 任何阶段都必须能打开 ESC 暂停菜单、死亡界面、断线界面、聊天框（T / 斜杠指令），以及 F3+F4 模式切换
		if (event.getNewScreen() instanceof PauseScreen
			|| event.getNewScreen() instanceof DeathScreen
			|| event.getNewScreen() instanceof ProgressScreen
			|| event.getNewScreen() instanceof ChatScreen
			|| event.getNewScreen() instanceof GameModeSwitcherScreen) {
			return;
		}

		int percent = SaPetrificationClient.getPercent(minecraft.player);
		if (percent >= SaPetrificationState.FULL_PERCENT) {
			event.setCanceled(true);
			return;
		}
		if (percent >= SaPetrificationState.HAND_PERCENT
			&& (event.getNewScreen() instanceof InventoryScreen || event.getNewScreen() instanceof CreativeModeInventoryScreen)) {
			event.setCanceled(true);
		}
	}
}
