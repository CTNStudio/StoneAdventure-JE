package ctn.stoneadventure.event;

import ctn.stoneadventure.common.stone_heart.StoneHeartData;
import ctn.stoneadventure.network.StoneHeartSyncPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@EventBusSubscriber(
	modid = SA_ID
)
public class StoneHeartLoginHandler {
	/** 登录时把石之心的当前值与上限同步给客户端。 */
	@SubscribeEvent
	public static void onPlayerLogin(PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			PacketDistributor.sendToPlayer(
				player, new StoneHeartSyncPayload(StoneHeartData.get(player), StoneHeartData.getMax(player)), new CustomPacketPayload[0]
			);
		}
	}
}
