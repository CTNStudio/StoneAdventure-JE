package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class MoltenStoneGuardSpawnEggItem extends DeferredSpawnEggItem {
   public MoltenStoneGuardSpawnEggItem() {
      super(SaEntityTypes.MOLTEN_STONE_GUARD, 16777215, 16777215, new Properties());
   }
}
