package ctn.stoneadventure.event;

import ctn.stoneadventure.init.SaItems;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class SaFluidEvents {
   @SubscribeEvent
   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerItem(FluidHandler.ITEM, (stack, context) -> new FluidBucketWrapper(stack), new ItemLike[]{(ItemLike)SaItems.OIL_BUCKET.get()});
   }
}
