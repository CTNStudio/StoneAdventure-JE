package ctn.stoneadventure.common.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class PotionOfCorruptionItem extends Item {
   public PotionOfCorruptionItem(Properties props) {
      super(props);
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.DRINK;
   }

   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 28;
   }

   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
      ItemStack result = super.finishUsingItem(stack, level, entity);
      if (!level.isClientSide && entity instanceof Player player) {
         player.addEffect(new MobEffectInstance(MobEffects.WITHER, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.POISON, 400, 1));
      }

      return result;
   }
}
