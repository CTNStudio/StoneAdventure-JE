package ctn.stoneadventure.client;

import ctn.stoneadventure.common.petrification.SaPetrificationState;
import ctn.stoneadventure.network.SaStrugglePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 石化过半后按住 R 挣扎，只在按下/松开时发一次包。 */
@EventBusSubscriber(modid = SA_ID, value = Dist.CLIENT)
public final class SaStruggleKey {
	private static boolean wasDown;

	private SaStruggleKey() {
	}

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		boolean down = player != null
			&& minecraft.screen == null
			&& SaPetrificationClient.getPercent(player) >= SaPetrificationState.LEG_PERCENT
			&& SaKeyMappings.STRUGGLE.isDown();
		if (down != wasDown) {
			wasDown = down;
			PacketDistributor.sendToServer(new SaStrugglePayload(down));
		}
	}
}
