package ctn.stoneadventure.event;

import ctn.stoneadventure.init.SaItems;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class FuelEvents {
   @SubscribeEvent
   public static void onFuelBurnTime(FurnaceFuelBurnTimeEvent event) {
      if (event.getItemStack().is((Item)SaItems.LAVATIC_REMAINS.get())) {
         event.setBurnTime(3000);
      }

      if (event.getItemStack().is((Item)SaItems.OILY_WITHERED_REMAINS.get())) {
         event.setBurnTime(2000);
      }
   }
}
