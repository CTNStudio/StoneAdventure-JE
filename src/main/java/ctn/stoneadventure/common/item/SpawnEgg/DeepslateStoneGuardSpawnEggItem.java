package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class DeepslateStoneGuardSpawnEggItem extends DeferredSpawnEggItem {
   public DeepslateStoneGuardSpawnEggItem() {
      super(SaEntityTypes.DEEPSLATE_STONE_GUARD, 16777215, 16777215, new Properties());
   }
}
