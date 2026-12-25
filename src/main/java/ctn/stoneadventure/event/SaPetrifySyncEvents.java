package ctn.stoneadventure.event;

import ctn.stoneadventure.common.petrification.SaPetrificationState;
import ctn.stoneadventure.common.petrification.SaPetrificationSync;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@EventBusSubscriber(modid = SA_ID)
public final class SaPetrifySyncEvents {
	private SaPetrifySyncEvents() {
	}

	@SubscribeEvent
	public static void onStartTracking(PlayerEvent.StartTracking event) {
		if (!(event.getEntity() instanceof ServerPlayer player)) {
			return;
		}
		if (event.getTarget() instanceof LivingEntity target) {
			SaPetrificationSync.syncTo(player, target, SaPetrificationState.getPercent(target));
		}
	}
}
