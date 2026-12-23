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

/**
 * 石化阶段效果：按百分比施加属性减益，完全石化时冻结生物与玩家交互。
 */
public final class SaPetrificationStage {
	private static final ResourceLocation SPEED_ID = path("petrified_speed");
	private static final ResourceLocation ATK_SPEED_ID = path("petrified_atk_speed");
	private static final ResourceLocation MINING_SPEED_ID = path("petrified_mining_speed");
	private static final String NBT_FROZE_AI = "PetrifyFrozeAi";

	private SaPetrificationStage() {
	}

	/** 手部石化降攻速与挖掘速度，腿石化降移速，到阈值直接扣满。 */
	public static void applyStageModifiers(LivingEntity entity, int percent) {
		// ADD_MULTIPLIED_TOTAL 的 amount 是比例：-1.0 才是 -100%。
		if (percent < SaPetrificationState.HAND_PERCENT) {
			float t = percent / (float) SaPetrificationState.HAND_PERCENT;
			double slow = -(t * t);
			applyModifier(entity, Attributes.ATTACK_SPEED, ATK_SPEED_ID, slow);
			applyModifier(entity, Attributes.BLOCK_BREAK_SPEED, MINING_SPEED_ID, slow);
		} else {
			applyModifier(entity, Attributes.ATTACK_SPEED, ATK_SPEED_ID, -1.0);
			applyModifier(entity, Attributes.BLOCK_BREAK_SPEED, MINING_SPEED_ID, -1.0);
		}

		// 腿石化越多越慢，到 50% 锁死。
		if (percent < SaPetrificationState.LEG_PERCENT) {
			float legRatio = percent / (float) SaPetrificationState.LEG_PERCENT;
			applyModifier(entity, Attributes.MOVEMENT_SPEED, SPEED_ID, -legRatio);
		} else {
			applyModifier(entity, Attributes.MOVEMENT_SPEED, SPEED_ID, -1.0);
		}
	}

	/** 按当前进度同步一次阶段效果（buff 等级、NoAI、锁定交互）。 */
	public static void refreshStage(LivingEntity entity, int percent) {
		boolean full = percent >= SaPetrificationState.FULL_PERCENT;
		MobEffectInstance instance = entity.getEffect(SaMobEffects.PETRIFICATION);
		int wantAmplifier = full ? 1 : 0;
		// 只在效果缺失、或等级需要升降时补一次，常规 tick 里不再重复调 ensureEffect。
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
				// 进入完全石化的那一 tick 做完整冻结：停 AI、停寻路、清目标并收掉已出手的弹射物。
				freezeMob(mob);
			} else if (mob.tickCount % 10 == 0 && (!mob.isNoAi() || mob.getTarget() != null)) {
				// 兜底：NoAI 或目标被其他逻辑改回去时重新冻结，最多延迟 10 tick。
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

	/** 完全石化时的生物冻结：NoAI 会跳过整个 serverAiStep，goal/target、寻路、自定义技能全停。 */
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
		// 石化瞬间收掉已经出手的飞弹。
		discardOwnedProjectiles(mob);
	}

	/** 移除全部石化属性减益。 */
	public static void clearModifiers(LivingEntity entity) {
		removeIfPresent(entity, Attributes.MOVEMENT_SPEED, SPEED_ID);
		removeIfPresent(entity, Attributes.ATTACK_SPEED, ATK_SPEED_ID);
		removeIfPresent(entity, Attributes.BLOCK_BREAK_SPEED, MINING_SPEED_ID);
	}

	/** 解除完全石化时挂上的 NoAI 冻结。 */
	public static void thaw(LivingEntity entity) {
		if (entity instanceof Mob mob && mob.getPersistentData().getBoolean(NBT_FROZE_AI)) {
			mob.setNoAi(false);
			mob.getPersistentData().remove(NBT_FROZE_AI);
		}
	}

	/** 完全石化时清掉这只生物已经出手、还在飞的弹射物。 */
	private static void discardOwnedProjectiles(Mob mob) {
		for (Projectile projectile : mob.level().getEntitiesOfClass(Projectile.class, mob.getBoundingBox().inflate(48.0))) {
			if (projectile.getOwner() == mob) {
				projectile.discard();
			}
		}
	}

	/** 覆写某个属性的石化减速修正；数值没变时直接跳过，避免每 tick 移除重加把属性标脏、反复同步给客户端。 */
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