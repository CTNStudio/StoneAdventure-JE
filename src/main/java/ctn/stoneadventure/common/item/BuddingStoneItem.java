package ctn.stoneadventure.common.item;

import ctn.stoneadventure.init.SaBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class BuddingStoneItem extends Item {
   public BuddingStoneItem(Properties properties) {
      super(properties);
   }

   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      BlockState state = level.getBlockState(pos);
      if (!state.is(Blocks.FARMLAND)) {
         return super.useOn(context);
      } else {
         BlockPos above = pos.above();
         if (!level.getBlockState(above).isAir()) {
            return super.useOn(context);
         } else {
            if (!level.isClientSide) {
               level.setBlock(above, ((Block)SaBlocks.MIMIC_STONE_FLOWER.get()).defaultBlockState(), 3);
               level.playSound(null, above, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
               if (context.getPlayer() != null && !context.getPlayer().isCreative()) {
                  context.getItemInHand().shrink(1);
               }
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
         }
      }
   }
}
