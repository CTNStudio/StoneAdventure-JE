package ctn.stoneadventure.common.petrification;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 完全石化满 3-7 分钟后，每 3 秒扣 1 点血，直到被救、被杀或死亡清空。 */
public final class SaPetrificationDoom {
	/** 完全石化后开始缓慢扣血的世界时间点（3-7 分钟随机） */
	private static final String NBT_DOOM_AT = "PetrifyDoomAt";
	private static final int DOOM_MIN_TICKS = 20 * 60 * 3;
	private static final int DOOM_MAX_TICKS = 20 * 60 * 7;
	private static final int DOOM_BITE_INTERVAL = 60;

	private SaPetrificationDoom() {
	}

	public static void tick(Player player) {
		if (player.isCreative() || player.isSpectator()) {
			return;
		}
		CompoundTag tag = player.getPersistentData();
		long gameTime = player.level().getGameTime();
		if (!tag.contains(NBT_DOOM_AT)) {
			int delay = DOOM_MIN_TICKS + player.getRandom().nextInt(DOOM_MAX_TICKS - DOOM_MIN_TICKS + 1);
			tag.putLong(NBT_DOOM_AT, gameTime + delay);
			return;
		}
		long since = gameTime - tag.getLong(NBT_DOOM_AT);
		if (since >= 0 && since % DOOM_BITE_INTERVAL == 0) {
			player.hurt(player.damageSources().magic(), 1.0F);
		}
	}

	public static void clear(LivingEntity entity) {
		entity.getPersistentData().remove(NBT_DOOM_AT);
	}
}