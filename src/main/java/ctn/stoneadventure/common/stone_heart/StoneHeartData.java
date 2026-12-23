package ctn.stoneadventure.common.stone_heart;

import ctn.stoneadventure.network.StoneHeartSyncPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/**
 * 玩家石心数据。
 *
 * <p>石心采用 0–3 级：0 级 8 点、1 级 10 点、2 级 12 点、3 级 12 点并解锁脱战恢复。
 * 等级只取最高值，不叠加；石心物品在石头锻造台上升级，食用后把玩家石心提升到物品等级。</p>
 */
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

	/** 当前石心等级；-1 表示尚未获得石心。旧存档会按旧的石心上限迁移。 */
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

	/** 当前石心值；上限由等级决定。 */
	public static float get(Player player) {
		return Math.min(getMax(player), Math.max(0.0F, getModData(player).getFloat(KEY_HEART)));
	}

	/** 当前等级对应的石心上限。 */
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

	/** 把玩家石心提升到目标等级；目标不高于当前等级时返回 false。 */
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
			// 刚升到 3 级时重新计时，避免立刻跳出恢复。
			data.putLong(KEY_LAST_DAMAGE, player.level().getGameTime());
		}
		sync(player);
		return true;
	}

	/** 记录最近一次受伤时间；3 级石心据此判断 5 秒脱战。 */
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
