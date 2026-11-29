package ctn.stoneadventure.event.cilent;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class ItemPropertyEvents {
   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
   }
}
