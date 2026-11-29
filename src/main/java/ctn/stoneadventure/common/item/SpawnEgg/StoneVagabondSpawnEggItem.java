package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class StoneVagabondSpawnEggItem extends DeferredSpawnEggItem {
   public StoneVagabondSpawnEggItem() {
      super(SaEntityTypes.STONE_VAGABOND, 16777215, 16777215, new Properties());
   }
}
