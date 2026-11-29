package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class MoltenStoneShooterSpawnEggItem extends DeferredSpawnEggItem {
   public MoltenStoneShooterSpawnEggItem() {
      super(SaEntityTypes.MOLTEN_STONE_SHOOTER, 16777215, 16777215, new Properties());
   }
}
