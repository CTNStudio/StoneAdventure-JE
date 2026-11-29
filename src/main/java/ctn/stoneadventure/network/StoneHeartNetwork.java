package ctn.stoneadventure.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class StoneHeartNetwork {
   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      registrar.playToClient(StoneHeartSyncPayload.TYPE, StoneHeartSyncPayload.STREAM_CODEC, StoneHeartSyncPayload::handle);
      registrar.playToClient(PaleMartyrBindingPayload.TYPE, PaleMartyrBindingPayload.STREAM_CODEC, PaleMartyrBindingPayload::handle);
      registrar.playToClient(SaPetrifySyncPayload.TYPE, SaPetrifySyncPayload.STREAM_CODEC, SaPetrifySyncPayload::handle);
      registrar.playToClient(SaTotemActivatePayload.TYPE, SaTotemActivatePayload.STREAM_CODEC, SaTotemActivatePayload::handle);
   }
}
