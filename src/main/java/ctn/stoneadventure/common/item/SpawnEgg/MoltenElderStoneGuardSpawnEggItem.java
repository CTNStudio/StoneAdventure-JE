package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class MoltenElderStoneGuardSpawnEggItem extends DeferredSpawnEggItem {
   public MoltenElderStoneGuardSpawnEggItem() {
      super(SaEntityTypes.MOLTEN_ELDER_STONE_GUARD, 16777215, 16777215, new Properties());
   }
}
