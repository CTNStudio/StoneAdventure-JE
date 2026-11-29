package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class StoneFissuringHuskSpawnEggItem extends DeferredSpawnEggItem {
   public StoneFissuringHuskSpawnEggItem() {
      super(SaEntityTypes.STONE_FISSURING_HUSK, 16777215, 16777215, new Properties());
   }
}
