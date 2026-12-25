package ctn.stoneadventure.common.stone_heart;

import ctn.stoneadventure.network.StoneHeartSyncPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class StoneHeartData {
	public static final int MAX_LEVEL = 3;
	private static final float[] MAX_BY_LEVEL = {8.0F, 10.0F, 12.0F, 12.0F};

	private static final String KEY_HEART = "stone_heart";
	private static final String KEY_MAX = "stone_heart_max";
	private static final String KEY_LEVEL = "stone_heart_level";
	private static final String KEY_LAST_DAMAGE = "stone_heart_last_damage";

	private StoneHeartData() {
	}

	private static CompoundTag getModData(Player player) {
		CompoundTag data = player.getPersistentData();
		if (!data.contains(SA_ID)) {
			data.put(SA_ID, new CompoundTag());
		}

		return data.getCompound(SA_ID);
	}

	public static int getLevel(Player player) {
		CompoundTag data = getModData(player);
		if (data.contains(KEY_LEVEL)) {
			return Math.max(-1, Math.min(MAX_LEVEL, data.getInt(KEY_LEVEL)));
		}

		int migrated = migrateLevel(data.getFloat(KEY_MAX));
		data.putInt(KEY_LEVEL, migrated);
		if (migrated >= 0) {
			float max = MAX_BY_LEVEL[migrated];
			data.putFloat(KEY_MAX, max);
			data.putFloat(KEY_HEART, Math.min(data.getFloat(KEY_HEART), max));
		}
		return migrated;
	}

	public static float get(Player player) {
		return Math.min(getMax(player), Math.max(0.0F, getModData(player).getFloat(KEY_HEART)));
	}

	public static float getMax(Player player) {
		int level = getLevel(player);
		return level < 0 ? 0.0F : MAX_BY_LEVEL[level];
	}

	public static void set(Player player, float value) {
		float max = getMax(player);
		float v = Math.min(max, Math.max(0.0F, value));
		getModData(player).putFloat(KEY_HEART, v);
		sync(player);
	}

	public static boolean raiseTo(Player player, int targetLevel) {
		int currentLevel = getLevel(player);
		if (targetLevel < 0 || targetLevel > MAX_LEVEL || currentLevel >= targetLevel) {
			return false;
		}
		return applyLevel(player, targetLevel);
	}

	private static boolean applyLevel(Player player, int targetLevel) {
		float oldMax = getMax(player);
		float newMax = MAX_BY_LEVEL[targetLevel];
		float current = get(player);
		float nextCurrent = newMax > oldMax
			? Math.min(newMax, current + (newMax - oldMax))
			: Math.min(current, newMax);

		CompoundTag data = getModData(player);
		data.putInt(KEY_LEVEL, targetLevel);
		data.putFloat(KEY_MAX, newMax);
		data.putFloat(KEY_HEART, nextCurrent);
		if (targetLevel == MAX_LEVEL) {
			data.putLong(KEY_LAST_DAMAGE, player.level().getGameTime());
		}
		sync(player);
		return true;
	}

	public static void markDamaged(Player player) {
		getModData(player).putLong(KEY_LAST_DAMAGE, player.level().getGameTime());
	}

	public static long getLastDamage(Player player) {
		CompoundTag data = getModData(player);
		return data.contains(KEY_LAST_DAMAGE) ? data.getLong(KEY_LAST_DAMAGE) : -1L;
	}

	public static void setLastDamage(Player player, long gameTime) {
		getModData(player).putLong(KEY_LAST_DAMAGE, gameTime);
	}

	private static int migrateLevel(float oldMax) {
		if (oldMax <= 0.0F) {
			return -1;
		}
		if (oldMax <= 8.0F) {
			return 0;
		}
		if (oldMax <= 16.0F) {
			return 1;
		}
		if (oldMax <= 24.0F) {
			return 2;
		}
		return 3;
	}

	private static void sync(Player player) {
		if (player instanceof ServerPlayer sp) {
			PacketDistributor.sendToPlayer(
				sp,
				new StoneHeartSyncPayload(get(sp), getMax(sp)),
				new CustomPacketPayload[0]
			);
		}
	}
}
