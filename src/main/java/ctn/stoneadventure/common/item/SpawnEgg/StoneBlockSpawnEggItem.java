package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class StoneBlockSpawnEggItem extends DeferredSpawnEggItem {
   public StoneBlockSpawnEggItem() {
      super(SaEntityTypes.STONE_BLOCK, 16777215, 16777215, new Properties());
   }
}
