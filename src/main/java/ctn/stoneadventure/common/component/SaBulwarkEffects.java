package ctn.stoneadventure.common.component;

import ctn.stoneadventure.init.SaDataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class SaBulwarkEffects {
   @SubscribeEvent
   public static void onLivingDamage(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (!player.level().isClientSide) {
            if (!event.getSource().is(DamageTypes.GENERIC_KILL)) {
               int level = 0;

               for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                  ItemStack armor = player.getItemBySlot(slot);
                  ForgeData data = (ForgeData)armor.get((DataComponentType)SaDataComponents.FORGE_DATA.get());
                  if (data != null) {
                     level = Math.max(level, data.getLevel("bulwark"));
                  }
               }

               if (level > 0) {
                  float chance = 0.05F + (level - 1) * 0.04090909F;
                  if (player.getRandom().nextFloat() < chance) {
                     event.setAmount(0.0F);
                     event.setCanceled(true);
                  }
               }
            }
         }
      }
   }
}
