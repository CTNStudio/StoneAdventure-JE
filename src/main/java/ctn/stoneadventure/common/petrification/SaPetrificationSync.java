package ctn.stoneadventure.common.petrification;

import ctn.stoneadventure.network.SaPetrifySyncPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

public final class SaPetrificationSync {
	private static final Map<LivingEntity, Integer> LAST_SENT = Collections.synchronizedMap(new WeakHashMap<>());

	private SaPetrificationSync() {
	}

	public static void sync(LivingEntity entity, int percent) {
		if (entity.level().isClientSide()) {
			return;
		}
		int value = Math.max(0, Math.min(100, percent));
		Integer last = LAST_SENT.get(entity);
		if (last != null && last == value) {
			return;
		}
		LAST_SENT.put(entity, value);
		PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, new SaPetrifySyncPayload(entity.getId(), value));
	}

	public static void syncNow(LivingEntity entity, int percent) {
		if (entity.level().isClientSide()) {
			return;
		}
		int value = Math.max(0, Math.min(100, percent));
		LAST_SENT.put(entity, value);
		PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, new SaPetrifySyncPayload(entity.getId(), value));
	}

	public static void syncTo(ServerPlayer player, LivingEntity target, int percent) {
		if (percent > 0) {
			PacketDistributor.sendToPlayer(player, new SaPetrifySyncPayload(target.getId(), percent));
		}
	}
}
