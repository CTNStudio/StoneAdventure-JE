package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class StonePuppetSpawnEggItem extends DeferredSpawnEggItem {
   public StonePuppetSpawnEggItem() {
      super(SaEntityTypes.STONE_PUPPET, 16777215, 16777215, new Properties());
   }
}
