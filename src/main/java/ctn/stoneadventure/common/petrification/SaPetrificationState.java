package ctn.stoneadventure.common.petrification;

import ctn.stoneadventure.init.SaFluids;
import ctn.stoneadventure.init.SaItems;
import ctn.stoneadventure.init.SaMobEffects;
import ctn.stoneadventure.init.SaSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;

/**
 * 石化状态：进度 0-100 存在 PersistentData，20% 手、50% 腿（锁移动）、100% 全身。
 *
 * <p>负责进度读写与清除，以及石油、石化珠、药水、石心共鸣这些外部来源入口。</p>
 */
public final class SaPetrificationState {
	public static final int HAND_PERCENT = 20;
	public static final int LEG_PERCENT = 50;
	public static final int FULL_PERCENT = 100;

	private static final String NBT_PROGRESS = "PetrifyProgress";

	private SaPetrificationState() {
	}

	//region 进度读写

	/** 石化满进度：按最大生命换算，限制在 300-3000 之间。 */
	public static int maxProgressFor(LivingEntity entity) {
		float maxHealth = entity.getMaxHealth();
		return Math.max(300, Math.min(3000, (int) (maxHealth * 15.0F)));
	}

	/** 0-100，未记录时为 0。 */
	public static int getPercent(LivingEntity entity) {
		if (entity == null) {
			return 0;
		}
		CompoundTag tag = entity.getPersistentData();
		int progress = tag.contains(NBT_PROGRESS) ? tag.getInt(NBT_PROGRESS) : 0;
		int max = maxProgressFor(entity);
		if (progress <= 0 || max <= 0) {
			return 0;
		}
		return Math.min(FULL_PERCENT, (int) Math.round((float) progress / max * FULL_PERCENT));
	}

	public static int getProgress(LivingEntity entity) {
		CompoundTag tag = entity.getPersistentData();
		return tag.contains(NBT_PROGRESS) ? tag.getInt(NBT_PROGRESS) : 0;
	}

	/** 写进度并夹在 0..上限内，同时把百分比同步给客户端。 */
	public static void writeProgress(LivingEntity entity, int progress) {
		int max = maxProgressFor(entity);
		int value = Math.max(0, Math.min(max, progress));
		entity.getPersistentData().putInt(NBT_PROGRESS, value);
		SaPetrificationSync.sync(entity, Math.min(FULL_PERCENT, (int) Math.round((float) value / max * FULL_PERCENT)));
	}

	public static boolean isFullyPetrified(LivingEntity entity) {
		if (entity == null) {
			return false;
		}
		MobEffectInstance instance = entity.getEffect(SaMobEffects.PETRIFICATION);
		return getPercent(entity) >= FULL_PERCENT || (instance != null && instance.getAmplifier() == 1);
	}

	public static void setPercent(LivingEntity entity, int percent) {
		if (entity == null || entity.level().isClientSide()) {
			return;
		}
		if (percent <= 0) {
			clearPetrification(entity);
			return;
		}
		ensureEffect(entity);
		writeProgress(entity, Math.round(maxProgressFor(entity) * (Math.min(FULL_PERCENT, percent) / 100.0F)));
		int now = getPercent(entity);
		// 阶段变化必须让客户端立刻拿到新值，避免 100% 的旧缓存继续锁键盘/鼠标。
		SaPetrificationSync.syncNow(entity, now);
		SaPetrificationStage.refreshStage(entity, now);
	}

