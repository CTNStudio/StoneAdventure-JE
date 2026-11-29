package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

public class AncientStoneTotemEntity extends Monster {
	//region 字段与构造
	public static final int PHASE_NORMAL = 0;
	public static final int PHASE_CONQUEST = 1;
	public static final int PHASE_WAR = 2;
	public static final int PHASE_FAMINE = 3;
	public static final int PHASE_DEATH = 4;
	private int phase = 0;
	private int phaseTimer = 0;
	private boolean isTransforming = false;
	private int transformTimer = 0;
	private int warAoeTimer = 0;
	private int warAoeCooldown = 0;
	private int difficultyLevel = 1;
	private boolean isRising = false;
	private static final DustParticleOptions RED_DUST = new DustParticleOptions(new Vector3f(0.4F, 0.3F, 0.35F), 1.0F);
	private final ServerBossEvent bossEvent = (ServerBossEvent)new ServerBossEvent(getDisplayName(), BossBarColor.WHITE, BossBarOverlay.PROGRESS)
		.setDarkenScreen(true);

	public void setRising(boolean rising) {
		this.isRising = rising;
	}

	public boolean isRising() {
		return this.isRising;
	}

	public AncientStoneTotemEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		setPersistenceRequired();
		this.xpReward = 2000;
	}

	//endregion

	//region 属性与难度
	public static Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 300.0)
			.add(Attributes.ATTACK_DAMAGE, 6.0)
			.add(Attributes.MOVEMENT_SPEED, 0.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
			.add(Attributes.FOLLOW_RANGE, 35.0);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public int getBaseExperienceReward() {
		return 2000;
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

		double dmgMul = switch (this.difficultyLevel) {
			case 0 -> 0.6;
			case 2 -> 1.5;
			default -> 1.0;
		};
		getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(6.0 * dmgMul);
		return data;
	}

	/**
	 * 按难度档位缩放持续时间：简单难度更长，困难难度更短。
	 */
	private int scaleDuration(int baseTicks) {
		return switch (this.difficultyLevel) {
			case 0 -> (int)Math.round(baseTicks * 1.4);
			case 2 -> (int)Math.round(baseTicks * 0.8);
			default -> baseTicks;
		};
	}

	private int getMaxMinions() {
		return switch (this.difficultyLevel) {
			case 0 -> 2;
			case 2 -> 4;
			default -> 3;
		};
	}

	private int scaleMinionCount(int base) {
		int c = switch (this.difficultyLevel) {
			case 0 -> Math.max(1, base - 1);
			case 2 -> base;
			default -> base;
		};
		return Math.max(1, c);
	}

	private int scaleInterval(int baseTicks) {
		return switch (this.difficultyLevel) {
			case 0 -> (int)Math.round(baseTicks * 1.3);
			case 2 -> (int)Math.round(baseTicks * 0.85);
			default -> baseTicks;
		};
	}

	//endregion

	//region 阶段与刻逻辑
	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossEvent.removePlayer(player);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.bossEvent.setProgress(getHealth() / getMaxHealth());
	}

	@Override
	public void tick() {
		if (this.isRising) {
			baseTick();
		} else {
			super.tick();
			if (level() instanceof ServerLevel serverLevel) {
				this.difficultyLevel = getDifficultyLevel();
				if (!this.isTransforming && this.tickCount % 20 == 0 && getHealth() < getMaxHealth() && getHealth() >= 50.0F) {
					float heal = switch (this.difficultyLevel) {
						case 0 -> 0.5F;
						case 2 -> 1.5F;
						default -> 1.0F;
					};
					setHealth(Math.min(getMaxHealth(), getHealth() + heal));
				}

				if (this.isTransforming) {
					this.transformTimer++;
					if (this.transformTimer % 5 == 0) {
						serverLevel.sendParticles(
							ParticleTypes.WITCH,
							getX() + (this.random.nextDouble() - 0.5) * 1.5,
							getY() + this.random.nextDouble() * 2.0,
							getZ() + (this.random.nextDouble() - 0.5) * 1.5,
							5,
							0.1,
							0.1,
							0.1,
							0.05
						);
					}

					if (getHealth() < getMaxHealth()) {
						setHealth(Math.min(getMaxHealth(), getHealth() + 20.0F));
					}

					int transformDuration = scaleDuration(70);
					if (this.transformTimer >= transformDuration) {
						this.isTransforming = false;
						this.transformTimer = 0;
					}
				} else {
					if (this.phase == 0) {
						this.phaseTimer++;
						if (this.phaseTimer % scaleInterval(160) == 0) {
							spawnMinion(serverLevel, SaEntityTypes.STONE_PUPPET.get(), scaleMinionCount(1));
						}

						if (this.phaseTimer % scaleInterval(80) == 0) {
							knockbackRoar(2.0F);
						}
					} else {
						this.phaseTimer++;
						int rotateDuration = scaleDuration(400);
						if (this.phaseTimer >= rotateDuration) {
							this.phaseTimer = 0;
							int nextPhase = this.phase + 1;
							if (nextPhase > 4) {
								nextPhase = 1;
							}

							triggerTransformation(serverLevel, nextPhase);
							return;
						}

						switch (this.phase) {
							case 1 -> {
								if (this.phaseTimer % scaleInterval(160) == 0) {
									spawnMinion(serverLevel, SaEntityTypes.MOSSY_STONE_GUARD.get(), scaleMinionCount(2));
								}

								if (this.phaseTimer % scaleInterval(100) == 0) {
									castEvokerFangs(serverLevel);
								}
							}
							case 2 -> {
								if (this.phaseTimer % scaleInterval(200) == 0) {
									spawnMinion(serverLevel, SaEntityTypes.MOLTEN_STONE_PUPPET.get(), scaleMinionCount(2));
								}

								if (this.phaseTimer % scaleInterval(40) == 0) {
									shootSmallFireball(serverLevel);
								}

								if (this.phaseTimer % scaleInterval(80) == 0) {
									knockbackRoar(5.0F);
								}

								if (this.phaseTimer % scaleInterval(240) == 0) {
									this.warAoeTimer = scaleDuration(60);
									this.warAoeCooldown = 0;
									level().playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_ROAR, getSoundSource(), 1.0F, 1.0F);
								}
							}
							case 3 -> {
								if (this.phaseTimer % scaleInterval(140) == 0) {
									applyBlindness(serverLevel);
								}

								if (this.phaseTimer % scaleInterval(180) == 0) {
									spawnMinion(serverLevel, SaEntityTypes.SANDSTONE_GUARD.get(), scaleMinionCount(2));
								}
							}
							case 4 -> {
								if (this.phaseTimer % scaleInterval(120) == 0) {
									shootDragonFireball(serverLevel);
								}

								if (this.phaseTimer % scaleInterval(200) == 0) {
									spawnMinion(serverLevel, SaEntityTypes.STONE_PUPPET.get(), scaleMinionCount(2));
								}
							}
						}

						if (this.phase == 2 && this.warAoeTimer > 0) {
							this.warAoeTimer--;
							this.warAoeCooldown--;
							if (this.warAoeCooldown <= 0) {
								this.warAoeCooldown = switch (this.difficultyLevel) {
									case 0 -> 16;
									case 2 -> 7;
									default -> 10;
								};

								float aoeDamage = switch (this.difficultyLevel) {
									case 0 -> 1.0F;
									case 2 -> 3.5F;
									default -> 2.0F;
								};

								double aoeRange = switch (this.difficultyLevel) {
									case 0 -> 6.0;
									case 2 -> 10.0;
									default -> 8.0;
								};

								for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(aoeRange))) {
									if (!player.isCreative() && !player.isSpectator()) {
										player.hurt(damageSources().mobAttack(this), aoeDamage);
									}
								}
							}
						}

						if (this.tickCount % scaleInterval(60) == 0) {
							randomTeleport(serverLevel);
						}
					}
				}
			}
		}
	}

	//endregion

	//region 技能与受击
	/**
	 * 切换阶段：首次进入一阶段时抬高生命上限，后续阶段只回血。
	 */
	private void triggerTransformation(ServerLevel level, int nextPhase) {
		this.isTransforming = true;
		this.transformTimer = 0;
		this.phaseTimer = 0;
		if (this.phase == 0 && nextPhase == 1) {
			double healthBoost = switch (this.difficultyLevel) {
				case 0 -> 60.0;
				case 2 -> 150.0;
				default -> 100.0;
			};
			double newMaxHealth = getMaxHealth() + healthBoost;
			getAttribute(Attributes.MAX_HEALTH).setBaseValue(newMaxHealth);
			setHealth((float)newMaxHealth);
		} else {
			float healAmount = switch (this.difficultyLevel) {
				case 0 -> 30.0F;
				case 2 -> 50.0F;
				default -> 40.0F;
			};
			setHealth(Math.min(getMaxHealth(), getHealth() + healAmount));
		}

		this.phase = nextPhase;
		updateBossName();
		level.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_CAST_SPELL, getSoundSource(), 1.0F, 1.0F);
		level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1.0, getZ(), 1, 0.0, 0.0, 0.0, 0.0);
		int resistDuration = scaleDuration(70);
		addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, resistDuration, 5, false, false));
		castEvokerFangs(level);
	}

	private void updateBossName() {
		String name = switch (this.phase) {
			case 0 -> "§8石之图腾§r";
			case 1 -> "§8石之图腾-棘沼§r";
			case 2 -> "§8石之图腾-战狂§r";
			case 3 -> "§8石之图腾-荒芜§r";
			case 4 -> "§8石之图腾-终末§r";
			default -> "§8石之图腾§r";
		};
		this.bossEvent.setName(Component.literal(name));
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (level() instanceof ServerLevel serverLevel) {
			for (Monster minion : serverLevel.getEntitiesOfClass(Monster.class, getBoundingBox().inflate(32.0))) {
				if (minion != this
					&& minion.getType() != SaEntityTypes.ANCIENT_STONE_TOTEM.get()
					&& (
						minion.getType() == SaEntityTypes.STONE_PUPPET.get()
							|| minion.getType() == SaEntityTypes.MOSSY_STONE_GUARD.get()
							|| minion.getType() == SaEntityTypes.MOLTEN_STONE_PUPPET.get()
							|| minion.getType() == SaEntityTypes.SANDSTONE_GUARD.get()
					)) {
					minion.discard();
				}
			}
		}
	}

	private void spawnMinion(ServerLevel level, EntityType<?> type, int count) {
		if (type != null) {
			int maxMinions = getMaxMinions();
			int currentMinions = level.getEntitiesOfClass(
					Monster.class,
					getBoundingBox().inflate(16.0),
					e -> e.getType() == SaEntityTypes.STONE_PUPPET.get()
						|| e.getType() == SaEntityTypes.MOSSY_STONE_GUARD.get()
						|| e.getType() == SaEntityTypes.SANDSTONE_GUARD.get()
						|| e.getType() == SaEntityTypes.MOLTEN_STONE_PUPPET.get()
						|| e.getType() == SaEntityTypes.STONE_GUARD.get()
						|| e.getType() == SaEntityTypes.STONE_SHOOTER.get()
				)
				.size();
			if (currentMinions < maxMinions) {
				int toSpawn = Math.min(count, maxMinions - currentMinions);

				for (int i = 0; i < toSpawn; i++) {
					Vec3 pos = position().add(this.random.nextDouble() * 4.0 - 2.0, 0.0, this.random.nextDouble() * 4.0 - 2.0);
					AABB aabb = type.getDimensions().makeBoundingBox(pos.x, pos.y, pos.z);
					if (level.noCollision(aabb)) {
						Entity entity = type.create(level);
						if (entity != null) {
							entity.moveTo(pos.x, pos.y, pos.z, getYRot(), 0.0F);
							entity.getPersistentData().putUUID("TotemOwner", getUUID());
							level.addFreshEntity(entity);
						}
					}
				}
			}
		}
	}

	private void randomTeleport(ServerLevel level) {
		int range = switch (this.phase) {
			case 1 -> 6;
			case 2 -> 8;
			case 3 -> 4;
			case 4 -> 15;
			default -> 4;
		};

		range = switch (this.difficultyLevel) {
			case 0 -> Math.max(2, (int)(range * 0.7));
			case 2 -> (int)(range * 1.3);
			default -> range;
		};

		for (int i = 0; i < 10; i++) {
			double dx = getX() + (this.random.nextDouble() - 0.5) * range * 2.0;
			double dy = getY() + (this.random.nextDouble() - 0.5) * 4.0;
			double dz = getZ() + (this.random.nextDouble() - 0.5) * range * 2.0;
			BlockPos pos = BlockPos.containing(dx, dy, dz);
			if (level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above())) {
				teleportTo(dx, dy, dz);
				level.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDERMAN_TELEPORT, getSoundSource(), 1.0F, 1.0F);
				break;
			}
		}
	}

	private void knockbackRoar(float range) {
		double knockback = switch (this.difficultyLevel) {
			case 0 -> 1.0;
			case 2 -> 2.2;
			default -> 1.5;
		};

		double vertical = switch (this.difficultyLevel) {
			case 0 -> 0.3;
			case 2 -> 0.7;
			default -> 0.5;
		};

		float actualRange = switch (this.difficultyLevel) {
			case 0 -> range * 0.7F;
			case 2 -> range * 1.3F;
			default -> range;
		};

		for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(actualRange))) {
			if (!player.isCreative() && !player.isSpectator()) {
				Vec3 push = player.position().subtract(position()).normalize().scale(knockback);
				player.setDeltaMovement(player.getDeltaMovement().add(push.x, vertical, push.z));
				player.hurtMarked = true;
			}
		}

		if (level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(
				ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 0.5, getZ(), 3, actualRange * 0.3, 0.2, actualRange * 0.3, 0.1
			);
			serverLevel.sendParticles(RED_DUST, getX(), getY() + 1.0, getZ(), 50, actualRange * 0.5, 0.5, actualRange * 0.5, 0.1);
		}

		level().playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, getSoundSource(), 1.0F, 1.0F);
	}

	private void applyBlindness(ServerLevel level) {
		int duration = switch (this.difficultyLevel) {
			case 0 -> 60;
			case 2 -> 160;
			default -> 100;
		};

		double radius = switch (this.difficultyLevel) {
			case 0 -> 8.0;
			case 2 -> 16.0;
			default -> 12.0;
		};

		for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(radius))) {
			player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, duration, 0), this);
		}
	}

	private void shootSmallFireball(ServerLevel level) {
		LivingEntity target = getTarget();
		if (target != null) {
			Vec3 vec3 = target.position().add(0.0, target.getEyeHeight() / 2.0, 0.0);
			Vec3 dir = vec3.subtract(getEyePosition()).normalize();
			SmallFireball fireball = new SmallFireball(level, getX(), getY() + 1.5, getZ(), dir);
			fireball.setOwner(this);
			level.addFreshEntity(fireball);
		}
	}

	private void shootDragonFireball(ServerLevel level) {
		LivingEntity target = getTarget();
		if (target != null) {
			Vec3 vec3 = target.position().add(0.0, target.getEyeHeight() / 2.0, 0.0);
			Vec3 dir = vec3.subtract(getEyePosition()).normalize();
			DragonFireball fireball = new DragonFireball(level, this, dir);
			level.addFreshEntity(fireball);
		}
	}

	private void castEvokerFangs(ServerLevel level) {
		LivingEntity target = getTarget();
		if (target != null) {
			int fangCount = switch (this.difficultyLevel) {
				case 0 -> 3;
				case 2 -> 8;
				default -> 5;
			};

			double ringRadius = switch (this.difficultyLevel) {
				case 0 -> 1.0;
				case 2 -> 2.2;
				default -> 1.5;
			};

			for (int i = 0; i < fangCount; i++) {
				double angle = Math.toRadians(i * (360.0 / fangCount) + this.random.nextDouble() * 20.0);
				double x = target.getX() + Math.cos(angle) * ringRadius;
				double z = target.getZ() + Math.sin(angle) * ringRadius;
				EvokerFangs fangs = new EvokerFangs(level, x, target.getY(), z, target.getYRot(), 0, this);
				level.addFreshEntity(fangs);
				level.sendParticles(RED_DUST, x, target.getY() + 0.5, z, 10, 0.2, 0.2, 0.2, 0.05);
			}

			level.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_PREPARE_ATTACK, getSoundSource(), 1.0F, 1.0F);
		}
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		boolean hit = super.doHurtTarget(target);
		if (hit && target instanceof LivingEntity living) {
			switch (this.phase) {
				case 0 -> living.addEffect(new MobEffectInstance(MobEffects.POISON, scaleDuration(100), 0), this);
				case 1 -> living.addEffect(new MobEffectInstance(MobEffects.POISON, scaleDuration(80), 0), this);
				case 2 -> living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, scaleDuration(160), 0), this);
				case 3 -> living.addEffect(new MobEffectInstance(MobEffects.HUNGER, scaleDuration(160), 0), this);
				case 4 -> living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, scaleDuration(160), 0), this);
			}
		}

		return hit;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (level().isClientSide() || this.isTransforming) {
			return false;
		}

		if (this.phase == 0) {
			if (!(source.getEntity() instanceof Player player)) {
				return false;
			}

			if (!player.getMainHandItem().is(ItemTags.PICKAXES)) {
				return false;
			}
		}

		if (this.phase == 0) {
			if (this.difficultyLevel == 0) {
				if (getHealth() - amount <= 0.0F) {
					if (level() instanceof ServerLevel serverLevel) {
						triggerTransformation(serverLevel, 1);
					}

					return false;
				}
			} else {
				float currentHealth = getHealth();
				if (currentHealth - amount < 20.0F || currentHealth < 20.0F) {
					setHealth(20.0F);
					if (level() instanceof ServerLevel serverLevel) {
						triggerTransformation(serverLevel, 1);
					}

					return false;
				}
			}
		}

		return super.hurt(source, amount);
	}

	//endregion

	//region 音效与存档
	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.STONE_HIT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.STONE_BREAK;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("Phase", this.phase);
		tag.putInt("PhaseTimer", this.phaseTimer);
		tag.putBoolean("IsTransforming", this.isTransforming);
		tag.putInt("DifficultyLevel", this.difficultyLevel);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		if (tag.contains("Phase")) {
			this.phase = tag.getInt("Phase");
		}

		if (tag.contains("PhaseTimer")) {
			this.phaseTimer = tag.getInt("PhaseTimer");
		}

		if (tag.contains("IsTransforming")) {
			this.isTransforming = tag.getBoolean("IsTransforming");
		}

		if (tag.contains("DifficultyLevel")) {
			this.difficultyLevel = tag.getInt("DifficultyLevel");
		}

		super.readAdditionalSaveData(tag);
		updateBossName();
	}

	//endregion
}
