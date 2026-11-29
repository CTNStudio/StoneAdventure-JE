package ctn.stoneadventure.event;

import ctn.stoneadventure.init.SaItems;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@EventBusSubscriber(
	modid = SA_ID
)
public class FuelEvents {
	/** 岩浆残骸烧 3000 tick，含油凋零残骸烧 2000 tick。 */
	@SubscribeEvent
	public static void onFuelBurnTime(FurnaceFuelBurnTimeEvent event) {
		if (event.getItemStack().is(SaItems.LAVATIC_REMAINS.get())) {
			event.setBurnTime(3000);
		}

		if (event.getItemStack().is(SaItems.OILY_WITHERED_REMAINS.get())) {
			event.setBurnTime(2000);
		}
	}
}
