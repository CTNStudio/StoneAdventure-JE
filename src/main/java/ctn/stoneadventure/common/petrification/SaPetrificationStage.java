package ctn.stoneadventure.common.petrification;

import ctn.stoneadventure.init.SaMobEffects;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

import static ctn.stoneadventure.StoneAdventure.path;

public final class SaPetrificationStage {
	private static final ResourceLocation SPEED_ID = path("petrified_speed");
	private static final ResourceLocation ATK_SPEED_ID = path("petrified_atk_speed");
	private static final ResourceLocation MINING_SPEED_ID = path("petrified_mining_speed");
	private static final String NBT_FROZE_AI = "PetrifyFrozeAi";

	private SaPetrificationStage() {
	}

	public static void applyStageModifiers(LivingEntity entity, int percent) {
		// ADD_MULTIPLIED_TOTAL 的 amount 是比例（-1.0 = -100%）
		if (percent < SaPetrificationState.HAND_PERCENT) {
			float t = percent / (float) SaPetrificationState.HAND_PERCENT;
			double slow = -(t * t);
			applyModifier(entity, Attributes.ATTACK_SPEED, ATK_SPEED_ID, slow);
			applyModifier(entity, Attributes.BLOCK_BREAK_SPEED, MINING_SPEED_ID, slow);
		} else {
			applyModifier(entity, Attributes.ATTACK_SPEED, ATK_SPEED_ID, -1.0);
			applyModifier(entity, Attributes.BLOCK_BREAK_SPEED, MINING_SPEED_ID, -1.0);
		}

		if (percent < SaPetrificationState.LEG_PERCENT) {
			float legRatio = percent / (float) SaPetrificationState.LEG_PERCENT;
			applyModifier(entity, Attributes.MOVEMENT_SPEED, SPEED_ID, -legRatio);
		} else {
			applyModifier(entity, Attributes.MOVEMENT_SPEED, SPEED_ID, -1.0);
		}
	}

	public static void refreshStage(LivingEntity entity, int percent) {
		boolean full = percent >= SaPetrificationState.FULL_PERCENT;
		MobEffectInstance instance = entity.getEffect(SaMobEffects.PETRIFICATION);
		int wantAmplifier = full ? 1 : 0;
		boolean stageChanged = instance == null || instance.getAmplifier() != wantAmplifier;
		if (stageChanged) {
			SaPetrificationState.ensureEffect(entity);
		}
		if (!full) {
			return;
		}
		if (entity instanceof Mob mob) {
			boolean frozen = mob.getPersistentData().getBoolean(NBT_FROZE_AI);
			if (stageChanged || !frozen) {
				freezeMob(mob);
			} else if (mob.tickCount % 10 == 0 && (!mob.isNoAi() || mob.getTarget() != null)) {
				freezeMob(mob);
			}
		}
		if (entity instanceof Player player) {
			if (stageChanged || player.isUsingItem()) {
				player.stopUsingItem();
			}
			if (player.containerMenu != player.inventoryMenu) {
				player.closeContainer();
			}
		}
	}

	private static void freezeMob(Mob mob) {
		mob.getPersistentData().putBoolean(NBT_FROZE_AI, true);
		mob.setNoAi(true);
		mob.getNavigation().stop();
		mob.setTarget(null);
		if (mob instanceof Creeper creeper) {
			creeper.setSwellDir(-1);
		}
		if (mob instanceof EnderMan enderman) {
			enderman.setTarget(null);
			enderman.setCarriedBlock(null);
		}
		discardOwnedProjectiles(mob);
	}

	public static void clearModifiers(LivingEntity entity) {
		removeIfPresent(entity, Attributes.MOVEMENT_SPEED, SPEED_ID);
		removeIfPresent(entity, Attributes.ATTACK_SPEED, ATK_SPEED_ID);
		removeIfPresent(entity, Attributes.BLOCK_BREAK_SPEED, MINING_SPEED_ID);
	}

	public static void thaw(LivingEntity entity) {
		if (entity instanceof Mob mob && mob.getPersistentData().getBoolean(NBT_FROZE_AI)) {
			mob.setNoAi(false);
			mob.getPersistentData().remove(NBT_FROZE_AI);
		}
	}

	private static void discardOwnedProjectiles(Mob mob) {
		for (Projectile projectile : mob.level().getEntitiesOfClass(Projectile.class, mob.getBoundingBox().inflate(48.0))) {
			if (projectile.getOwner() == mob) {
				projectile.discard();
			}
		}
	}

	private static void applyModifier(LivingEntity entity, Holder<Attribute> attr, ResourceLocation id, double amount) {
		AttributeInstance inst = entity.getAttribute(attr);
		if (inst == null) {
			return;
		}
		AttributeModifier existing = inst.getModifier(id);
		if (amount == 0.0) {
			if (existing != null) {
				inst.removeModifier(id);
			}
			return;
		}
		if (existing != null) {
			if (existing.amount() == amount && existing.operation() == Operation.ADD_MULTIPLIED_TOTAL) {
				return;
			}
			inst.removeModifier(id);
		}
		inst.addTransientModifier(new AttributeModifier(id, amount, Operation.ADD_MULTIPLIED_TOTAL));
	}

	private static void removeIfPresent(LivingEntity entity, Holder<Attribute> attr, ResourceLocation id) {
		AttributeInstance inst = entity.getAttribute(attr);
		if (inst != null) {
			inst.removeModifier(id);
		}
	}
}