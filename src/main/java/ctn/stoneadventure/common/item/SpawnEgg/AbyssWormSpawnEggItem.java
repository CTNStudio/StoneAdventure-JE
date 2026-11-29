package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class AbyssWormSpawnEggItem extends DeferredSpawnEggItem {
   public AbyssWormSpawnEggItem() {
      super(SaEntityTypes.ABYSS_WORM, 16777215, 16777215, new Properties());
   }
}
