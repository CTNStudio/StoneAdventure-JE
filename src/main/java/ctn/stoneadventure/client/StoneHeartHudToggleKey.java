package ctn.stoneadventure.client;

import ctn.stoneadventure.client.hud.StoneHeartHudMode;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** H 键在心形石心 HUD 与血条 HUD 之间切换。 */
@EventBusSubscriber(modid = SA_ID, value = Dist.CLIENT)
public final class StoneHeartHudToggleKey {
	private StoneHeartHudToggleKey() {
	}

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		while (SaKeyMappings.STONE_HEART_HUD.consumeClick()) {
			if (minecraft.player == null || minecraft.screen != null) {
				continue;
			}
			StoneHeartHudMode.toggle();
			minecraft.player.displayClientMessage(
				Component.translatable(
					StoneHeartHudMode.isBar()
						? "message.stoneadventure.stone_heart_hud_bar"
						: "message.stoneadventure.stone_heart_hud_heart"
				),
				true
			);
		}
	}
}
