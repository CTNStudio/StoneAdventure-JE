package ctn.stoneadventure.event;

import ctn.stoneadventure.common.block.StoneSummonerBlock;
import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaItems;
import ctn.stoneadventure.init.SaSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class BloodOfferingVialEvents {
   @SubscribeEvent
   public static void onUseOnBlock(UseItemOnBlockEvent event) {
      Player player = event.getPlayer();
      ItemStack stack = event.getItemStack();
      Level level = event.getLevel();
      BlockPos pos = event.getPos();
      if (stack.is((Item)SaItems.BLOOD_OFFERING_VIAL.get())) {
         BlockState state = level.getBlockState(pos);
         if (state.is((Block)SaBlocks.STONE_SUMMONER.get())) {
            if (player instanceof ServerPlayer sp) {
               sp.swing(InteractionHand.MAIN_HAND, true);
            }

            Direction facing = (Direction)state.getValue(StoneSummonerBlock.FACING);
            if (!level.isClientSide) {
               level.playSound(null, pos, SaSoundEvents.SACRIFICIAL_BLOOD_INFUSION.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
               level.setBlockAndUpdate(
                  pos,
                  (BlockState)((StoneSummonerBlock)SaBlocks.STONE_SUMMONER_ACTIVATED.get()).defaultBlockState().setValue(StoneSummonerBlock.FACING, facing)
               );
               if (level instanceof ServerLevel serverLevel) {
                  AltarChargingHandler.startCharging(serverLevel, pos);
               }

               if (!player.getAbilities().instabuild) {
                  stack.shrink(1);
               }
            }

            event.setCanceled(true);
         }
      }
   }
}
