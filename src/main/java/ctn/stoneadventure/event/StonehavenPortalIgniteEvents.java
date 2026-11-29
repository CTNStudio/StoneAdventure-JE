package ctn.stoneadventure.event;

import ctn.stoneadventure.common.block.StonehavenPortalShape;
import ctn.stoneadventure.init.SaBlocks;
import ctn.stonecraft.init.ScItems;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class StonehavenPortalIgniteEvents {
   @SubscribeEvent
   public static void onUseItemOnBlock(UseItemOnBlockEvent event) {
      if (event.getHand() == InteractionHand.MAIN_HAND) {
         if (event.getItemStack().is((Item)ScItems.STONE_STAR.get())) {
            Level level = event.getLevel();
            BlockPos pos = event.getPos();
            BlockState state = level.getBlockState(pos);
            if (!state.is((Block)SaBlocks.STONEHAVEN_PORTAL.get())) {
               Optional<StonehavenPortalShape> shape = StonehavenPortalShape.findEmptyPortalShape(level, pos, Axis.X);
               if (shape.isEmpty()) {
                  for (Direction dir : Plane.HORIZONTAL) {
                     BlockPos inner = pos.relative(dir);
                     shape = StonehavenPortalShape.findEmptyPortalShape(level, inner, Axis.X);
                     if (shape.isPresent()) {
                        break;
                     }
                  }
               }

               if (!shape.isEmpty()) {
                  if (level.isClientSide) {
                     event.cancelWithResult(ItemInteractionResult.SUCCESS);
                  } else {
                     shape.get().createPortalBlocks();
                     level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                     event.cancelWithResult(ItemInteractionResult.SUCCESS);
                  }
               }
            }
         }
      }
   }
}
