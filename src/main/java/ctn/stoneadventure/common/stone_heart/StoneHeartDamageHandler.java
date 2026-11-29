package ctn.stoneadventure.common.stone_heart;

import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class StoneHeartDamageHandler {
   @SubscribeEvent
   public static void onLivingDamage(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (!event.getSource().is(DamageTypes.GENERIC_KILL)) {
            float heart = StoneHeartData.get(player);
            if (!(heart <= 0.0F)) {
               float damage = event.getAmount();
               float heartDamage = Math.min(damage, heart);
               float remaining = damage - heartDamage;
               StoneHeartData.set(player, heart - heartDamage);
               event.setAmount(remaining);
            }
         }
      }
   }
}
