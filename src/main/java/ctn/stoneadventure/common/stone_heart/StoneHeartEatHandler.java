package ctn.stoneadventure.common.stone_heart;

import ctn.stoneadventure.init.SaItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class StoneHeartEatHandler {
   @SubscribeEvent
   public static void onItemUseFinish(Finish event) {
      if (event.getEntity() instanceof Player player) {
         if (event.getItem().is((Item)SaItems.STONE_HEART.get())) {
            StoneHeartData.increase(player, 8.0F);
         }
      }
   }
}
