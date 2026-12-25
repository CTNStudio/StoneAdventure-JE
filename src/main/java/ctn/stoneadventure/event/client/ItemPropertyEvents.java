package ctn.stoneadventure.event.client;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@EventBusSubscriber(
	modid = SA_ID
)
public class ItemPropertyEvents {
	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
	}
}
