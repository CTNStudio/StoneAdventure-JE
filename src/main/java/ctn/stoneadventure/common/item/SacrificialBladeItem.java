package ctn.stoneadventure.common.item;

import ctn.stoneadventure.init.SaItems;
import ctn.stoneadventure.init.SaSoundEvents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public class SacrificialBladeItem extends Item {
   public SacrificialBladeItem(Properties props) {
      super(props);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      int glassSlot = -1;

      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack inv = player.getInventory().getItem(i);
         if (inv.is(Items.GLASS_BOTTLE)) {
            glassSlot = i;
            break;
         }
      }

      if (glassSlot == -1) {
         return InteractionResultHolder.pass(stack);
      } else {
         if (!level.isClientSide) {
            ItemStack glass = player.getInventory().getItem(glassSlot);
            glass.shrink(1);
            if (glass.isEmpty()) {
               player.getInventory().setItem(glassSlot, ItemStack.EMPTY);
            }

            player.setItemInHand(hand, new ItemStack((ItemLike)SaItems.BLOOD_BOTTLE.get()));
            player.hurt(player.damageSources().magic(), 10.0F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SaSoundEvents.POURED_INTO_THE_BOTTLE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         }

         return InteractionResultHolder.consume(stack);
      }
   }
}
