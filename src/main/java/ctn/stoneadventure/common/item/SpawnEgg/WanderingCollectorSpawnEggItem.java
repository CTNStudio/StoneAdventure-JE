package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class WanderingCollectorSpawnEggItem extends DeferredSpawnEggItem {
   public WanderingCollectorSpawnEggItem() {
      super(SaEntityTypes.WANDERING_COLLECTOR, 16777215, 16777215, new Properties());
   }
}
