package ctn.stoneadventure.common.petrification;

import ctn.stoneadventure.common.component.ForgeData;
import ctn.stoneadventure.datagen.SaTags;
import ctn.stoneadventure.init.SaDataComponents;
import ctn.stoneadventure.init.SaMobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class SaPetrificationProtection {
	public static final int UNPETRIFIED_FULL_LIMIT = 50;

	private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{
		EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
	};

	public enum Protection {
		NONE, PAUSE, FULL
	}

	private SaPetrificationProtection() {
	}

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
		return SaPetrificationState.getPercent(player) <= UNPETRIFIED_FULL_LIMIT ? Protection.FULL : Protection.PAUSE;
	}

	public static boolean isProtected(LivingEntity entity) {
		return protectionOf(entity) != Protection.NONE;
	}
}
