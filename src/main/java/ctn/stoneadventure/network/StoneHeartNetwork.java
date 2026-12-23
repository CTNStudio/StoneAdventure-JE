package ctn.stoneadventure.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 注册本模组所有服务端到客户端的同步包。 */
@EventBusSubscriber(
	modid = SA_ID
)
public class StoneHeartNetwork {
	@SubscribeEvent
	public static void register(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar("1");
		registrar.playToClient(StoneHeartSyncPayload.TYPE, StoneHeartSyncPayload.STREAM_CODEC, StoneHeartSyncPayload::handle);
		registrar.playToClient(PaleMartyrBindingPayload.TYPE, PaleMartyrBindingPayload.STREAM_CODEC, PaleMartyrBindingPayload::handle);
		registrar.playToClient(SaPetrifySyncPayload.TYPE, SaPetrifySyncPayload.STREAM_CODEC, SaPetrifySyncPayload::handle);
		registrar.playToClient(SaTotemActivatePayload.TYPE, SaTotemActivatePayload.STREAM_CODEC, SaTotemActivatePayload::handle);
		registrar.playToClient(SaSkyGazePayload.TYPE, SaSkyGazePayload.STREAM_CODEC, SaSkyGazePayload::handle);
		registrar.playToServer(SaStoneHeartRescuePayload.TYPE, SaStoneHeartRescuePayload.STREAM_CODEC, SaStoneHeartRescuePayload::handle);
		registrar.playToServer(SaStrugglePayload.TYPE, SaStrugglePayload.STREAM_CODEC, SaStrugglePayload::handle);
	}
}
