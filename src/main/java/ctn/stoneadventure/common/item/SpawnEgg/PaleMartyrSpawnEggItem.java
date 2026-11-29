package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class PaleMartyrSpawnEggItem extends DeferredSpawnEggItem {
   public PaleMartyrSpawnEggItem() {
      super(SaEntityTypes.PALE_MARTYR, 16777215, 16777215, new Properties());
   }
}
