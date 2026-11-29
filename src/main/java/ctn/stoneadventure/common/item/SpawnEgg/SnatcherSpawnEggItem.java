package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class SnatcherSpawnEggItem extends DeferredSpawnEggItem {
   public SnatcherSpawnEggItem() {
      super(SaEntityTypes.SNATCHER, 16777215, 16777215, new Properties());
   }
}
