package ctn.stoneadventure.client;

import ctn.stoneadventure.network.SaStoneHeartRescuePayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 完全石化时按 G 发送石心共鸣请求。 */
@EventBusSubscriber(modid = SA_ID, value = Dist.CLIENT)
public final class SaStoneHeartRescueKey {
	private SaStoneHeartRescueKey() {
	}

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		while (SaKeyMappings.STONE_HEART_RESCUE.consumeClick()) {
			if (minecraft.player == null || minecraft.screen != null) {
				continue;
			}
			if (!SaPetrificationClient.isFullyPetrified(minecraft.player)) {
				continue;
			}
			PacketDistributor.sendToServer(new SaStoneHeartRescuePayload());
		}
	}
}
