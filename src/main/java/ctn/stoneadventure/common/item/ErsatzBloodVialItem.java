package ctn.stoneadventure.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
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

public class ErsatzBloodVialItem extends Item {
   public ErsatzBloodVialItem(Properties properties) {
      super(properties);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      player.startUsingItem(hand);
      return InteractionResultHolder.consume(player.getItemInHand(hand));
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.DRINK;
   }

   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 28;
   }

   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
      if (entity instanceof ServerPlayer player) {
         level.playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.GENERIC_DRINK,
            SoundSource.PLAYERS,
            0.5F,
            0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
         );
         player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.HARM, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.POISON, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.WITHER, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.WIND_CHARGED, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.WEAVING, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.OOZING, 400, 0));
         player.addEffect(new MobEffectInstance(MobEffects.INFESTED, 400, 0));
         player.sendSystemMessage(Component.translatable("stoneadventure.ersatz_blood_vial.chaos").withStyle(ChatFormatting.DARK_PURPLE));
      }

      if (entity instanceof Player player && !player.getAbilities().instabuild) {
         stack.shrink(1);
      }

      if (entity instanceof Player player) {
         ItemStack glass = new ItemStack(Items.GLASS_BOTTLE);
         if (stack.isEmpty()) {
            return glass;
         }

         if (!player.getInventory().add(glass)) {
            player.drop(glass, false);
         }
      }

      return stack;
   }
}
