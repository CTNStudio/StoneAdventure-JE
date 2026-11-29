package ctn.stoneadventure.common.entity.block;

import ctn.stoneadventure.init.SaBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class PetrifiedHuskBlockEntity extends BlockEntity {
   public PetrifiedHuskBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)SaBlockEntities.PETRIFIED_HUSK.get(), pos, state);
   }
}
