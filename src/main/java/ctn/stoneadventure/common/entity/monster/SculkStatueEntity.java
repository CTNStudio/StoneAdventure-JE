package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SculkStatueEntity extends Monster {
	private int summonTimer = 0;
	private boolean isActive = false;
	private int difficultyLevel = 1;

	public SculkStatueEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		setPersistenceRequired();
	}

	public static Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 20.0)
			.add(Attributes.MOVEMENT_SPEED, 0.0)
			.add(Attributes.ATTACK_DAMAGE, 0.0)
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
		getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0 * healthMul);
		setHealth((float)(20.0 * healthMul));
		return data;
	}

	private double getActivationRange() {
		return switch (this.difficultyLevel) {
			case 0 -> 12.0;
			case 2 -> 20.0;
			default -> 16.0;
		};
	}

	private double getDeactivationRange() {
		return switch (this.difficultyLevel) {
			case 0 -> 14.0;
			case 2 -> 22.0;
			default -> 18.0;
		};
	}

	private int getSummonInterval() {
		return switch (this.difficultyLevel) {
			case 0 -> 300;
			case 2 -> 160;
			default -> 200;
		};
	}

	private int getSummonCount() {
		return switch (this.difficultyLevel) {
			case 0 -> 1;
			case 2 -> 2;
			default -> 2;
		};
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, true));
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public void push(double x, double y, double z) {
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
	public void tick() {
		super.tick();
		if (!level().isClientSide) {
			if (level() instanceof ServerLevel serverLevel) {
				double activationRange = getActivationRange();
				double deactivationRange = getDeactivationRange();
				boolean hasTarget = false;

				for (Player player : serverLevel.getEntitiesOfClass(Player.class, getBoundingBox().inflate(activationRange))) {
					if (!player.isCreative() && !player.isSpectator() && player.hasLineOfSight(this)) {
						hasTarget = true;
						break;
					}
				}

				if (this.isActive && !hasTarget) {
					AABB outOfRange = getBoundingBox().inflate(deactivationRange);
					boolean stillNear = !serverLevel.getEntitiesOfClass(Player.class, outOfRange).isEmpty();
					if (!stillNear) {
						this.isActive = false;
						this.summonTimer = 0;
					}
				} else if (!this.isActive && hasTarget) {
					this.isActive = true;
					this.summonTimer = 0;
				}

				if (this.isActive) {
					this.summonTimer++;
					if (this.summonTimer >= getSummonInterval()) {
						this.summonTimer = 0;

						for (int i = 0; i < 4; i++) {
							serverLevel.sendParticles(
								ParticleTypes.FLAME,
								getX() + (this.random.nextDouble() - 0.5),
								getY() + this.random.nextDouble() * 1.9,
								getZ() + (this.random.nextDouble() - 0.5),
								2,
								0.1,
								0.1,
								0.1,
								0.05
							);
						}

						int count = getSummonCount();

						for (int i = 0; i < count; i++) {
							StonePuppetEntity puppet = (StonePuppetEntity)SaEntityTypes.STONE_PUPPET.get().create(serverLevel);
							if (puppet != null) {
								double dx = (this.random.nextDouble() - 0.5) * 1.5;
								double dz = (this.random.nextDouble() - 0.5) * 1.5;
								puppet.moveTo(getX() + dx, getY(), getZ() + dz, getYRot(), 0.0F);
								serverLevel.addFreshEntity(puppet);
							}
						}
					}
				}
			}
		}
	}

	@Override
	public void setYHeadRot(float rotation) {
	}

	@Override
	public void setYBodyRot(float rotation) {
	}

	public static boolean checkSculkStatueSpawnRules(
		EntityType<SculkStatueEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
	) {
		if (pos.getY() >= 0) {
			return false;
		}

		Difficulty diff = level.getDifficulty();

		int maxLight = switch (diff) {
			case EASY -> 5;
			case NORMAL -> 7;
			case HARD -> 9;
			default -> 7;
		};
		return level.getRawBrightness(pos, 0) <= maxLight && checkMobSpawnRules(type, level, spawnType, pos, random);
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
}
