package ctn.stoneadventure.common.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class PotionOfGrowthItem extends Item {
   public PotionOfGrowthItem(Properties props) {
      super(props);
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.DRINK;
   }

   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 28;
   }

   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
      if (!level.isClientSide && entity instanceof Player player) {
         player.getFoodData().eat(1, 0.6F);
         player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 1));
      }

      ItemStack result = entity instanceof Player ? new ItemStack(Items.GLASS_BOTTLE) : ItemStack.EMPTY;
      if (!(entity instanceof Player p && p.getAbilities().instabuild)) {
         stack.shrink(1);
      }

      if (stack.isEmpty()) {
         return result;
      } else {
         if (entity instanceof Player p && !p.getInventory().add(result)) {
            p.drop(result, false);
         }

         return stack;
      }
   }
}
