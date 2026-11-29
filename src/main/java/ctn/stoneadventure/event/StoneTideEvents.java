package ctn.stoneadventure.event;

import ctn.stoneadventure.common.entity.monster.AncientStoneTotemEntity;
import ctn.stoneadventure.common.world.StoneTideManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player.BedSleepingProblem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@EventBusSubscriber(
	modid = SA_ID
)
public class StoneTideEvents {
	/** 每 20 tick 推进一次石潮，只跑有玩家在的维度。 */
	@SubscribeEvent
	public static void onServerTick(Post event) {
		if (event.getServer().getTickCount() % 20 == 0) {
			for (ServerLevel level : event.getServer().getAllLevels()) {
				if (!level.players().isEmpty()) {
					StoneTideManager.tick(level);
				}
			}
		}
	}

	/** 古代石图腾死亡时把石潮标记为已击破。 */
	@SubscribeEvent
	public static void onLivingDeath(LivingDeathEvent event) {
		if (!(event.getEntity() instanceof AncientStoneTotemEntity)) {
			return;
		}
		if (event.getEntity().level() instanceof ServerLevel level) {
			StoneTideManager.markTotemDefeated(level);
		}
	}

	/** 石潮期间禁止入睡，并给出提示。 */
	@SubscribeEvent
	public static void onCanPlayerSleep(CanPlayerSleepEvent event) {
		ServerPlayer player = event.getEntity();
		if (!(player.level() instanceof ServerLevel level)) {
			return;
		}
		if (!StoneTideManager.isTideActive(level)) {
			return;
		}
		if (event.getProblem() == null) {
			event.setProblem(BedSleepingProblem.OTHER_PROBLEM);
			player.displayClientMessage(Component.translatable("stoneadventure.stone_tide.sleep_blocked"), true);
		}
	}

	/** 石潮期间已经在睡的人会被叫醒。 */
	@SubscribeEvent
	public static void onCanContinueSleeping(CanContinueSleepingEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player)) {
			return;
		}
		if (player.level() instanceof ServerLevel level && StoneTideManager.isTideActive(level)) {
			event.setContinueSleeping(false);
		}
	}
}
