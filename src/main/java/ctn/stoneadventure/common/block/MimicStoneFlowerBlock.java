package ctn.stoneadventure.common.block;

import ctn.stoneadventure.init.SaItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class MimicStoneFlowerBlock extends CropBlock {
   public MimicStoneFlowerBlock(Properties properties) {
      super(properties);
   }

   protected ItemLike getBaseSeedId() {
      return (ItemLike)SaItems.BUDDING_STONE.get();
   }

   public int getMaxAge() {
      return 4;
   }
}
