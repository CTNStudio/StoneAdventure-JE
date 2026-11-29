package ctn.stoneadventure.event;

import ctn.stoneadventure.common.component.ForgeData;
import ctn.stoneadventure.common.petrification.SaPetrificationProtection;
import ctn.stoneadventure.init.SaDataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 不石珠（护甲，完全免疫但耗耐久）与石化珠（剑，命中附加石化值）。 */
@EventBusSubscriber(modid = "stoneadventure")
public final class SaPetrifyBeadEvents {
   private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   };

   private SaPetrifyBeadEvents() {
   }

   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent.Post event) {
      Player player = event.getEntity();
      if (player.level().isClientSide() || player.isDeadOrDying()) {
         return;
      }

      if (SaPetrificationProtection.hasUnpetrifiedBead(player) && player.tickCount % 20 == 0) {
         SaPetrificationEvents.clearPetrification(player);
      }

      for (EquipmentSlot slot : ARMOR_SLOTS) {
         ItemStack stack = player.getItemBySlot(slot);
         if (stack.isEmpty()) {
            continue;
         }
         ForgeData data = stack.get(SaDataComponents.FORGE_DATA.get());
         if (data == null) {
            continue;
         }
         int level = data.getLevel("unpetrified");
         if (level <= 0) {
            continue;
         }
         // 不石珠只有一档强度：插上就完全免疫石化，代价是每 3 秒掉 1 点耐久
         if (player.tickCount % 60 == 0 && stack.isDamageableItem()) {
            stack.hurtAndBreak(1, player, slot);
         }
      }
   }

   @SubscribeEvent
   public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
      LivingEntity target = event.getEntity();
      if (target.level().isClientSide()) {
         return;
      }
      if (!(event.getSource().getEntity() instanceof Player player) || target == player) {
         return;
      }

      ItemStack weapon = player.getMainHandItem();
      ForgeData data = weapon.get(SaDataComponents.FORGE_DATA.get());
      if (data == null) {
         return;
      }
      int level = data.getLevel("petrification");
      if (level > 0) {
         SaPetrificationEvents.applyBeadPetrification(target, level);
      }
   }
}
