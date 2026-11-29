package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class SandstoneShooterSpawnEggItem extends DeferredSpawnEggItem {
   public SandstoneShooterSpawnEggItem() {
      super(SaEntityTypes.SANDSTONE_SHOOTER, 16777215, 16777215, new Properties());
   }
}
