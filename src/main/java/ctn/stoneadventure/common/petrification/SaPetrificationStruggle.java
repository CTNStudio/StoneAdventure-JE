package ctn.stoneadventure.common.petrification;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class SaPetrificationStruggle {
	public static final int STRUGGLE_TICKS = 100;
	private static final int STRUGGLE_COOLDOWN = 600;
	private static final float STRUGGLE_FIRST_CLEAR_CHANCE = 0.25F;

	private static final String NBT_STRUGGLE = "PetrifyStruggle";
	private static final String NBT_STRUGGLE_HELD = "PetrifyStruggleHeld";
	private static final String NBT_STRUGGLE_CD = "PetrifyStruggleCd";
	private static final String NBT_STRUGGLE_WEAKENED = "PetrifyStruggleWeakened";

	private SaPetrificationStruggle() {
	}

	public static void setHeld(ServerPlayer player, boolean holding) {
		if (player == null || player.level().isClientSide()) {
			return;
		}
		CompoundTag tag = player.getPersistentData();
		boolean allowed = holding && !player.isDeadOrDying() && SaPetrificationState.getPercent(player) >= SaPetrificationState.LEG_PERCENT;
		tag.putBoolean(NBT_STRUGGLE_HELD, allowed);
		if (!allowed) {
			tag.putInt(NBT_STRUGGLE, 0);
		}
	}

	public static boolean isGrace(LivingEntity entity) {
		if (!(entity instanceof Player player)) {
			return false;
		}
		long readyAt = player.getPersistentData().getLong(NBT_STRUGGLE_CD);
		return readyAt > 0L && readyAt + STRUGGLE_TICKS + 20 > entity.level().getGameTime();
	}

	public static void clearHold(LivingEntity entity) {
		CompoundTag tag = entity.getPersistentData();
		tag.putInt(NBT_STRUGGLE, 0);
		tag.putBoolean(NBT_STRUGGLE_HELD, false);
	}

	public static void reset(LivingEntity entity) {
		CompoundTag tag = entity.getPersistentData();
		tag.remove(NBT_STRUGGLE);
		tag.remove(NBT_STRUGGLE_HELD);
		tag.remove(NBT_STRUGGLE_CD);
		tag.remove(NBT_STRUGGLE_WEAKENED);
	}

	public static void tick(Player player) {
		if (player.level().isClientSide()) {
			return;
		}
		CompoundTag tag = player.getPersistentData();
		long gameTime = player.level().getGameTime();
		int ticks = tag.getInt(NBT_STRUGGLE);
		if (!tag.getBoolean(NBT_STRUGGLE_HELD)) {
			if (ticks != 0) {
				tag.putInt(NBT_STRUGGLE, 0);
			}
			return;
		}
		long readyAt = tag.getLong(NBT_STRUGGLE_CD);
		if (gameTime < readyAt) {
			if (player.tickCount % 20 == 0) {
				player.displayClientMessage(
					Component.translatable("message.stoneadventure.struggle_cooldown", (readyAt - gameTime) / 20), true);
			}
			return;
		}
		ticks++;
		tag.putInt(NBT_STRUGGLE, ticks);
		if (ticks >= STRUGGLE_TICKS) {
			tag.putInt(NBT_STRUGGLE, 0);
			tag.putBoolean(NBT_STRUGGLE_HELD, false);
			tag.putLong(NBT_STRUGGLE_CD, gameTime + STRUGGLE_COOLDOWN);
			int current = SaPetrificationState.getPercent(player);
			int result = Math.max(0, current - 50);
			boolean weakened = tag.getBoolean(NBT_STRUGGLE_WEAKENED);
			boolean cleared = result <= 0 || weakened;
			if (!cleared && current >= SaPetrificationState.FULL_PERCENT
				&& player.getRandom().nextFloat() < STRUGGLE_FIRST_CLEAR_CHANCE) {
				cleared = true;
			}
			if (cleared) {
				SaPetrificationState.clearPetrification(player);
				player.displayClientMessage(Component.translatable("message.stoneadventure.struggle_break"), false);
			} else {
				SaPetrificationState.setPercent(player, result);
				tag.putBoolean(NBT_STRUGGLE_WEAKENED, true);
				player.displayClientMessage(Component.translatable("message.stoneadventure.struggle_half", result), false);
			}
			player.level().playSound(null, player.blockPosition(), SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 1.0F, 0.8F);
		} else if (ticks % 10 == 1) {
			player.displayClientMessage(
				Component.translatable("message.stoneadventure.struggle_progress", ticks * 100 / STRUGGLE_TICKS), true);
		}
	}
}