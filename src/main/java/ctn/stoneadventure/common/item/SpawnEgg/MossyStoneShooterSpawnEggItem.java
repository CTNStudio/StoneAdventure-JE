package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class MossyStoneShooterSpawnEggItem extends DeferredSpawnEggItem {
   public MossyStoneShooterSpawnEggItem() {
      super(SaEntityTypes.MOSSY_STONE_SHOOTER, 16777215, 16777215, new Properties());
   }
}
