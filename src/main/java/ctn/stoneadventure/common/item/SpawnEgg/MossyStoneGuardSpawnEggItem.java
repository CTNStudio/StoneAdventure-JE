package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class MossyStoneGuardSpawnEggItem extends DeferredSpawnEggItem {
   public MossyStoneGuardSpawnEggItem() {
      super(SaEntityTypes.MOSSY_STONE_GUARD, 16777215, 16777215, new Properties());
   }
}
