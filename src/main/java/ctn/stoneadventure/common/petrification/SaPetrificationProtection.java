package ctn.stoneadventure.common.petrification;

import ctn.stoneadventure.common.component.ForgeData;
import ctn.stoneadventure.datagen.SaTags;
import ctn.stoneadventure.init.SaDataComponents;
import ctn.stoneadventure.init.SaMobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 石化保护：石头生物、不石护盾、护甲不石珠。 */
public final class SaPetrificationProtection {
   private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   };

   private SaPetrificationProtection() {
   }

   /** 石头生物（stone_guard / stone_shooter / 各种变体、石像、石偶等）永远不会被石化 */
   public static boolean isImmuneToPetrification(LivingEntity entity) {
      return entity.getType().is(SaTags.ScEntityTypes.PETRIFICATION_IMMUNE);
   }

   public static boolean hasTotemWard(LivingEntity entity) {
      return entity instanceof Player player && player.hasEffect(SaMobEffects.TOTEM_WARD);
   }

   public static boolean hasUnpetrifiedBead(Player player) {
      for (EquipmentSlot slot : ARMOR_SLOTS) {
         ItemStack stack = player.getItemBySlot(slot);
         if (stack.isEmpty()) {
            continue;
         }
         ForgeData data = stack.get(SaDataComponents.FORGE_DATA.get());
         if (data != null && data.getLevel("unpetrified") > 0) {
            return true;
         }
      }
      return false;
   }

   public static boolean isProtected(LivingEntity entity) {
      if (isImmuneToPetrification(entity)) {
         return true;
      }
      if (!(entity instanceof Player player)) {
         return false;
      }
      return hasTotemWard(player) || hasUnpetrifiedBead(player);
   }
}
