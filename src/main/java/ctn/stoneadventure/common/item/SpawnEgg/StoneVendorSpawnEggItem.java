package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class StoneVendorSpawnEggItem extends DeferredSpawnEggItem {
   public StoneVendorSpawnEggItem() {
      super(SaEntityTypes.STONE_VENDOR, 16777215, 16777215, new Properties());
   }
}