	public static void clearPetrification(LivingEntity entity) {
		if (entity == null || entity.level().isClientSide()) {
			return;
		}
		if (entity.hasEffect(SaMobEffects.PETRIFICATION)) {
			entity.removeEffect(SaMobEffects.PETRIFICATION);
		}
		if (entity.hasEffect(SaMobEffects.PETRIFYING)) {
			entity.removeEffect(SaMobEffects.PETRIFYING);
		}
		entity.getPersistentData().remove(NBT_PROGRESS);
		SaPetrificationStruggle.reset(entity);
		SaPetrificationDoom.clear(entity);
		SaPetrificationStage.clearModifiers(entity);
		SaPetrificationStage.thaw(entity);
		if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) {
			player.getAbilities().mayfly = true;
			player.onUpdateAbilities();
		}
		SaPetrificationSync.syncNow(entity, 0);
	}

	/** 维持石化效果：完全石化时等级为 1，否则为 0。 */
	public static void ensureEffect(LivingEntity entity) {
		MobEffectInstance instance = entity.getEffect(SaMobEffects.PETRIFICATION);
		int want = getPercent(entity) >= FULL_PERCENT ? 1 : 0;
		if (instance == null) {
			entity.addEffect(new MobEffectInstance(SaMobEffects.PETRIFICATION, -1, want, false, false, false));
		} else if (instance.getAmplifier() != want) {
			// addEffect 不会用低等级覆盖高等级，50% 时必须先移除再挂 0 级，否则客户端仍按完全石化锁操作。
			entity.removeEffect(SaMobEffects.PETRIFICATION);
			entity.addEffect(new MobEffectInstance(SaMobEffects.PETRIFICATION, -1, want, false, false, false));
		}
	}

	//endregion

	//region 外部来源：石油、石化珠、药水、石心

	/** 实体是否泡在石油里（脚部或视线高度任一格是石油） */
	public static boolean isInOil(LivingEntity entity) {
		return isOilAt(entity.level(), entity.blockPosition())
			|| isOilAt(entity.level(), BlockPos.containing(entity.getEyePosition()));
	}

	private static boolean isOilAt(Level level, BlockPos pos) {
		FluidState state = level.getFluidState(pos);
		return state.getType() == SaFluids.OIL.get() || state.getType() == SaFluids.FLOWING_OIL.get();
	}

	public static void onOilContact(LivingEntity entity) {
		if (entity.level().isClientSide()) {
			return;
		}
		SaPetrificationProtection.Protection protection = SaPetrificationProtection.protectionOf(entity);
		if (protection == SaPetrificationProtection.Protection.FULL) {
			if (getPercent(entity) > 0 || entity.hasEffect(SaMobEffects.PETRIFICATION)) {
				clearPetrification(entity);
			}
			return;
		}
		// 进度不清零，只补效果。
		ensureEffect(entity);
	}

	/** 石化珠：一级只给石化 buff，二级额外至少 20%，三级至少 50% */
	public static void applyBeadPetrification(LivingEntity target, int level) {
		if (level <= 0 || target.level().isClientSide()
			|| SaPetrificationProtection.protectionOf(target) != SaPetrificationProtection.Protection.NONE) {
			return;
		}
		int duration = switch (level) {
			case 2 -> 300;
			case 3 -> 400;
			default -> 200;
		};
		target.addEffect(new MobEffectInstance(SaMobEffects.PETRIFICATION, duration, 0, false, false, false));
		int floor = level >= 3 ? LEG_PERCENT : (level == 2 ? HAND_PERCENT : 0);
		if (floor > 0 && getPercent(target) < floor) {
			setPercent(target, floor);
		}
		SaPetrificationStage.refreshStage(target, getPercent(target));
	}

	/** 去石药水：瞬间清空石化值。 */
	public static void cureWithPotion(LivingEntity entity) {
		if (entity == null || entity.level().isClientSide()) {
			return;
		}
		if (getPercent(entity) <= 0 && !entity.hasEffect(SaMobEffects.PETRIFICATION)) {
			return;
		}
		clearPetrification(entity);
	}

	/** 石心共鸣：完全石化时消耗一颗石心，立刻挣脱石化。 */
	public static void rescueWithStoneHeart(ServerPlayer player) {
		if (player == null || player.level().isClientSide() || !isFullyPetrified(player)) {
			return;
		}
		if (!consumeStoneHeart(player)) {
			player.displayClientMessage(Component.translatable("message.stoneadventure.stone_heart_missing"), true);
			return;
		}
		clearPetrification(player);
		player.displayClientMessage(Component.translatable("message.stoneadventure.stone_heart_rescue"), true);
		player.level()
			.playSound(null, player.blockPosition(), SaSoundEvents.STONE_HEART_BROKEN.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
	}

	private static boolean consumeStoneHeart(Player player) {
		if (player.hasInfiniteMaterials()) {
			return true;
		}
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.is(SaItems.STONE_HEART.get())) {
				stack.shrink(1);
				return true;
			}
		}
		return false;
	}

	//endregion
}