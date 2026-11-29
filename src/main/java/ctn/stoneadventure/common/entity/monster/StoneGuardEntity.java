package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.datagen.tag.SaEntityTypeTags;
import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StoneGuardEntity extends Zombie {
	private int mossyTimer = 0;
	private int moltenTimer = 0;
	private static final int MOSSY_CONVERSION_TIME = 300;
	private static final int MOLTEN_CONVERSION_TIME = 200;
	private int difficultyLevel = 1;

	public StoneGuardEntity(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static Builder createAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 36.0)
			.add(Attributes.ATTACK_DAMAGE, 7.0)
			.add(Attributes.MOVEMENT_SPEED, 0.2)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
	}

	/**
	 * 按世界难度折算 0-2 的难度档位；附近有 3 名以上可参战的玩家时再提升一档。
	 */
	private int getDifficultyLevel() {
		if (level() instanceof ServerLevel serverLevel) {
			Difficulty difficulty = serverLevel.getDifficulty();
			if (difficulty == Difficulty.PEACEFUL) {
				return 0;
			}

			int level = switch (difficulty) {
				case EASY -> 0;
				case NORMAL -> 1;
				case HARD -> 2;
				default -> 1;
			};

			List<Player> players = serverLevel.getEntitiesOfClass(Player.class, getBoundingBox().inflate(24.0), p -> !p.isSpectator() && !p.isCreative());
			if (players.size() >= 3 && level < 2) {
				level++;
			}

			return Math.max(0, Math.min(2, level));
		}

		return 1;
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData spawnData) {
		SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
		this.difficultyLevel = getDifficultyLevel();

		double healthMul = switch (this.difficultyLevel) {
			case 0 -> 0.6;
			case 2 -> 1.5;
			default -> 1.0;
		};

		double dmgMul = switch (this.difficultyLevel) {
			case 0 -> 0.7;
			case 2 -> 1.4;
			default -> 1.0;
		};

		double speedMul = switch (this.difficultyLevel) {
			case 0 -> 0.9;
			case 2 -> 1.1;
			default -> 1.0;
		};
		getAttribute(Attributes.MAX_HEALTH).setBaseValue(36.0 * healthMul);
		setHealth((float)(36.0 * healthMul));
		getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(7.0 * dmgMul);
		getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.2 * speedMul);
		return data;
	}

	/**
	 * 按难度档位缩放持续时间：简单难度更长，困难难度更短。
	 */
	private int scaleDuration(int baseTicks) {
		return switch (this.difficultyLevel) {
			case 0 -> (int)Math.round(baseTicks * 1.4);
			case 2 -> (int)Math.round(baseTicks * 0.75);
			default -> baseTicks;
		};
	}

	@Override
	protected boolean isSunSensitive() {
		return false;
	}

	@Override
	protected boolean convertsInWater() {
		return false;
	}

	@Override
	public boolean isBaby() {
		return false;
	}

	@Override
	public void setBaby(boolean baby) {
	}

	@Override
	public boolean canBreakDoors() {
		return true;
	}

	@Override
	public int getBaseExperienceReward() {
		return switch (this.difficultyLevel) {
			case 0 -> 20;
			case 2 -> 45;
			default -> 30;
		};
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		boolean hit = super.doHurtTarget(target);
		if (hit && target instanceof LivingEntity living) {
			int duration = switch (this.difficultyLevel) {
				case 0 -> 60;
				case 2 -> 300;
				default -> 120;
			};

			int amplifier = switch (this.difficultyLevel) {
				case 2 -> 1;
				default -> 0;
			};
			if (duration > 0) {
				living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, amplifier), this);
			}
		}

		return hit;
	}

	@Override
	public void tick() {
		super.tick();
		if (level() instanceof ServerLevel serverLevel) {
			int mossyTime = scaleDuration(300);
			int moltenTime = scaleDuration(200);
			if (isInWaterOrRain()) {
				this.mossyTimer++;
				if (this.mossyTimer >= mossyTime) {
					convertToMossy(serverLevel);
					return;
				}
			} else {
				this.mossyTimer = 0;
			}

			if (!isOnFire() && serverLevel.dimension() != Level.NETHER) {
				this.moltenTimer = 0;
			} else {
				this.moltenTimer++;
				if (this.moltenTimer >= moltenTime) {
					convertToMolten(serverLevel);
				}
			}
		}
	}

	private void convertToMossy(ServerLevel level) {
		MossyStoneGuardEntity mossy = (MossyStoneGuardEntity)SaEntityTypes.MOSSY_STONE_GUARD.get().create(level);
		if (mossy != null) {
			copyStateTo(mossy);
			level.playSound(null, getX(), getY(), getZ(), SaSoundEvents.STONE_TRANSFORM.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
			level.addFreshEntity(mossy);
			discard();
		}
	}

	private void convertToMolten(ServerLevel level) {
		MoltenStoneGuardEntity molten = (MoltenStoneGuardEntity)SaEntityTypes.MOLTEN_STONE_GUARD.get().create(level);
		if (molten != null) {
			copyStateTo(molten);
			level.playSound(null, getX(), getY(), getZ(), SaSoundEvents.STONE_TRANSFORM.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
			level.addFreshEntity(molten);
			discard();
		}
	}

	private void copyStateTo(Zombie newEntity) {
		newEntity.moveTo(getX(), getY(), getZ(), getYRot(), getXRot());
		newEntity.setYHeadRot(getYHeadRot());
		newEntity.setHealth(newEntity.getMaxHealth());
		if (hasCustomName()) {
			newEntity.setCustomName(getCustomName());
			newEntity.setCustomNameVisible(isCustomNameVisible());
		}

		newEntity.getPersistentData().merge(getPersistentData());

		for (EquipmentSlot slot : EquipmentSlot.values()) {
			ItemStack stack = getItemBySlot(slot);
			if (!stack.isEmpty()) {
				spawnAtLocation(stack);
				setItemSlot(slot, ItemStack.EMPTY);
			}
		}
	}

	public static boolean checkStoneGuardSpawnRules(
		EntityType<StoneGuardEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
	) {
		Difficulty diff = level.getDifficulty();

		int maxLight = switch (diff) {
			case EASY -> 5;
			case NORMAL -> 7;
			case HARD -> 9;
			default -> 7;
		};
		if (level.getRawBrightness(pos, 0) > maxLight) {
			return false;
		}

		return pos.getY() >= 0 && checkMobSpawnRules(type, level, spawnType, pos, random);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SaSoundEvents.STONE_HURT.get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SaSoundEvents.STONE_DEATH.get();
	}

	@Override
	protected SoundEvent getStepSound() {
		return SaSoundEvents.STONE_STEP.get();
	}

	@Override
	public boolean canAttack(LivingEntity target) {
		return !target.getType().is(SaEntityTypeTags.STONE) && super.canAttack(target);
	}
}
