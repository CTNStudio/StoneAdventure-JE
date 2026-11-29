package ctn.stoneadventure.common.block;

import ctn.stoneadventure.event.SaPetrificationEvents;
import ctn.stoneadventure.init.SaFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.FlowingFluid;

public class OilBlock extends LiquidBlock {
   public OilBlock(Properties properties) {
      super((FlowingFluid) SaFluids.OIL.get(), properties);
   }

   @Override
   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      super.entityInside(state, level, pos, entity);
      if (!level.isClientSide() && entity instanceof LivingEntity living) {
         SaPetrificationEvents.onOilContact(living, living.tickCount);
      }
   }
}
