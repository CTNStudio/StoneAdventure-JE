package ctn.stoneadventure.common.stone_heart;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 3 级石心：连续 5 秒未受伤后，每秒恢复 1 点。 */
@EventBusSubscriber(modid = SA_ID)
public class StoneHeartRegenHandler {
	private static final int REGEN_DELAY_TICKS = 100;
	private static final int REGEN_INTERVAL_TICKS = 20;
	private static final float REGEN_AMOUNT = 1.0F;

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || player.isDeadOrDying()) {
			return;
		}
		if (StoneHeartData.getLevel(player) < StoneHeartData.MAX_LEVEL) {
			return;
		}

		float max = StoneHeartData.getMax(player);
		float current = StoneHeartData.get(player);
		if (max <= 0.0F || current >= max) {
			return;
		}

		long now = player.level().getGameTime();
		long lastDamage = StoneHeartData.getLastDamage(player);
		if (lastDamage < 0L) {
			StoneHeartData.setLastDamage(player, now);
			return;
		}
		if (now - lastDamage < REGEN_DELAY_TICKS) {
			return;
		}
		if (player.tickCount % REGEN_INTERVAL_TICKS != 0) {
			return;
		}

		StoneHeartData.set(player, Math.min(max, current + REGEN_AMOUNT));
	}
}
