package ctn.stoneadventure.common.stone_heart;

import ctn.stoneadventure.init.SaItems;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@EventBusSubscriber(
	modid = SA_ID
)
public class StoneHeartEatHandler {
	@SubscribeEvent
	public static void onItemUseFinish(Finish event) {
		if (event.getEntity() instanceof Player player) {
			if (event.getItem().is(SaItems.STONE_HEART.get())) {
				StoneHeartData.increase(player, 8.0F);
			}
		}
	}
}
