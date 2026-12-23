package ctn.stoneadventure.common.stone_heart;

import ctn.stoneadventure.common.item.StoneHeartItem;
import ctn.stoneadventure.init.SaItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
		if (!(event.getEntity() instanceof ServerPlayer player) || !event.getItem().is(SaItems.STONE_HEART.get())) {
			return;
		}

		int heartLevel = StoneHeartItem.getLevel(event.getItem());
		if (!StoneHeartData.raiseTo(player, heartLevel)) {
			return;
		}

		player.displayClientMessage(
			Component.translatable("message.stoneadventure.stone_heart_upgrade", heartLevel),
			true
		);
		player.level().playSound(
			null,
			player.blockPosition(),
			SoundEvents.PLAYER_LEVELUP,
			SoundSource.PLAYERS,
			0.6F,
			1.4F
		);
	}
}
