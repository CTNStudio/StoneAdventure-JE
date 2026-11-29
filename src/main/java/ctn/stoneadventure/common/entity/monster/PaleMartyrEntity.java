package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaItems;
import ctn.stoneadventure.init.SaSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PaleMartyrEntity extends Monster {
	//region 字段与构造
	public static final int SHARD_COUNT = 7;
	private static final float PHASE_ONE_BASE_HEALTH = 10.0F;
	private static final int SONIC_COOLDOWN_TICKS = 160;
	private static final int TELEPORT_COOLDOWN_TICKS = 200;
	private static final int PINCER_INTERVAL_TICKS = 600;
	private static final int PINCER_RETRY_TICKS = 50;
	private static final int PINCER_WINDUP_TICKS = 45;
	private static final String SEAL_CLAIMED_TAG = "stoneadventure:septem_seal_claimed";
	public static final String BOUND_PLAYER_TAG = "stoneadventure:pale_martyr_bound";
	private static final String BOUND_OWNER_NBT = "BoundOwner";
	private static final EntityDataAccessor<Boolean> DATA_PHASE_TWO = SynchedEntityData.defineId(PaleMartyrEntity.class, EntityDataSerializers.BOOLEAN);
	private final ServerBossEvent bossEvent = new ServerBossEvent(
		Component.translatable("entity.stoneadventure.pale_martyr"), BossBarColor.WHITE, BossBarOverlay.PROGRESS
	);
	private boolean initialized;
	private boolean phase2;
	private boolean shardsSpawned;
	private int phaseOneStartTick;
	private Optional<UUID> boundOwner = Optional.empty();
	private int sonicCooldown;
	private int teleportCooldown;
	private int pincerCooldown = 600;
	private int pincerWindup = -1;
	@Nullable
	private Player pincerTarget;
	private final List<PaleMartyrShardEntity> pincerShards = new ArrayList<>();

	public PaleMartyrEntity(EntityType<? extends PaleMartyrEntity> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl(this, 20, true);
		setNoGravity(true);
		setPersistenceRequired();
		this.xpReward = 2000;
	}

	//endregion

	//region 绑定、属性与刻逻辑
	@Override
	protected void defineSynchedData(Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_PHASE_TWO, false);
	}

	public void bindTo(ServerPlayer player) {
		this.boundOwner = Optional.of(player.getUUID());
		setPersistenceRequired();
		player.getPersistentData().putUUID("stoneadventure:pale_martyr_bound", getUUID());
	}

	public Optional<UUID> getBoundOwner() {
		return this.boundOwner;
	}

	public boolean isPhaseTwo() {
		return (Boolean)this.entityData.get(DATA_PHASE_TWO);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 360.0)
			.add(Attributes.ARMOR, 8.0)
			.add(Attributes.ATTACK_DAMAGE, 14.0)
			.add(Attributes.MOVEMENT_SPEED, 0.28)
			.add(Attributes.FLYING_SPEED, 0.28)
			.add(Attributes.FOLLOW_RANGE, 48.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new FlyingPathNavigation(this, level);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) {
			return;
		}

		if (isDeadOrDying()) {
			this.bossEvent.setProgress(0.0F);
			return;
		}

		if (!this.initialized) {
			initializePhaseOne();
		}

		if (!this.phase2) {
			setInvisible(true);
			setInvulnerable(true);
			if (!this.shardsSpawned) {
				this.shardsSpawned = spawnShards();
				this.phaseOneStartTick = this.tickCount;
				if (!this.shardsSpawned) {
					return;
				}
			}

			if (this.pincerWindup > 0) {
				this.pincerWindup--;
				if (this.pincerWindup == 0) {
					launchPincer();
				}
			}

			float shardHealth = getShardHealth();
			if (this.tickCount - this.phaseOneStartTick > 2 && shardHealth <= 0.0F) {
				enterPhaseTwo();
			} else {
				setHealth(Math.min(10.0F + shardHealth, getMaxHealth()));
			}
		}

		tickBoundFollow();
		this.bossEvent.setProgress(getHealth() / getMaxHealth());
	}

	@Override
	public boolean isInvulnerableTo(DamageSource source) {
		return !source.is(DamageTypes.GENERIC_KILL) && super.isInvulnerableTo(source);
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (!this.phase2 && !source.is(DamageTypes.GENERIC_KILL)) {
			return false;
		}

		return super.hurt(source, amount);
	}

	@Override
	public boolean isPickable() {
		return isPhaseTwo();
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		if (!this.phase2) {
			tickPincerCooldown();
		} else {
			if (this.sonicCooldown > 0) {
				this.sonicCooldown--;
			}

			if (this.teleportCooldown > 0) {
				this.teleportCooldown--;
			}

			LivingEntity target = getTarget();
			if (target != null && target.isAlive()) {
				double distance = distanceToSqr(target);
				if (this.sonicCooldown <= 0 && distance <= 400.0 && hasLineOfSight(target)) {
					sonicAttack(target);
					this.sonicCooldown = 160;
				}

				if (this.teleportCooldown <= 0 && distance > 36.0) {
					teleportNear(target);
					this.teleportCooldown = 200;
				}
			}
		}
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		return this.phase2 && super.doHurtTarget(target);
	}

	//endregion

	//region 阶段一与针爪围杀
	private void initializePhaseOne() {
		this.initialized = true;
		this.entityData.set(DATA_PHASE_TWO, false);
		setInvulnerable(true);
		setInvisible(true);
		setNoGravity(true);
		setHealth(getMaxHealth());
		this.shardsSpawned = spawnShards();
		this.phaseOneStartTick = this.tickCount;
		setHealth(Math.min(10.0F + getShardHealth(), getMaxHealth()));
	}

	private boolean spawnShards() {
		if (level() instanceof ServerLevel server) {
			int spawnedShards = 0;

			for (int i = 0; i < 7; i++) {
				PaleMartyrShardEntity shard = (PaleMartyrShardEntity)SaEntityTypes.PALE_MARTYR_SHARD.get().create(server);
				if (shard != null) {
					double angle = (Math.PI * 2) * i / 7.0;
					double x = getX() + Math.cos(angle) * 4.0;
					double z = getZ() + Math.sin(angle) * 4.0;
					shard.moveTo(x, getY() + 1.0, z, (float)(-angle * 180.0 / Math.PI), 0.0F);
					shard.finalizeSpawn(server, server.getCurrentDifficultyAt(shard.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
					shard.setOwner(this);
					shard.setSonicShard(this.random.nextFloat() < 0.3F);
					shard.setTarget(getTarget());
					if (server.addFreshEntity(shard)) {
						spawnedShards++;
					}
				}
			}

			return spawnedShards > 0;
		}

		return false;
	}

	private float getShardHealth() {
		if (!(level() instanceof ServerLevel server)) {
			return 0.0F;
		}

		float totalShardHealth = 0.0F;

		for (PaleMartyrShardEntity shard : server.getEntitiesOfClass(
			PaleMartyrShardEntity.class, getBoundingBox().inflate(40.0), candidate -> candidate.isAlive() && candidate.isOwnedBy(this)
		)) {
			totalShardHealth += shard.getHealth();
		}

		return totalShardHealth;
	}

	private void tickBoundFollow() {
		if (!this.boundOwner.isEmpty() && level() instanceof ServerLevel server) {
			ServerPlayer owner = server.getServer().getPlayerList().getPlayer(this.boundOwner.get());
			if (owner != null && owner.isAlive() && owner.level() == level()) {
				double distance = distanceToSqr(owner);
				if (distance > 4096.0) {
					double x = owner.getX() + (this.random.nextDouble() - 0.5) * 6.0;
					double z = owner.getZ() + (this.random.nextDouble() - 0.5) * 6.0;
					teleportTo(x, owner.getY() + 2.0, z);
					getNavigation().stop();
				} else if (distance > 256.0 && this.tickCount % 20 == 0) {
					getNavigation().moveTo(owner, 1.0);
				}
			}
		}
	}

	private void tickPincerCooldown() {
		if (this.pincerWindup < 0) {
			if (this.pincerCooldown > 0) {
				this.pincerCooldown--;
			}

			if (this.pincerCooldown <= 0) {
				this.pincerCooldown = startPincer() ? 600 : 50;
			}
		}
	}

	/**
	 * 锁定最近的玩家发起针爪合围，没有目标或可用碎片时放弃。
	 *
	 * @return 是否成功进入合围前摇
	 */
	private boolean startPincer() {
		if (level() instanceof ServerLevel server) {
			Player nearestPlayer = null;
			double bestDistance = 2304.0;

			for (Player player : server.getEntitiesOfClass(
				Player.class, getBoundingBox().inflate(48.0), candidate -> candidate.isAlive() && !candidate.isCreative() && !candidate.isSpectator()
			)) {
				double distance = distanceToSqr(player);
				if (distance < bestDistance) {
					bestDistance = distance;
					nearestPlayer = player;
				}
			}

			if (nearestPlayer == null) {
				return false;
			}

			List<PaleMartyrShardEntity> shards = server.getEntitiesOfClass(
				PaleMartyrShardEntity.class, getBoundingBox().inflate(64.0), shard -> shard.isAlive() && shard.isOwnedBy(this)
			);
			if (shards.isEmpty()) {
				return false;
			}

			this.pincerTarget = nearestPlayer;
			this.pincerShards.clear();
			this.pincerShards.addAll(shards);
			placeShardsInRing();
			this.pincerWindup = 45;
			playSound(SoundEvents.SCULK_CLICKING, 1.0F, 0.6F);
			return true;
		}

		return false;
	}

	private void placeShardsInRing() {
		Player target = this.pincerTarget;
		if (target != null && target.isAlive()) {
			int count = this.pincerShards.size();

			for (int i = 0; i < count; i++) {
				PaleMartyrShardEntity shard = this.pincerShards.get(i);
				if (shard.isAlive()) {
					double angle = (Math.PI * 2) * i / count;
					shard.teleportTo(target.getX() + Math.cos(angle) * 4.0, target.getY() + 0.2, target.getZ() + Math.sin(angle) * 4.0);
					shard.setDeltaMovement(Vec3.ZERO);
				}
			}
		}
	}

	private void launchPincer() {
		Player target = this.pincerTarget != null && this.pincerTarget.isAlive() ? this.pincerTarget : null;
		Vec3 center = target != null ? target.position().add(0.0, 1.0, 0.0) : position().add(0.0, 1.0, 0.0);
		boolean launched = false;

		for (PaleMartyrShardEntity shard : this.pincerShards) {
			if (shard.isAlive()) {
				Vec3 direction = center.subtract(shard.position());
				if (direction.lengthSqr() >= 0.01) {
					shard.setDeltaMovement(direction.normalize().scale(1.5).add(0.0, 0.2, 0.0));
					shard.hurtMarked = true;
					launched = true;
				}
			}
		}

		if (launched && level() instanceof ServerLevel server) {
			server.sendParticles(ParticleTypes.SCULK_SOUL, center.x, center.y, center.z, 32, 2.0, 1.0, 2.0, 0.02);
			playSound(SoundEvents.WARDEN_ROAR, 1.5F, 1.1F);
		}

		this.pincerShards.clear();
		this.pincerTarget = null;
		this.pincerWindup = -1;
	}

	//endregion

	//region 阶段二与受击
	private void enterPhaseTwo() {
		this.phase2 = true;
		this.entityData.set(DATA_PHASE_TWO, true);
		this.initialized = true;
		this.pincerShards.clear();
		this.pincerTarget = null;
		this.pincerWindup = -1;
		setInvulnerable(false);
		setInvisible(false);
		setNoGravity(true);
		setHealth(getMaxHealth());
		this.bossEvent.setColor(BossBarColor.RED);
		playSound(SoundEvents.WARDEN_ROAR, 2.0F, 0.7F);
		if (level() instanceof ServerLevel server) {
			server.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 1.2, getZ(), 80, 2.0, 1.2, 2.0, 0.03);

			for (ServerPlayer player : server.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(32.0))) {
				player.displayClientMessage(Component.translatable("stoneadventure.pale_martyr.phase2"), true);
			}
		}
	}

	private void sonicAttack(LivingEntity target) {
		target.hurt(damageSources().indirectMagic(this, this), 8.0F);
		target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0), this);
		target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), this);
		playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.0F, 0.8F);
		if (level() instanceof ServerLevel server) {
			Vec3 from = position().add(0.0, getBbHeight() * 0.65, 0.0);
			Vec3 to = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);

			for (int i = 1; i <= 16; i++) {
				double f = i / 16.0;
				server.sendParticles(
					ParticleTypes.SONIC_BOOM, from.x + (to.x - from.x) * f, from.y + (to.y - from.y) * f, from.z + (to.z - from.z) * f, 1, 0.0, 0.0, 0.0, 0.0
				);
			}
		}
	}

	private void teleportNear(LivingEntity target) {
		for (int i = 0; i < 12; i++) {
			double x = target.getX() + (this.random.nextDouble() - 0.5) * 16.0;
			double y = target.getY() + this.random.nextInt(5) - 2.0;
			double z = target.getZ() + (this.random.nextDouble() - 0.5) * 16.0;
			BlockPos pos = BlockPos.containing(x, y, z);
			if (level().isEmptyBlock(pos) && level().isEmptyBlock(pos.above())) {
				teleportTo(x, y, z);
				level().playSound(null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.0F);
				break;
			}
		}
	}

	@Override
	public void kill() {
		die(damageSources().genericKill());
	}

	@Override
	public void remove(RemovalReason reason) {
		this.bossEvent.removeAllPlayers();
		if ((reason == RemovalReason.KILLED || reason == RemovalReason.DISCARDED) && !this.phase2 && level() instanceof ServerLevel server) {
			for (PaleMartyrShardEntity shard : server.getEntitiesOfClass(
				PaleMartyrShardEntity.class, getBoundingBox().inflate(64.0), candidate -> candidate.isOwnedBy(this)
			)) {
				shard.discard();
			}
		}

		super.remove(reason);
	}

	@Override
	public void die(DamageSource damageSource) {
		super.die(damageSource);
		this.bossEvent.removeAllPlayers();
		if (!level().isClientSide) {
			if (!this.phase2 && level() instanceof ServerLevel server) {
				for (PaleMartyrShardEntity shard : server.getEntitiesOfClass(
					PaleMartyrShardEntity.class, getBoundingBox().inflate(64.0), candidate -> candidate.isOwnedBy(this)
				)) {
					shard.discard();
				}
			}

			if (damageSource.getEntity() instanceof ServerPlayer player && !player.getTags().contains("stoneadventure:septem_seal_claimed")) {
				player.addTag("stoneadventure:septem_seal_claimed");
				ItemEntity seal = new ItemEntity(
					level(), getX(), getY() + 0.6, getZ(), new ItemStack(SaItems.SEPTEM_SEAL_STONE.get())
				);
				seal.setPickUpDelay(10);
				level().addFreshEntity(seal);
				player.displayClientMessage(Component.translatable("stoneadventure.pale_martyr.seal_claimed"), false);
			}
		}
	}

	//endregion

	//region 音效与存档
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
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putBoolean("Initialized", this.initialized);
		tag.putBoolean("Phase2", this.phase2);
		this.boundOwner.ifPresent(uuid -> tag.putUUID("BoundOwner", uuid));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.initialized = tag.getBoolean("Initialized");
		this.phase2 = tag.getBoolean("Phase2");
		this.entityData.set(DATA_PHASE_TWO, this.phase2);
		this.boundOwner = tag.contains("BoundOwner") ? Optional.of(tag.getUUID("BoundOwner")) : Optional.empty();
		if (this.phase2) {
			setInvulnerable(false);
			setInvisible(false);
		} else {
			setInvulnerable(true);
			setInvisible(true);
		}
	}

	@Nullable
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.WARDEN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource damageSource) {
		return SaSoundEvents.STONE_HURT.get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.WARDEN_DEATH;
	}

	//endregion
}
