package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class SculkStatueSpawnEggItem extends DeferredSpawnEggItem {
   public SculkStatueSpawnEggItem() {
      super(SaEntityTypes.SCULK_STATUE, 16777215, 16777215, new Properties());
   }
}
