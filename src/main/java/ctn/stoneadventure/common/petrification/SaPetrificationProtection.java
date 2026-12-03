package ctn.stoneadventure.common.petrification;

import ctn.stoneadventure.common.component.ForgeData;
import ctn.stoneadventure.datagen.SaTags;
import ctn.stoneadventure.event.SaPetrificationEvents;
import ctn.stoneadventure.init.SaDataComponents;
import ctn.stoneadventure.init.SaMobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 石化保护：石头生物、不石图腾、不石药水/不石珠。 */
public final class SaPetrificationProtection {
	/** 石化值超过这个百分比后，不石只能暂停增长 */
	public static final int UNPETRIFIED_FULL_LIMIT = 50;

	private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{
		EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
	};

	/** NONE 无保护；PAUSE 只能暂停增长；FULL 完全免疫并清空石化 */
	public enum Protection {
		NONE, PAUSE, FULL
	}

	private SaPetrificationProtection() {
	}

	/** 石头生物（stone_guard / stone_shooter / 各种变体、石像、石偶等）永远不会被石化 */
	public static boolean isImmuneToPetrification(LivingEntity entity) {
		return entity.getType().is(SaTags.ScEntityTypes.PETRIFICATION_IMMUNE);
	}

	public static boolean hasTotemWard(LivingEntity entity) {
		return entity instanceof Player player && player.hasEffect(SaMobEffects.TOTEM_WARD);
	}

	public static boolean hasUnpetrifiedEffect(Player player) {
		return player.hasEffect(SaMobEffects.UNPETRIFIED);
	}

	public static boolean hasUnpetrifiedBead(Player player) {
		for (EquipmentSlot slot : ARMOR_SLOTS) {
			ItemStack stack = player.getItemBySlot(slot);
			if (stack.isEmpty()) {
				continue;
			}
			ForgeData data = stack.get(SaDataComponents.FORGE_DATA.get());
			if (data != null && data.getLevel("unpetrified") > 0) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 不石图腾永远完全免疫；不石药水与不石珠只在石化值 ≤50% 时清空，
	 * 超过 50% 后只能暂停增长，不能像图腾一样直接免疫。
	 */
	public static Protection protectionOf(LivingEntity entity) {
		if (isImmuneToPetrification(entity)) {
			return Protection.FULL;
		}
		if (!(entity instanceof Player player)) {
			return Protection.NONE;
		}
		if (hasTotemWard(player)) {
			return Protection.FULL;
		}
		if (!hasUnpetrifiedEffect(player) && !hasUnpetrifiedBead(player)) {
			return Protection.NONE;
		}
		return SaPetrificationEvents.getPercent(player) <= UNPETRIFIED_FULL_LIMIT ? Protection.FULL : Protection.PAUSE;
	}

	public static boolean isProtected(LivingEntity entity) {
		return protectionOf(entity) != Protection.NONE;
	}
}
