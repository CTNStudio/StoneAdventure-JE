package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.common.petrification.SaPetrificationProtection;
import ctn.stoneadventure.common.petrification.SaPetrificationState;
import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.network.SaSkyGazePayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 深渊之眼：深暗之域的巨眼 Boss。一阶段技能表（按冷却轮转，施法时定身）：
 * 千目悬空·双瞳 / 石化凝视 / 碎瞳弹幕 / 暗潮冲击 / 瞳影置换 / 幽匿呼唤 / 终幕·千目合璧。
 * 生命降到狂暴血线后进入第二形态：上限 +400 并立刻回满，切换二阶段模型与技能表：
 * 千目轮转·三叠 / 裂界十字 / 归墟奇点 / 瞳光轮转 / 深渊兽潮 / 终焉·千目风暴。
 */
public class AbyssEyeEntity extends Monster {
	private static final float ENRAGE_RATIO = 0.33F;
	private static final EntityDataAccessor<Boolean> DATA_PHASE_TWO = SynchedEntityData.defineId(AbyssEyeEntity.class, EntityDataSerializers.BOOLEAN);

	//region 技能调度
	private static final int SKILL_NONE = 0;
	private static final int SKILL_GAZE = 1;
	private static final int SKILL_PETRIFY = 2;
	private static final int SKILL_VOLLEY = 3;
	private static final int SKILL_TIDE = 4;
	private static final int SKILL_SHIFT = 5;
	private static final int SKILL_CALL = 6;
	private static final int SKILL_FINALE = 7;
	private static final int SKILL_P2_GAZE = 8;
	private static final int SKILL_P2_RIFT = 9;
	private static final int SKILL_P2_SINGULARITY = 10;
	private static final int SKILL_P2_BEAMS = 11;
	private static final int SKILL_P2_SWARM = 12;
	private static final int SKILL_P2_STORM = 13;
	/** 一个技能结束后到下一个技能开始之间的停顿。 */
	private static final int CAST_GAP_TICKS = 24;

	private int activeSkill = SKILL_NONE;
	private int skillElapsed;
	private int castGap;
	private int gazeCooldown, petrifyCooldown, volleyCooldown, tideCooldown, shiftCooldown, callCooldown, finaleCooldown;
	private int p2GazeCooldown, p2RiftCooldown, p2SingularityCooldown, p2BeamsCooldown, p2SwarmCooldown, p2StormCooldown;
	private int kiteTicks;
	private boolean lastStandUsed;
	//endregion

	//region 千目悬空·双瞳
	/** 单轮特效 6.4 秒（128 tick）的 V2 像素风时间轴：2.35s 发射、2.70s 命中、5.45s 收束。 */
	private static final int GAZE_TICKS = 128;
	/** 第二轮巨眼比第一轮晚 1.4 秒出现并错开 22.5°。 */
	private static final int GAZE_VOLLEY_GAP = 28;
	private static final int GAZE_TOTAL = GAZE_VOLLEY_GAP + GAZE_TICKS;
	private static final int GAZE_FIRE_TICK = 47;
	private static final int GAZE_IMPACT_TICK = 54;
	private static final int GAZE_BURST_TICK = 109;
	private static final int GAZE_PULSE_INTERVAL = 12;
	private static final int GAZE_COOLDOWN_TICKS = 240;
	private static final double GAZE_RANGE = 28.0;
	private static final double GAZE_HIT_RADIUS = 4.0;
	private static final double GAZE_HIT_HEIGHT = 4.5;
	private static final float GAZE_SECOND_ANGLE = (float) Math.toRadians(22.5);
	/** 巨眼仰角范围与头顶净空换算（对应客户端 V2 眼球 + EYE_SCALE 0.55：命中点→前脸 7.96 格，眼顶再高约 1.3 格）。 */
	private static final double GAZE_MIN_ELEVATION = Math.toRadians(12.0);
	private static final double GAZE_MAX_ELEVATION = Math.toRadians(30.0);
	private static final double GAZE_CLEARANCE_BASE = 1.5, GAZE_CLEARANCE_RISE = 9.544, GAZE_TRACE = 10.0;
	private static final double GAZE_MIN_CLEARANCE = GAZE_CLEARANCE_BASE + GAZE_CLEARANCE_RISE * Math.sin(GAZE_MIN_ELEVATION);

	private double gazeX, gazeY, gazeZ, gaze2X, gaze2Y, gaze2Z;
	private float gazeElevation;
	//endregion

	//region 石化凝视
	private static final int PETRIFY_WINDUP = 12;
	private static final int PETRIFY_SCAN = 50;
	private static final int PETRIFY_PERIOD = 10;
	private static final int PETRIFY_STEP = 3;
	private static final int PETRIFY_COOLDOWN_TICKS = 360;
	private static final double PETRIFY_RANGE = 22.0;
	private static final double PETRIFY_HALF_ANGLE_COS = Math.cos(Math.toRadians(25.0));
	private static final float PETRIFY_TURN_DEG = 1.5F;
	private static final DustParticleOptions PETRIFY_DUST = new DustParticleOptions(new Vector3f(0.62F, 0.66F, 0.70F), 1.0F);
	//endregion

	//region 碎瞳弹幕
	private static final int VOLLEY_WINDUP = 16;
	private static final int VOLLEY_COOLDOWN_TICKS = 280;
	private static final int VOLLEY_ORB_COUNT = 12;
	private static final double VOLLEY_ORB_SPEED = 0.5;
	private static final int VOLLEY_ORB_LIFE = 50;
	private static final double VOLLEY_ORB_HIT_RADIUS = 1.2;
	private static final double VOLLEY_EXPLODE_RADIUS = 3.0;
	private static final float VOLLEY_DAMAGE = 4.0F;
	private static final int VOLLEY_DARKNESS_TICKS = 80;
	private static final int MAX_ORBS = 64;

	private final double[] orbX = new double[MAX_ORBS], orbY = new double[MAX_ORBS], orbZ = new double[MAX_ORBS];
	private final double[] orbVx = new double[MAX_ORBS], orbVy = new double[MAX_ORBS], orbVz = new double[MAX_ORBS];
	private final int[] orbAge = new int[MAX_ORBS];
	private int orbCount;
	//endregion

	//region 暗潮冲击
	private static final int TIDE_WINDUP = 40;
	private static final int TIDE_COOLDOWN_TICKS = 400;
	private static final double TIDE_RADIUS = 14.0;
	private static final double TIDE_INNER = 2.5;
	private static final double TIDE_SPEED = 1.5;
	private static final float TIDE_DAMAGE = 7.0F;
	private static final int TIDE_DARKNESS_TICKS = 100;

	private double tideRadius;
	private final Set<Integer> tideHit = new HashSet<>();
	//endregion

	//region 瞳影置换
	private static final int SHIFT_WINDUP = 16;
	private static final int SHIFT_COOLDOWN_TICKS = 320;
	private static final double SHIFT_MIN_DIST = 10.0;
	private static final int SHIFT_KITE_TICKS = 50;
	private static final double SHIFT_BEHIND = 6.0;
	private static final int SHIFT_DECOY_TICKS = 20;
	private static final double SHIFT_DECOY_RADIUS = 4.0;
	private static final float SHIFT_DECOY_DAMAGE = 6.0F;

	private double shiftX, shiftY, shiftZ;
	private int decoyTicks;
	private double decoyX, decoyY, decoyZ;
	//endregion

	//region 幽匿呼唤
	private static final int CALL_WINDUP = 20;
	private static final int CALL_COOLDOWN_TICKS = 700;
	private static final int CALL_MAX_ADDS = 3;
	private static final float CALL_ADD_DAMAGE_REDUCTION = 0.8F;
	//endregion

	//region 终幕·千目合璧
	private static final int FINALE_DURATION = 240;
	private static final int FINALE_COOLDOWN_TICKS = 900;
	private static final int FINALE_EYE_COUNT = 8;
	private static final int FINALE_FIRST_STRIKE = 20;
	private static final int FINALE_LOCK_INTERVAL = 30;
	private static final int FINALE_STRIKE_DELAY = 20;
	private static final double FINALE_RANGE = 32.0;
	private static final double FINALE_EYE_RADIUS = 10.0;
	private static final double FINALE_EYE_HEIGHT = 5.0;
	private static final double FINALE_LIFT = 1.5;
	private static final double FINALE_STRIKE_RADIUS = 1.5;
	private static final float FINALE_DAMAGE = 6.0F;
	private static final int FINALE_DARKNESS_TICKS = 60;
	private static final int MAX_STRIKES = 16;
	private static final double LAST_STAND_RATIO = 0.12;

	private double finaleBaseY;
	private double finaleEyeAngle;
	private final double[] strikeX = new double[MAX_STRIKES], strikeY = new double[MAX_STRIKES], strikeZ = new double[MAX_STRIKES];
	private final int[] strikeTimer = new int[MAX_STRIKES], strikeEye = new int[MAX_STRIKES];
	private int strikeCount;
	private int strikeSerial;
	//endregion

	//region 第二形态与技能表
	private static final double BASE_MAX_HEALTH = 320.0;
	private static final double PHASE_TWO_MAX_HEALTH_BONUS = 400.0;
	private static final int PHASE_TWO_INTRO_TICKS = 40;
	//endregion

	//region 千目轮转·三叠
	private static final int P2_GAZE_WAVES = 3;
	private static final int P2_GAZE_WAVE_GAP = 20;
	private static final int P2_GAZE_TOTAL = (P2_GAZE_WAVES - 1) * P2_GAZE_WAVE_GAP + GAZE_TICKS;
	private static final int P2_GAZE_COOLDOWN_TICKS = 260;
	private static final double P2_GAZE_HIT_RADIUS = 4.5;
	private static final double P2_GAZE_HIT_HEIGHT = 5.0;
	private static final float P2_GAZE_PULSE_DAMAGE = 4.0F;
	private static final float P2_GAZE_BURST_DAMAGE = 6.0F;
	private static final float P2_GAZE_WAVE_ANGLE = (float) Math.toRadians(22.5);

	private final double[] p2GazeX = new double[P2_GAZE_WAVES];
	private final double[] p2GazeY = new double[P2_GAZE_WAVES];
	private final double[] p2GazeZ = new double[P2_GAZE_WAVES];
	private final float[] p2GazeElevation = new float[P2_GAZE_WAVES];
	//endregion

	//region 裂界十字
	private static final int P2_RIFT_WAVES = 2;
	private static final int P2_RIFT_WAVE_GAP = 18;
	private static final int P2_RIFT_WINDUP = 26;
	private static final int P2_RIFT_TOTAL = P2_RIFT_WAVE_GAP + P2_RIFT_WINDUP + 2;
	private static final int P2_RIFT_COOLDOWN_TICKS = 240;
	private static final double P2_RIFT_HALF_LENGTH = 11.0;
	private static final double P2_RIFT_HALF_WIDTH = 1.35;
	private static final float P2_RIFT_DAMAGE = 10.0F;

	private final double[] p2RiftX = new double[P2_RIFT_WAVES];
	private final double[] p2RiftY = new double[P2_RIFT_WAVES];
	private final double[] p2RiftZ = new double[P2_RIFT_WAVES];
	private final int[] p2RiftTimer = new int[P2_RIFT_WAVES];
	private final boolean[] p2RiftArmed = new boolean[P2_RIFT_WAVES];
	//endregion

	//region 归墟奇点
	private static final int P2_SING_DURATION = 86;
	private static final int P2_SING_IMPLODE_TICK = 74;
	private static final int P2_SING_COOLDOWN_TICKS = 320;
	private static final double P2_SING_RADIUS = 11.0;
	private static final double P2_SING_PULL_STRENGTH = 0.13;
	private static final double P2_SING_DAMAGE_RADIUS = 6.5;
	private static final float P2_SING_DAMAGE = 12.0F;

	private double p2SingX, p2SingY, p2SingZ;
	private boolean p2SingImploded;
	//endregion

	//region 瞳光轮转
	private static final int P2_BEAMS_WINDUP = 28;
	private static final int P2_BEAMS_ACTIVE = 72;
	private static final int P2_BEAMS_TOTAL = P2_BEAMS_WINDUP + P2_BEAMS_ACTIVE;
	private static final int P2_BEAMS_COOLDOWN_TICKS = 300;
	private static final int P2_BEAMS_COUNT = 4;
	private static final double P2_BEAMS_LENGTH = 15.0;
	private static final double P2_BEAMS_HALF_WIDTH = 1.25;
	private static final double P2_BEAMS_SPIN = 0.048;
	private static final float P2_BEAMS_DAMAGE = 3.0F;
	private static final int P2_BEAMS_PULSE_INTERVAL = 8;

	private double p2BeamAngle;
	//endregion

	//region 深渊兽潮
	private static final int P2_SWARM_WINDUP = 24;
	private static final int P2_SWARM_COOLDOWN_TICKS = 600;
	private static final int P2_SWARM_BEASTS = 2;
	private static final int P2_SWARM_WORMS = 3;
	private static final int P2_SWARM_MAX_ADDS = 6;
	private static final double P2_SWARM_RADIUS = 4.8;
	//endregion

	//region 终焉·千目风暴
	private static final int P2_STORM_COOLDOWN_TICKS = 900;
	private static final int P2_STORM_WINDUP = 40;
	private static final int P2_STORM_DURATION = 150;
	private static final int P2_STORM_WAVE_GAP = 20;
	private static final int P2_STORM_WAVES = 5;
	private static final int P2_STORM_ORBS_PER_WAVE = 10;
	private static final double P2_STORM_ORB_SPEED = 0.42;
	private static final int P2_STORM_ORB_LIFE = 80;
	private static final float P2_STORM_ORB_DAMAGE = 5.0F;
	private static final double P2_STORM_LIFT = 3.0;

	private double p2StormBaseY;
	private double p2StormAngle;
	//endregion

	private static final DustParticleOptions WARN_DUST = new DustParticleOptions(new Vector3f(1.0F, 0.18F, 0.18F), 1.1F);
	private static final DustParticleOptions SAFE_DUST = new DustParticleOptions(new Vector3f(0.30F, 0.85F, 0.95F), 1.0F);
	private static final DustParticleOptions ABYSS_DUST = new DustParticleOptions(new Vector3f(0.55F, 0.24F, 0.95F), 1.25F);
	private static final DustParticleOptions VOID_DUST = new DustParticleOptions(new Vector3f(0.12F, 0.85F, 0.90F), 1.15F);

	private final ServerBossEvent bossEvent = new ServerBossEvent(
		Component.translatable("entity.stoneadventure.abyss_eye"), BossBarColor.BLUE, BossBarOverlay.PROGRESS
	);

	public AbyssEyeEntity(EntityType<? extends AbyssEyeEntity> type, Level level) {
		super(type, level);
		this.xpReward = 240;
		setPersistenceRequired();
		this.gazeCooldown = 60;
		this.petrifyCooldown = 160;
		this.volleyCooldown = 220;
		this.tideCooldown = 280;
		this.shiftCooldown = 120;
		this.callCooldown = 300;
		this.finaleCooldown = 420;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_PHASE_TWO, false);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putBoolean("SecondPhase", isSecondPhase());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.getBoolean("SecondPhase")) {
			this.entityData.set(DATA_PHASE_TWO, true);
			AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
			if (maxHealth != null) {
				maxHealth.setBaseValue(BASE_MAX_HEALTH + PHASE_TWO_MAX_HEALTH_BONUS);
			}
		}
	}

	/** 是否已进入第二形态：一旦跨过狂暴血线就保持，避免死亡动画时切回一阶段模型。 */
	public boolean isSecondPhase() {
		return this.entityData.get(DATA_PHASE_TWO);
	}

	/** 进入第二形态：生命上限 +400 并立刻回满，中断当前技能，切到二阶段技能表。 */
	private void enterSecondPhase() {
		if (isSecondPhase()) {
			return;
		}
		this.entityData.set(DATA_PHASE_TWO, true);
		AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
		if (maxHealth != null) {
			maxHealth.setBaseValue(BASE_MAX_HEALTH + PHASE_TWO_MAX_HEALTH_BONUS);
		}
		setHealth(getMaxHealth());
		setNoGravity(false);
		setDeltaMovement(0.0, 0.0, 0.0);
		getNavigation().stop();
		this.activeSkill = SKILL_NONE;
		this.skillElapsed = 0;
		this.castGap = PHASE_TWO_INTRO_TICKS;
		this.orbCount = 0;
		this.decoyTicks = 0;
		this.strikeCount = 0;
		this.tideHit.clear();
		this.lastStandUsed = true;
		this.p2StormCooldown = 0;
		this.p2GazeCooldown = 60;
		this.p2RiftCooldown = 100;
		this.p2SingularityCooldown = 140;
		this.p2BeamsCooldown = 80;
		this.p2SwarmCooldown = 240;
		playSound(SoundEvents.WARDEN_ROAR, 3.0F, 0.55F);
		if (level() instanceof ServerLevel server) {
			server.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 1.2, getZ(), 120, 3.2, 2.0, 3.2, 0.08);
			server.sendParticles(ParticleTypes.SONIC_BOOM, getX(), getY() + 1.0, getZ(), 3, 1.5, 0.8, 1.5, 0.0);
			server.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 1.0, getZ(), 6, 1.6, 1.0, 1.6, 0.0);
		}
	}

	public static Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, BASE_MAX_HEALTH)
			.add(Attributes.ARMOR, 14.0)
			.add(Attributes.ARMOR_TOUGHNESS, 8.0)
			.add(Attributes.ATTACK_DAMAGE, 16.0)
			.add(Attributes.MOVEMENT_SPEED, 0.2)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
			.add(Attributes.FOLLOW_RANGE, 48.0)
			.add(Attributes.STEP_HEIGHT, 1.2);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		// 施法期间定身：追击与闲逛都暂停，施法结束后自动恢复。
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 0.9, true) {
			@Override
			public boolean canUse() {
				return !isCasting() && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return !isCasting() && super.canContinueToUse();
			}
		});
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6) {
			@Override
			public boolean canUse() {
				return !isCasting() && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return !isCasting() && super.canContinueToUse();
			}
		});
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 32.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
	}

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
		if (!level().isClientSide) {
			if (!isSecondPhase() && getHealth() > 0.0F && getHealth() <= getMaxHealth() * ENRAGE_RATIO) {
				enterSecondPhase();
			}
			this.bossEvent.setProgress(getHealth() / getMaxHealth());
			this.bossEvent.setColor(this.isSecondPhase() ? BossBarColor.RED : BossBarColor.BLUE);
			if (this.tickCount % 10 == 0 && level() instanceof ServerLevel server) {
				server.sendParticles(
					ParticleTypes.SCULK_SOUL,
					getX() + (this.random.nextDouble() - 0.5) * 2.6,
					getY() + 1.2 + this.random.nextDouble() * 1.6,
					getZ() + (this.random.nextDouble() - 0.5) * 2.6,
					1,
					0.0,
					0.02,
					0.0,
					0.0
				);
			}
		}
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		// 幽匿呼唤召来的小怪还活着时，本体受到的伤害降低 20%。
		float adjusted = addsAlive() > 0 ? amount * CALL_ADD_DAMAGE_REDUCTION : amount;
		// 一阶段被一次打空血时锁在 1 点生命，让 aiStep 正常触发第二形态而不是直接死亡。
		if (!level().isClientSide && !isSecondPhase() && adjusted >= getHealth()) {
			adjusted = Math.max(0.0F, Math.min(adjusted, getHealth() - 1.0F));
		}
		boolean hurt = super.hurt(source, adjusted);
		if (hurt && !level().isClientSide) {
			if (source.getEntity() instanceof LivingEntity attacker && this.random.nextFloat() < 0.35F) {
				attacker.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0), this);
			}
			if (!isSecondPhase() && getHealth() > 0.0F && getHealth() <= getMaxHealth() * ENRAGE_RATIO) {
				enterSecondPhase();
			}
		}

		return hurt;
	}

	@Override
	public void die(DamageSource source) {
		this.orbCount = 0;
		this.decoyTicks = 0;
		this.strikeCount = 0;
		this.activeSkill = SKILL_NONE;
		this.tideHit.clear();
		for (int i = 0; i < P2_RIFT_WAVES; i++) {
			this.p2RiftArmed[i] = false;
		}
		this.p2SingImploded = false;
		setNoGravity(false);
		super.die(source);
	}

	//region 技能调度与通用工具

	private void tickCooldowns() {
		if (this.gazeCooldown > 0) this.gazeCooldown--;
		if (this.petrifyCooldown > 0) this.petrifyCooldown--;
		if (this.volleyCooldown > 0) this.volleyCooldown--;
		if (this.tideCooldown > 0) this.tideCooldown--;
		if (this.shiftCooldown > 0) this.shiftCooldown--;
		if (this.callCooldown > 0) this.callCooldown--;
		if (this.finaleCooldown > 0) this.finaleCooldown--;
		if (this.p2GazeCooldown > 0) this.p2GazeCooldown--;
		if (this.p2RiftCooldown > 0) this.p2RiftCooldown--;
		if (this.p2SingularityCooldown > 0) this.p2SingularityCooldown--;
		if (this.p2BeamsCooldown > 0) this.p2BeamsCooldown--;
		if (this.p2SwarmCooldown > 0) this.p2SwarmCooldown--;
		if (this.p2StormCooldown > 0) this.p2StormCooldown--;
		if (this.castGap > 0) this.castGap--;
	}

	@Override
	protected void customServerAiStep() {
		tickCooldowns();
		ServerLevel server = level() instanceof ServerLevel s ? s : null;
		if (server != null) {
			tickOrbs(server);
			tickFinaleStrikes(server);
			tickDecoy(server);
		}

		if (this.activeSkill != SKILL_NONE) {
			getNavigation().stop();
			tickActiveSkill(server);
			return;
		}

		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) {
			this.kiteTicks = 0;
			return;
		}
		double distSqr = distanceToSqr(target);
		if (distSqr > SHIFT_MIN_DIST * SHIFT_MIN_DIST) {
			this.kiteTicks++;
		} else {
			this.kiteTicks = 0;
		}
		if (this.castGap > 0) {
			return;
		}
		tryStartSkill(target, distSqr);
	}

	private void tryStartSkill(LivingEntity target, double distSqr) {
		if (isSecondPhase()) {
			tryStartPhaseTwoSkill(target, distSqr);
			return;
		}
		if (this.finaleCooldown <= 0 && distSqr <= FINALE_RANGE * FINALE_RANGE) {
			startFinale();
			return;
		}
		// 残血时保底放一次终幕，不管冷却。
		if (!this.lastStandUsed && getHealth() <= getMaxHealth() * LAST_STAND_RATIO && distSqr <= FINALE_RANGE * FINALE_RANGE) {
			this.lastStandUsed = true;
			startFinale();
			return;
		}
		if (this.gazeCooldown <= 0 && distSqr <= GAZE_RANGE * GAZE_RANGE && hasLineOfSight(target)
			&& gazeClearance(target) >= GAZE_MIN_CLEARANCE) {
			startGaze(target);
			return;
		}
		if (this.petrifyCooldown <= 0 && distSqr <= PETRIFY_RANGE * PETRIFY_RANGE && hasLineOfSight(target)) {
			startPetrify();
			return;
		}
		if (this.tideCooldown <= 0 && distSqr <= 16.0 * 16.0) {
			startTide();
			return;
		}
		if (this.volleyCooldown <= 0 && distSqr <= 24.0 * 24.0 && hasLineOfSight(target)) {
			startVolley();
			return;
		}
		if (this.callCooldown <= 0 && addsAlive() < CALL_MAX_ADDS) {
			startCall();
			return;
		}
		if (this.shiftCooldown <= 0 && (distSqr >= SHIFT_MIN_DIST * SHIFT_MIN_DIST || this.kiteTicks >= SHIFT_KITE_TICKS)) {
			startShift(target);
		}
	}

	private void tickActiveSkill(ServerLevel server) {
		switch (this.activeSkill) {
			case SKILL_GAZE -> tickGaze(server);
			case SKILL_PETRIFY -> tickPetrify(server);
			case SKILL_VOLLEY -> tickVolley(server);
			case SKILL_TIDE -> tickTide(server);
			case SKILL_SHIFT -> tickShift(server);
			case SKILL_CALL -> tickCall(server);
			case SKILL_FINALE -> tickFinale(server);
			case SKILL_P2_GAZE -> tickP2Gaze(server);
			case SKILL_P2_RIFT -> tickP2Rift(server);
			case SKILL_P2_SINGULARITY -> tickP2Singularity(server);
			case SKILL_P2_BEAMS -> tickP2Beams(server);
			case SKILL_P2_SWARM -> tickP2Swarm(server);
			case SKILL_P2_STORM -> tickP2Storm(server);
			default -> endSkill();
		}
	}

	private void endSkill() {
		this.activeSkill = SKILL_NONE;
		this.skillElapsed = 0;
		this.castGap = CAST_GAP_TICKS;
	}

	private boolean isCasting() {
		return this.activeSkill != SKILL_NONE;
	}

	/** 除本体与本体召来的深渊蠕虫/深渊兽外的存活生物，才算技能的攻击对象。 */
	private boolean isHostileTarget(LivingEntity e) {
		return e != this && e.isAlive()
			&& !(e instanceof AbyssEyeEntity) && !(e instanceof AbyssBeastEntity) && !(e instanceof AbyssWormEntity);
	}

	private boolean isAdd(Mob mob) {
		return mob.isAlive() && (mob instanceof AbyssWormEntity || mob instanceof AbyssBeastEntity);
	}

	private int addsAlive() {
		if (!(level() instanceof ServerLevel)) {
			return 0;
		}
		return level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(64.0), this::isAdd).size();
	}

	/** 把本体朝向以每 tick 最多 maxDeg 度的速度转向目标。 */
	private void faceToward(LivingEntity target, float maxDeg) {
		double dx = target.getX() - getX();
		double dz = target.getZ() - getZ();
		double dy = target.getY() + target.getBbHeight() * 0.5 - (getY() + getBbHeight() * 0.6);
		float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.max(0.01, Math.sqrt(dx * dx + dz * dz))));
		setYRot(Mth.approachDegrees(getYRot(), yaw, maxDeg));
		this.yBodyRot = getYRot();
		this.yHeadRot = getYRot();
		setXRot(Mth.approachDegrees(getXRot(), pitch, maxDeg));
	}

	/** 从参考高度附近向下找脚下的实地表面（返回表面上方一点的高度）；找不到就返回参考高度。 */
	private double surfaceY(double x, double z, double refY) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int by = Mth.floor(refY + 1.0); by >= Mth.floor(refY - 5.0); by--) {
			pos.set(Mth.floor(x), by, Mth.floor(z));
			if (!level().getBlockState(pos).getCollisionShape(level(), pos).isEmpty()) {
				return by + 1.06;
			}
		}
		return refY + 0.15;
	}

	/** 找 (x, z) 处可站立的地面高度：脚下有碰撞方块，上面两格空；找不到返回 NaN。 */
	private double findStandY(double x, double z, double refY) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int by = Mth.floor(refY + 3.0); by >= Mth.floor(refY - 6.0); by--) {
			pos.set(Mth.floor(x), by, Mth.floor(z));
			if (level().getBlockState(pos).getCollisionShape(level(), pos).isEmpty()) {
				continue;
			}
			pos.setY(by + 1);
			if (!level().getBlockState(pos).getCollisionShape(level(), pos).isEmpty()) {
				continue;
			}
			pos.setY(by + 2);
			if (!level().getBlockState(pos).getCollisionShape(level(), pos).isEmpty()) {
				continue;
			}
			return by + 1.0;
		}
		return Double.NaN;
	}

	private static void drawParticleLine(ServerLevel server, double x0, double y0, double z0, double x1, double y1, double z1,
										 int steps, SimpleParticleType particle) {
		for (int i = 1; i <= steps; i++) {
			double f = (double) i / steps;
			server.sendParticles(particle, x0 + (x1 - x0) * f, y0 + (y1 - y0) * f, z0 + (z1 - z0) * f, 1, 0.0, 0.0, 0.0, 0.0);
		}
	}

	/** 以 (cx, cz) 为圆心在地表画一圈示警尘环。 */
	private void drawGroundRing(ServerLevel server, double cx, double cz, double refY, double radius, DustParticleOptions dust, int points) {
		for (int k = 0; k < points; k++) {
			double a = 2.0 * Math.PI * k / points;
			double px = cx + Math.cos(a) * radius;
			double pz = cz + Math.sin(a) * radius;
			server.sendParticles(dust, px, surfaceY(px, pz, refY), pz, 1, 0.0, 0.0, 0.0, 0.0);
		}
	}

	//endregion

	//region 千目悬空·双瞳

	private void startGaze(LivingEntity target) {
		this.activeSkill = SKILL_GAZE;
		this.skillElapsed = 0;
		this.gazeCooldown = GAZE_COOLDOWN_TICKS;
		lockGazeVolley(target, 0);
	}

	/** 锁定一轮千目悬空的汇聚点：取目标当前胸口位置与头顶净空换算的仰角，并通知客户端摆出一圈巨眼。 */
	private void lockGazeVolley(LivingEntity target, int volley) {
		double x, y, z;
		float elevation;
		if (target != null) {
			x = target.getX();
			y = target.getY() + target.getBbHeight() * 0.55;
			z = target.getZ();
			elevation = gazeElevation(gazeClearance(target));
		} else if (volley == 1) {
			x = this.gazeX;
			y = this.gazeY;
			z = this.gazeZ;
			elevation = this.gazeElevation;
		} else {
			x = getX();
			y = getY() + 1.0;
			z = getZ();
			elevation = gazeElevation(GAZE_TRACE);
		}
		if (volley == 0) {
			this.gazeX = x;
			this.gazeY = y;
			this.gazeZ = z;
			this.gazeElevation = elevation;
		} else {
			this.gaze2X = x;
			this.gaze2Y = y;
			this.gaze2Z = z;
		}
		playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.2F, 0.55F);
		if (level() instanceof ServerLevel server) {
			SaSkyGazePayload payload = new SaSkyGazePayload(x, y, z, elevation, volley == 1 ? GAZE_SECOND_ANGLE : 0.0F);
			for (ServerPlayer player : server.getPlayers(p -> p.distanceToSqr(x, y, z) <= 64.0 * 64.0)) {
				PacketDistributor.sendToPlayer(player, payload);
			}
		}
	}

	private float gazeElevation(double clearance) {
		double rise = (clearance - GAZE_CLEARANCE_BASE) / GAZE_CLEARANCE_RISE;
		rise = Math.max(Math.sin(GAZE_MIN_ELEVATION), Math.min(Math.sin(GAZE_MAX_ELEVATION), rise));
		return (float) Math.asin(rise);
	}

	private void tickGaze(ServerLevel server) {
		int elapsed = this.skillElapsed++;
		if (elapsed == GAZE_VOLLEY_GAP) {
			LivingEntity target = getTarget();
			lockGazeVolley(target != null && target.isAlive() ? target : null, 1);
		}
		// 两轮各自跑 128 tick 的时间轴：第一轮在 [0, 128)，第二轮在 [28, 156)。
		if (elapsed < GAZE_TICKS) {
			tickGazeVolley(server, elapsed, this.gazeX, this.gazeY, this.gazeZ);
		}
		int secondLocal = elapsed - GAZE_VOLLEY_GAP;
		if (secondLocal >= 0 && secondLocal < GAZE_TICKS) {
			tickGazeVolley(server, secondLocal, this.gaze2X, this.gaze2Y, this.gaze2Z);
		}
		if (elapsed + 1 >= GAZE_TOTAL) {
			endSkill();
		}
	}

	private void tickGazeVolley(ServerLevel server, int local, double cx, double cy, double cz) {
		if (local == GAZE_FIRE_TICK) {
			playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.4F, 0.65F);
		}
		if (server != null && local >= GAZE_IMPACT_TICK && local < GAZE_BURST_TICK
			&& (local - GAZE_IMPACT_TICK) % GAZE_PULSE_INTERVAL == 0) {
			gazePulse(server, cx, cy, cz);
		}
		if (server != null && local == GAZE_BURST_TICK) {
			gazeBurst(server, cx, cy, cz);
		}
	}

	/** 激光驻留期间：每 0.6 秒对中心柱状范围内的目标造成一次魔法伤害与黑暗。 */
	private void gazePulse(ServerLevel server, double cx, double cy, double cz) {
		for (LivingEntity victim : gazeVictims(server, cx, cy, cz)) {
			victim.hurt(damageSources().magic(), 4.0F);
			victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0), this);
			victim.hurtMarked = true;
		}
	}

	/** 激光收束：最后一击并施加缓慢。 */
	private void gazeBurst(ServerLevel server, double cx, double cy, double cz) {
		for (LivingEntity victim : gazeVictims(server, cx, cy, cz)) {
			victim.hurt(damageSources().magic(), 5.0F);
			victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2), this);
			victim.hurtMarked = true;
		}
		server.sendParticles(ParticleTypes.SCULK_SOUL, cx, cy, cz, 40, 2.2, 1.2, 2.2, 0.04);
		server.playSound(null, cx, cy, cz, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2.0F, 0.5F);
	}

	/** 激光汇聚点周围的柱状命中范围：水平半径 4 格、上下 4.5 格。 */
	private List<LivingEntity> gazeVictims(ServerLevel server, double cx, double cy, double cz) {
		AABB box = new AABB(cx - GAZE_HIT_RADIUS, cy - GAZE_HIT_HEIGHT, cz - GAZE_HIT_RADIUS,
			cx + GAZE_HIT_RADIUS, cy + GAZE_HIT_HEIGHT, cz + GAZE_HIT_RADIUS);
		return server.getEntitiesOfClass(LivingEntity.class, box, e -> {
			if (!isHostileTarget(e)) {
				return false;
			}
			double dx = e.getX() - cx;
			double dz = e.getZ() - cz;
			if (dx * dx + dz * dz > GAZE_HIT_RADIUS * GAZE_HIT_RADIUS) {
				return false;
			}
			return Math.abs(e.getY() + e.getBbHeight() * 0.5 - cy) <= GAZE_HIT_HEIGHT;
		});
	}

	/** 目标胸口正上方的净空高度（最多量到 10 格，露天即是满值）。 */
	private double gazeClearance(LivingEntity target) {
		double y = target.getY() + target.getBbHeight() * 0.55;
		Vec3 from = new Vec3(target.getX(), y, target.getZ());
		Vec3 to = from.add(0.0, GAZE_TRACE, 0.0);
		BlockHitResult hit = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		return hit.getType() == HitResult.Type.MISS ? GAZE_TRACE : hit.getLocation().y - y;
	}

	//endregion

	//region 石化凝视

	private void startPetrify() {
		this.activeSkill = SKILL_PETRIFY;
		this.skillElapsed = 0;
		this.petrifyCooldown = PETRIFY_COOLDOWN_TICKS;
		playSound(SoundEvents.WARDEN_SONIC_CHARGE, 1.8F, 0.7F);
	}

	private void tickPetrify(ServerLevel server) {
		int elapsed = this.skillElapsed++;
		LivingEntity target = getTarget();
		if (elapsed < PETRIFY_WINDUP) {
			if (target != null && target.isAlive()) {
				faceToward(target, PETRIFY_TURN_DEG * 2.0F);
			}
			if (server != null && elapsed % 2 == 0) {
				server.sendParticles(ParticleTypes.SCULK_CHARGE_POP, getX(), getEyeY() - 0.4, getZ(), 4, 0.5, 0.2, 0.5, 0.01);
			}
			return;
		}
		int scan = elapsed - PETRIFY_WINDUP;
		if (target != null && target.isAlive()) {
			faceToward(target, PETRIFY_TURN_DEG);
		}
		if (scan >= PETRIFY_SCAN) {
			endSkill();
			return;
		}
		if (server == null) {
			return;
		}
		double fx = -Mth.sin(getYRot() * Mth.DEG_TO_RAD);
		double fz = Mth.cos(getYRot() * Mth.DEG_TO_RAD);
		double eyeX = getX(), eyeY = getEyeY() - 0.4, eyeZ = getZ();
		boolean apply = scan % PETRIFY_PERIOD == 0;
		for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(PETRIFY_RANGE), this::isHostileTarget)) {
			double tx = victim.getX() - eyeX;
			double ty = victim.getEyeY() - eyeY;
			double tz = victim.getZ() - eyeZ;
			double flat = Math.sqrt(tx * tx + tz * tz);
			if (tx * tx + ty * ty + tz * tz > PETRIFY_RANGE * PETRIFY_RANGE) {
				continue;
			}
			if (flat > 0.6 && (tx * fx + tz * fz) / flat < PETRIFY_HALF_ANGLE_COS) {
				continue;
			}
			if (Math.abs(ty) > 6.0 + flat * 0.45) {
				continue;
			}
			if (!hasLineOfSight(victim)) {
				continue;
			}
			if (scan % 3 == 0) {
				drawParticleLine(server, eyeX, eyeY, eyeZ, victim.getX(), victim.getEyeY(), victim.getZ(), 10, ParticleTypes.SCULK_SOUL);
			}
			if (apply) {
				victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0), this);
				if (SaPetrificationProtection.protectionOf(victim) == SaPetrificationProtection.Protection.NONE) {
					int cur = SaPetrificationState.getPercent(victim);
					if (cur < SaPetrificationState.FULL_PERCENT) {
						SaPetrificationState.setPercent(victim, Math.min(SaPetrificationState.FULL_PERCENT, cur + PETRIFY_STEP));
					}
				}
				server.sendParticles(PETRIFY_DUST, victim.getX(), victim.getY() + 1.0, victim.getZ(), 6, 0.3, 0.4, 0.3, 0.0);
			}
		}
		if (apply) {
			playSound(SoundEvents.SCULK_CLICKING, 1.4F, 0.55F);
		}
	}

	//endregion

	//region 碎瞳弹幕

	private void startVolley() {
		this.activeSkill = SKILL_VOLLEY;
		this.skillElapsed = 0;
		this.volleyCooldown = VOLLEY_COOLDOWN_TICKS;
		playSound(SoundEvents.WARDEN_SONIC_CHARGE, 1.8F, 0.9F);
	}

	private void tickVolley(ServerLevel server) {
		int elapsed = this.skillElapsed++;
		if (server != null && elapsed % 2 == 0) {
			server.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getEyeY() - 0.5, getZ(), 6, 0.6, 0.4, 0.6, 0.02);
		}
		if (elapsed + 1 >= VOLLEY_WINDUP) {
			if (server != null) {
				spawnOrbs(server);
			}
			endSkill();
		}
	}

	private void spawnOrbs(ServerLevel server) {
		double originX = getX(), originY = getEyeY() - 0.5, originZ = getZ();
		for (int k = 0; k < VOLLEY_ORB_COUNT && this.orbCount < MAX_ORBS; k++) {
			double theta = 2.0 * Math.PI * k / VOLLEY_ORB_COUNT;
			double dx = Math.cos(theta), dz = Math.sin(theta);
			int i = this.orbCount++;
			this.orbX[i] = originX + dx * 1.6;
			this.orbY[i] = originY;
			this.orbZ[i] = originZ + dz * 1.6;
			this.orbVx[i] = dx * VOLLEY_ORB_SPEED;
			this.orbVy[i] = 0.0;
			this.orbVz[i] = dz * VOLLEY_ORB_SPEED;
			this.orbAge[i] = 0;
		}
		playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 1.6F, 0.9F);
	}

	private void tickOrbs(ServerLevel server) {
		if (this.orbCount == 0) {
			return;
		}
		int orbLife = isSecondPhase() ? P2_STORM_ORB_LIFE : VOLLEY_ORB_LIFE;
		for (int i = 0; i < this.orbCount; i++) {
			Vec3 from = new Vec3(this.orbX[i], this.orbY[i], this.orbZ[i]);
			Vec3 to = from.add(this.orbVx[i], this.orbVy[i], this.orbVz[i]);
			this.orbAge[i]++;
			server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.orbX[i], this.orbY[i], this.orbZ[i], 1, 0.0, 0.0, 0.0, 0.0);
			if (this.orbAge[i] % 2 == 0) {
				server.sendParticles(ParticleTypes.SCULK_SOUL, this.orbX[i], this.orbY[i], this.orbZ[i], 1, 0.05, 0.05, 0.05, 0.0);
			}
			BlockHitResult hit = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
			if (hit.getType() != HitResult.Type.MISS) {
				explodeOrb(server, hit.getLocation().x, hit.getLocation().y, hit.getLocation().z);
				removeOrb(i--);
				continue;
			}
			this.orbX[i] = to.x;
			this.orbY[i] = to.y;
			this.orbZ[i] = to.z;
			AABB area = new AABB(to.x - VOLLEY_ORB_HIT_RADIUS, to.y - VOLLEY_ORB_HIT_RADIUS, to.z - VOLLEY_ORB_HIT_RADIUS,
				to.x + VOLLEY_ORB_HIT_RADIUS, to.y + VOLLEY_ORB_HIT_RADIUS, to.z + VOLLEY_ORB_HIT_RADIUS);
			boolean struck = false;
			for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, area, this::isHostileTarget)) {
				double dx = victim.getX() - to.x;
				double dz = victim.getZ() - to.z;
				if (dx * dx + dz * dz <= VOLLEY_ORB_HIT_RADIUS * VOLLEY_ORB_HIT_RADIUS
					&& to.y >= victim.getY() - 0.5 && to.y <= victim.getY() + victim.getBbHeight() + 0.5) {
					struck = true;
					break;
				}
			}
			if (struck || this.orbAge[i] >= orbLife) {
				explodeOrb(server, to.x, to.y, to.z);
				removeOrb(i--);
			}
		}
	}

	private void removeOrb(int index) {
		int last = --this.orbCount;
		if (index != last) {
			this.orbX[index] = this.orbX[last];
			this.orbY[index] = this.orbY[last];
			this.orbZ[index] = this.orbZ[last];
			this.orbVx[index] = this.orbVx[last];
			this.orbVy[index] = this.orbVy[last];
			this.orbVz[index] = this.orbVz[last];
			this.orbAge[index] = this.orbAge[last];
		}
	}

	private void explodeOrb(ServerLevel server, double x, double y, double z) {
		AABB area = new AABB(x - VOLLEY_EXPLODE_RADIUS, y - VOLLEY_EXPLODE_RADIUS, z - VOLLEY_EXPLODE_RADIUS,
			x + VOLLEY_EXPLODE_RADIUS, y + VOLLEY_EXPLODE_RADIUS, z + VOLLEY_EXPLODE_RADIUS);
		float damage = isSecondPhase() ? P2_STORM_ORB_DAMAGE : VOLLEY_DAMAGE;
		int darkness = isSecondPhase() ? 100 : VOLLEY_DARKNESS_TICKS;
		for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, area, this::isHostileTarget)) {
			double dx = victim.getX() - x;
			double dy = victim.getY() + victim.getBbHeight() * 0.5 - y;
			double dz = victim.getZ() - z;
			if (dx * dx + dy * dy + dz * dz > VOLLEY_EXPLODE_RADIUS * VOLLEY_EXPLODE_RADIUS) {
				continue;
			}
			victim.hurt(damageSources().magic(), damage);
			victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, darkness, 0), this);
			victim.hurtMarked = true;
		}
		server.sendParticles(ParticleTypes.SCULK_SOUL, x, y, z, 18, 0.5, 0.5, 0.5, 0.04);
		server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 8, 0.3, 0.3, 0.3, 0.02);
		server.playSound(null, x, y, z, SoundEvents.SCULK_CLICKING, SoundSource.HOSTILE, 1.4F, 0.6F);
	}

	//endregion

	//region 暗潮冲击

	private void startTide() {
		this.activeSkill = SKILL_TIDE;
		this.skillElapsed = 0;
		this.tideCooldown = TIDE_COOLDOWN_TICKS;
		this.tideRadius = TIDE_INNER;
		this.tideHit.clear();
		playSound(SoundEvents.WARDEN_ROAR, 1.8F, 0.7F);
	}

	private void tickTide(ServerLevel server) {
		int elapsed = this.skillElapsed++;
		if (server == null) {
			endSkill();
			return;
		}
		if (elapsed < TIDE_WINDUP) {
			if (elapsed % 2 == 0) {
				drawGroundRing(server, getX(), getZ(), getY(), TIDE_RADIUS, WARN_DUST, 56);
			}
			if (elapsed % 4 == 0) {
				drawGroundRing(server, getX(), getZ(), getY(), TIDE_INNER, SAFE_DUST, 20);
			}
			return;
		}
		double prev = this.tideRadius;
		double next = Math.min(TIDE_RADIUS, prev + TIDE_SPEED);
		this.tideRadius = next;
		if (prev <= TIDE_INNER) {
			playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.0F, 0.5F);
		}
		drawWaveRing(server, next);
		for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(TIDE_RADIUS + 1.0), this::isHostileTarget)) {
			double dx = victim.getX() - getX();
			double dz = victim.getZ() - getZ();
			double dist = Math.sqrt(dx * dx + dz * dz);
			if (dist < TIDE_INNER || dist > TIDE_RADIUS || dist > next || dist <= prev) {
				continue;
			}
			if (!this.tideHit.add(victim.getId())) {
				continue;
			}
			victim.hurt(damageSources().magic(), TIDE_DAMAGE);
			victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, TIDE_DARKNESS_TICKS, 0), this);
			victim.push(dx / dist * 1.2, 0.35, dz / dist * 1.2);
			victim.hurtMarked = true;
		}
		if (next >= TIDE_RADIUS) {
			endSkill();
		}
	}

	private void drawWaveRing(ServerLevel server, double radius) {
		int points = 44;
		for (int k = 0; k < points; k++) {
			double a = 2.0 * Math.PI * k / points;
			double px = getX() + Math.cos(a) * radius;
			double pz = getZ() + Math.sin(a) * radius;
			server.sendParticles(ParticleTypes.SCULK_SOUL, px, surfaceY(px, pz, getY()) + 0.45, pz, 1, 0.0, 0.0, 0.0, 0.0);
		}
	}

	//endregion

	//region 瞳影置换

	private void startShift(LivingEntity target) {
		this.activeSkill = SKILL_SHIFT;
		this.skillElapsed = 0;
		this.shiftCooldown = SHIFT_COOLDOWN_TICKS;
		this.kiteTicks = 0;
		Vec3 look = target.getLookAngle();
		double hx = look.x, hz = look.z;
		double hlen = Math.sqrt(hx * hx + hz * hz);
		if (hlen < 0.05) {
			hx = target.getX() - getX();
			hz = target.getZ() - getZ();
			hlen = Math.max(0.01, Math.sqrt(hx * hx + hz * hz));
		}
		hx /= hlen;
		hz /= hlen;
		double destX = target.getX() - hx * SHIFT_BEHIND;
		double destZ = target.getZ() - hz * SHIFT_BEHIND;
		double destY = findStandY(destX, destZ, target.getY());
		if (Double.isNaN(destY)) {
			destX = target.getX();
			destY = target.getY();
			destZ = target.getZ();
		}
		this.shiftX = destX;
		this.shiftY = destY;
		this.shiftZ = destZ;
		playSound(SoundEvents.SCULK_CATALYST_BLOOM, 1.6F, 0.7F);
	}

	private void tickShift(ServerLevel server) {
		int elapsed = this.skillElapsed++;
		if (server != null && elapsed % 2 == 0) {
			server.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 1.0, getZ(), 6, 1.0, 0.8, 1.0, 0.02);
			server.sendParticles(ParticleTypes.SCULK_SOUL, this.shiftX, this.shiftY + 1.0, this.shiftZ, 4, 0.4, 0.5, 0.4, 0.01);
		}
		if (elapsed + 1 < SHIFT_WINDUP) {
			return;
		}
		this.decoyX = getX();
		this.decoyY = getY();
		this.decoyZ = getZ();
		this.decoyTicks = SHIFT_DECOY_TICKS;
		if (!randomTeleport(this.shiftX, this.shiftY, this.shiftZ, true)) {
			moveTo(this.shiftX, this.shiftY, this.shiftZ, getYRot(), getXRot());
		}
		if (server != null) {
			server.sendParticles(ParticleTypes.SCULK_SOUL, this.shiftX, this.shiftY + 1.0, this.shiftZ, 24, 0.6, 0.6, 0.6, 0.04);
			server.sendParticles(ParticleTypes.SCULK_SOUL, this.decoyX, this.decoyY + 1.0, this.decoyZ, 24, 0.6, 0.6, 0.6, 0.04);
		}
		getNavigation().stop();
		LivingEntity target = getTarget();
		if (target != null) {
			faceToward(target, 180.0F);
		}
		endSkill();
	}

	/** 瞳影置换留下的残瞳：1 秒后炸开。 */
	private void tickDecoy(ServerLevel server) {
		if (this.decoyTicks <= 0) {
			return;
		}
		this.decoyTicks--;
		if (this.decoyTicks > 0) {
			if (this.decoyTicks % 2 == 0) {
				server.sendParticles(ParticleTypes.SCULK_SOUL, this.decoyX, this.decoyY + 1.0, this.decoyZ, 2, 0.3, 0.4, 0.3, 0.01);
				drawGroundRing(server, this.decoyX, this.decoyZ, this.decoyY, SHIFT_DECOY_RADIUS, WARN_DUST, 32);
			}
			return;
		}
		AABB area = new AABB(this.decoyX - SHIFT_DECOY_RADIUS, this.decoyY - 3.0, this.decoyZ - SHIFT_DECOY_RADIUS,
			this.decoyX + SHIFT_DECOY_RADIUS, this.decoyY + 4.0, this.decoyZ + SHIFT_DECOY_RADIUS);
		for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, area, this::isHostileTarget)) {
			double dx = victim.getX() - this.decoyX;
			double dz = victim.getZ() - this.decoyZ;
			if (dx * dx + dz * dz > SHIFT_DECOY_RADIUS * SHIFT_DECOY_RADIUS) {
				continue;
			}
			victim.hurt(damageSources().magic(), SHIFT_DECOY_DAMAGE);
			victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0), this);
			victim.hurtMarked = true;
		}
		server.sendParticles(ParticleTypes.SCULK_SOUL, this.decoyX, this.decoyY + 1.0, this.decoyZ, 50, 1.8, 1.0, 1.8, 0.03);
		server.sendParticles(ParticleTypes.EXPLOSION, this.decoyX, this.decoyY + 0.8, this.decoyZ, 2, 1.0, 0.2, 1.0, 0.0);
		server.playSound(null, this.decoyX, this.decoyY, this.decoyZ, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.8F, 0.55F);
	}

	//endregion

	//region 幽匿呼唤

	private void startCall() {
		this.activeSkill = SKILL_CALL;
		this.skillElapsed = 0;
		this.callCooldown = CALL_COOLDOWN_TICKS;
		playSound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 1.8F, 0.7F);
	}

	private void tickCall(ServerLevel server) {
		int elapsed = this.skillElapsed++;
		if (server != null && elapsed % 2 == 0) {
			drawGroundRing(server, getX(), getZ(), getY(), 3.5, SAFE_DUST, 24);
			server.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 1.2, getZ(), 8, 1.4, 0.8, 1.4, 0.02);
		}
		if (elapsed + 1 < CALL_WINDUP) {
			return;
		}
		if (server != null) {
			LivingEntity target = getTarget();
			double baseAngle = this.random.nextDouble() * Math.PI * 2.0;
			for (int k = 0; k < 3; k++) {
				double a = baseAngle + k * (Math.PI * 2.0 / 3.0);
				double px = getX() + Math.cos(a) * 3.5;
				double pz = getZ() + Math.sin(a) * 3.5;
				double py = findStandY(px, pz, getY());
				if (Double.isNaN(py)) {
					py = getY();
				}
				EntityType<? extends Mob> type = k == 2 ? SaEntityTypes.ABYSS_BEAST.get() : SaEntityTypes.ABYSS_WORM.get();
				summonAdd(server, type, px, py, pz, target);
			}
		}
		playSound(SoundEvents.WARDEN_ROAR, 1.6F, 0.8F);
		endSkill();
	}

	private void summonAdd(ServerLevel server, EntityType<? extends Mob> type, double x, double y, double z, LivingEntity target) {
		Mob mob = type.create(server);
		if (mob == null) {
			return;
		}
		mob.moveTo(x, y, z, this.random.nextFloat() * 360.0F, 0.0F);
		mob.finalizeSpawn(server, server.getCurrentDifficultyAt(BlockPos.containing(x, y, z)), MobSpawnType.MOB_SUMMONED, null);
		mob.setPersistenceRequired();
		if (target != null) {
			mob.setTarget(target);
		}
		server.addFreshEntity(mob);
		server.sendParticles(ParticleTypes.SCULK_SOUL, x, y + 0.8, z, 24, 0.5, 0.6, 0.5, 0.02);
	}

	//endregion

	//region 终幕·千目合璧

	private void startFinale() {
		this.activeSkill = SKILL_FINALE;
		this.skillElapsed = 0;
		this.finaleCooldown = FINALE_COOLDOWN_TICKS;
		this.finaleBaseY = getY();
		this.finaleEyeAngle = 0.0;
		this.strikeCount = 0;
		this.strikeSerial = 0;
		setNoGravity(true);
		setDeltaMovement(0.0, 0.0, 0.0);
		getNavigation().stop();
		playSound(SoundEvents.WARDEN_ROAR, 2.0F, 0.6F);
	}

	private void tickFinale(ServerLevel server) {
		int elapsed = this.skillElapsed++;
		if (getY() < this.finaleBaseY + FINALE_LIFT) {
			setDeltaMovement(0.0, 0.04, 0.0);
		} else {
			setDeltaMovement(0.0, 0.0, 0.0);
		}
		this.finaleEyeAngle = elapsed * 0.012;
		if (server != null) {
			drawFinaleEyes(server, elapsed);
			if (elapsed >= FINALE_FIRST_STRIKE && (elapsed - FINALE_FIRST_STRIKE) % FINALE_LOCK_INTERVAL == 0) {
				lockStrikes(server);
			}
		}
		if (elapsed + 1 >= FINALE_DURATION) {
			setNoGravity(false);
			setDeltaMovement(0.0, -0.02, 0.0);
			endSkill();
		}
	}

	private void drawFinaleEyes(ServerLevel server, int elapsed) {
		for (int k = 0; k < FINALE_EYE_COUNT; k++) {
			double[] eye = finaleEyePos(k);
			server.sendParticles(ParticleTypes.SCULK_SOUL, eye[0], eye[1], eye[2], 1, 0.0, 0.0, 0.0, 0.0);
			if (elapsed % 10 == k) {
				server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, eye[0], eye[1], eye[2], 3, 0.15, 0.15, 0.15, 0.0);
			}
		}
	}

	private double[] finaleEyePos(int index) {
		double a = this.finaleEyeAngle + 2.0 * Math.PI * index / FINALE_EYE_COUNT;
		return new double[]{
			getX() + Math.cos(a) * FINALE_EYE_RADIUS,
			this.finaleBaseY + FINALE_EYE_HEIGHT,
			getZ() + Math.sin(a) * FINALE_EYE_RADIUS
		};
	}

	private void lockStrikes(ServerLevel server) {
		for (ServerPlayer player : server.getPlayers(p -> p.isAlive() && !p.isSpectator() && p.distanceToSqr(this) <= FINALE_RANGE * FINALE_RANGE)) {
			if (this.strikeCount >= MAX_STRIKES) {
				return;
			}
			int i = this.strikeCount++;
			this.strikeX[i] = player.getX();
			this.strikeY[i] = player.getY();
			this.strikeZ[i] = player.getZ();
			this.strikeTimer[i] = FINALE_STRIKE_DELAY;
			this.strikeEye[i] = this.strikeSerial++ % FINALE_EYE_COUNT;
		}
	}

	private void tickFinaleStrikes(ServerLevel server) {
		if (this.strikeCount == 0) {
			return;
		}
		for (int i = 0; i < this.strikeCount; i++) {
			int t = --this.strikeTimer[i];
			if (t > 0) {
				if (t % 2 == 0) {
					drawGroundRing(server, this.strikeX[i], this.strikeZ[i], this.strikeY[i], FINALE_STRIKE_RADIUS, WARN_DUST, 16);
				}
				continue;
			}
			double sx = this.strikeX[i], sy = this.strikeY[i], sz = this.strikeZ[i];
			AABB area = new AABB(sx - FINALE_STRIKE_RADIUS, sy - 2.0, sz - FINALE_STRIKE_RADIUS,
				sx + FINALE_STRIKE_RADIUS, sy + FINALE_STRIKE_RADIUS + 2.0, sz + FINALE_STRIKE_RADIUS);
			for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, area, this::isHostileTarget)) {
				double dx = victim.getX() - sx;
				double dz = victim.getZ() - sz;
				if (dx * dx + dz * dz > FINALE_STRIKE_RADIUS * FINALE_STRIKE_RADIUS) {
					continue;
				}
				victim.hurt(damageSources().magic(), FINALE_DAMAGE);
				victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, FINALE_DARKNESS_TICKS, 0), this);
				victim.hurtMarked = true;
			}
			server.sendParticles(ParticleTypes.SCULK_SOUL, sx, sy + 0.8, sz, 26, 0.25, 2.6, 0.25, 0.02);
			server.sendParticles(ParticleTypes.SONIC_BOOM, sx, sy + 0.6, sz, 1, 0.0, 0.0, 0.0, 0.0);
			double[] eye = finaleEyePos(this.strikeEye[i]);
			drawParticleLine(server, eye[0], eye[1], eye[2], sx, sy + 0.5, sz, 14, ParticleTypes.SONIC_BOOM);
			server.playSound(null, sx, sy, sz, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.4F, 0.9F);
			removeStrike(i--);
		}
	}

	private void removeStrike(int index) {
		int last = --this.strikeCount;
		if (index != last) {
			this.strikeX[index] = this.strikeX[last];
			this.strikeY[index] = this.strikeY[last];
			this.strikeZ[index] = this.strikeZ[last];
			this.strikeTimer[index] = this.strikeTimer[last];
			this.strikeEye[index] = this.strikeEye[last];
		}
	}

	//endregion

	//region 第二形态技能调度

	private void tryStartPhaseTwoSkill(LivingEntity target, double distSqr) {
		if (this.p2StormCooldown <= 0 && distSqr <= 36.0 * 36.0) {
			startP2Storm();
			return;
		}
		if (this.p2GazeCooldown <= 0 && distSqr <= 30.0 * 30.0 && hasLineOfSight(target)
			&& gazeClearance(target) >= GAZE_MIN_CLEARANCE) {
			startP2Gaze(target);
			return;
		}
		if (this.p2SingularityCooldown <= 0 && distSqr <= 28.0 * 28.0) {
			startP2Singularity(target);
			return;
		}
		if (this.p2BeamsCooldown <= 0 && distSqr <= 24.0 * 24.0) {
			startP2Beams(target);
			return;
		}
		if (this.p2RiftCooldown <= 0 && distSqr <= 30.0 * 30.0 && hasLineOfSight(target)) {
			startP2Rift(target);
			return;
		}
		if (this.p2SwarmCooldown <= 0 && addsAlive() < P2_SWARM_MAX_ADDS) {
			startP2Swarm();
		}
	}

	//endregion

	//region 千目轮转·三叠

	private void startP2Gaze(LivingEntity target) {
		this.activeSkill = SKILL_P2_GAZE;
		this.skillElapsed = 0;
		this.p2GazeCooldown = P2_GAZE_COOLDOWN_TICKS;
		lockP2GazeWave(target, 0);
	}

	/** 锁定新一轮巨眼：目标当前胸口位置与净空换算仰角，三波依次错开角度并追加到客户端天幕。 */
	private void lockP2GazeWave(LivingEntity target, int wave) {
		double x, y, z;
		float elevation;
		if (target != null && target.isAlive()) {
			x = target.getX();
			y = target.getY() + target.getBbHeight() * 0.55;
			z = target.getZ();
			elevation = gazeElevation(gazeClearance(target));
		} else if (wave > 0) {
			x = this.p2GazeX[wave - 1];
			y = this.p2GazeY[wave - 1];
			z = this.p2GazeZ[wave - 1];
			elevation = this.p2GazeElevation[wave - 1];
		} else {
			x = getX();
			y = getY() + 1.0;
			z = getZ();
			elevation = gazeElevation(GAZE_TRACE);
		}
		this.p2GazeX[wave] = x;
		this.p2GazeY[wave] = y;
		this.p2GazeZ[wave] = z;
		this.p2GazeElevation[wave] = elevation;
		playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.2F, 0.55F);
		if (level() instanceof ServerLevel server) {
			SaSkyGazePayload payload = new SaSkyGazePayload(x, y, z, elevation, wave * P2_GAZE_WAVE_ANGLE);
			for (ServerPlayer player : server.getPlayers(p -> p.distanceToSqr(x, y, z) <= 64.0 * 64.0)) {
				PacketDistributor.sendToPlayer(player, payload);
			}
		}
	}

	private void tickP2Gaze(ServerLevel server) {
		int elapsed = this.skillElapsed++;
		for (int w = 1; w < P2_GAZE_WAVES; w++) {
			if (elapsed == w * P2_GAZE_WAVE_GAP) {
				LivingEntity target = getTarget();
				lockP2GazeWave(target != null && target.isAlive() ? target : null, w);
			}
		}
		for (int w = 0; w < P2_GAZE_WAVES; w++) {
			int local = elapsed - w * P2_GAZE_WAVE_GAP;
			if (local < 0 || local >= GAZE_TICKS) {
				continue;
			}
			if (local == GAZE_FIRE_TICK) {
				playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.4F, 0.65F);
			}
			if (server == null) {
				continue;
			}
			if (local >= GAZE_IMPACT_TICK && local < GAZE_BURST_TICK
				&& (local - GAZE_IMPACT_TICK) % GAZE_PULSE_INTERVAL == 0) {
				p2GazePulse(server, this.p2GazeX[w], this.p2GazeY[w], this.p2GazeZ[w]);
			}
			if (local == GAZE_BURST_TICK) {
				p2GazeBurst(server, this.p2GazeX[w], this.p2GazeY[w], this.p2GazeZ[w]);
			}
		}
		if (elapsed + 1 >= P2_GAZE_TOTAL) {
			endSkill();
		}
	}

	private void p2GazePulse(ServerLevel server, double cx, double cy, double cz) {
		for (LivingEntity victim : p2GazeVictims(server, cx, cy, cz)) {
			victim.hurt(damageSources().magic(), P2_GAZE_PULSE_DAMAGE);
			victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0), this);
			victim.hurtMarked = true;
		}
	}

	private void p2GazeBurst(ServerLevel server, double cx, double cy, double cz) {
		for (LivingEntity victim : p2GazeVictims(server, cx, cy, cz)) {
			victim.hurt(damageSources().magic(), P2_GAZE_BURST_DAMAGE);
			victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2), this);
			victim.hurtMarked = true;
		}
		server.sendParticles(ParticleTypes.SCULK_SOUL, cx, cy, cz, 48, 2.4, 1.4, 2.4, 0.04);
		server.sendParticles(ParticleTypes.SONIC_BOOM, cx, cy, cz, 1, 0.0, 0.0, 0.0, 0.0);
		server.playSound(null, cx, cy, cz, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2.2F, 0.5F);
	}

	private List<LivingEntity> p2GazeVictims(ServerLevel server, double cx, double cy, double cz) {
		AABB box = new AABB(cx - P2_GAZE_HIT_RADIUS, cy - P2_GAZE_HIT_HEIGHT, cz - P2_GAZE_HIT_RADIUS,
			cx + P2_GAZE_HIT_RADIUS, cy + P2_GAZE_HIT_HEIGHT, cz + P2_GAZE_HIT_RADIUS);
		return server.getEntitiesOfClass(LivingEntity.class, box, e -> {
			if (!isHostileTarget(e)) {
				return false;
			}
			double dx = e.getX() - cx;
			double dz = e.getZ() - cz;
			if (dx * dx + dz * dz > P2_GAZE_HIT_RADIUS * P2_GAZE_HIT_RADIUS) {
				return false;
			}
			return Math.abs(e.getY() + e.getBbHeight() * 0.5 - cy) <= P2_GAZE_HIT_HEIGHT;
		});
	}

	//endregion

	//region 裂界十字

	private void startP2Rift(LivingEntity target) {
		this.activeSkill = SKILL_P2_RIFT;
		this.skillElapsed = 0;
		this.p2RiftCooldown = P2_RIFT_COOLDOWN_TICKS;
		for (int i = 0; i < P2_RIFT_WAVES; i++) {
			this.p2RiftArmed[i] = false;
		}
		lockP2RiftWave(target, 0);
	}

	private void lockP2RiftWave(LivingEntity target, int wave) {
		double x, z, y;
		if (target != null && target.isAlive()) {
			x = target.getX();
			z = target.getZ();
			y = surfaceY(x, z, target.getY());
		} else {
			x = getX();
			z = getZ();
			y = surfaceY(x, z, getY());
		}
		this.p2RiftX[wave] = x;
		this.p2RiftY[wave] = y;
		this.p2RiftZ[wave] = z;
		this.p2RiftTimer[wave] = P2_RIFT_WINDUP;
		this.p2RiftArmed[wave] = true;
		playSound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 2.0F, 0.65F);
	}

	private void tickP2Rift(ServerLevel server) {
		int elapsed = this.skillElapsed++;
		if (elapsed == P2_RIFT_WAVE_GAP) {
			LivingEntity target = getTarget();
			lockP2RiftWave(target != null && target.isAlive() ? target : null, 1);
		}
		for (int w = 0; w < P2_RIFT_WAVES; w++) {
			if (!this.p2RiftArmed[w]) {
				continue;
			}
			int t = --this.p2RiftTimer[w];
			if (t > 0) {
				if (server != null && (t % 2 == 0 || t <= 4)) {
					drawP2RiftTelegraph(server, this.p2RiftX[w], this.p2RiftY[w], this.p2RiftZ[w], t <= 4);
				}
				continue;
			}
			if (server != null) {
				triggerP2Rift(server, w);
			}
			this.p2RiftArmed[w] = false;
		}
		if (elapsed + 1 >= P2_RIFT_TOTAL) {
			endSkill();
		}
	}

	/** 在地表画出十字形裂缝预警：横竖两条长度 22 格、半宽 1.35 格的走廊。 */
	private void drawP2RiftTelegraph(ServerLevel server, double cx, double cy, double cz, boolean finalWarn) {
		DustParticleOptions dust = finalWarn ? VOID_DUST : WARN_DUST;
		int steps = 22;
		for (int i = 0; i <= steps; i++) {
			double d = -P2_RIFT_HALF_LENGTH + 2.0 * P2_RIFT_HALF_LENGTH * i / steps;
			double yx = surfaceY(cx + d, cz, cy);
			double yz = surfaceY(cx, cz + d, cy);
			server.sendParticles(dust, cx + d, yx + 0.05, cz, 1, 0.0, 0.0, 0.0, 0.0);
			server.sendParticles(dust, cx, yz + 0.05, cz + d, 1, 0.0, 0.0, 0.0, 0.0);
		}
		server.sendParticles(SAFE_DUST, cx, cy + 0.2, cz, 3, 0.15, 0.1, 0.15, 0.0);
	}

	private void triggerP2Rift(ServerLevel server, int wave) {
		double cx = this.p2RiftX[wave], cy = this.p2RiftY[wave], cz = this.p2RiftZ[wave];
		int steps = 22;
		for (int i = 0; i <= steps; i++) {
			double d = -P2_RIFT_HALF_LENGTH + 2.0 * P2_RIFT_HALF_LENGTH * i / steps;
			double yx = surfaceY(cx + d, cz, cy);
			double yz = surfaceY(cx, cz + d, cy);
			server.sendParticles(ParticleTypes.SCULK_SOUL, cx + d, yx + 0.4, cz, 1, 0.0, 0.0, 0.0, 0.0);
			server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx + d, yx + 0.2, cz, 1, 0.0, 0.0, 0.0, 0.0);
			server.sendParticles(ParticleTypes.SCULK_SOUL, cx, yz + 0.4, cz + d, 1, 0.0, 0.0, 0.0, 0.0);
			server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, yz + 0.2, cz + d, 1, 0.0, 0.0, 0.0, 0.0);
		}
		AABB area = new AABB(cx - P2_RIFT_HALF_LENGTH, cy - 3.5, cz - P2_RIFT_HALF_LENGTH,
			cx + P2_RIFT_HALF_LENGTH, cy + 4.5, cz + P2_RIFT_HALF_LENGTH);
		for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, area, this::isHostileTarget)) {
			if (victim.getY() + victim.getBbHeight() < cy - 3.0 || victim.getY() > cy + 4.5) {
				continue;
			}
			double dx = victim.getX() - cx;
			double dz = victim.getZ() - cz;
			boolean onX = Math.abs(dz) <= P2_RIFT_HALF_WIDTH && Math.abs(dx) <= P2_RIFT_HALF_LENGTH;
			boolean onZ = Math.abs(dx) <= P2_RIFT_HALF_WIDTH && Math.abs(dz) <= P2_RIFT_HALF_LENGTH;
			if (!onX && !onZ) {
				continue;
			}
			victim.hurt(damageSources().magic(), P2_RIFT_DAMAGE);
			victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0), this);
			victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), this);
			victim.hurtMarked = true;
		}
		server.sendParticles(ParticleTypes.SONIC_BOOM, cx, cy + 1.0, cz, 1, 0.0, 0.0, 0.0, 0.0);
		server.sendParticles(ParticleTypes.EXPLOSION, cx, cy + 0.5, cz, 1, 0.0, 0.0, 0.0, 0.0);
		server.playSound(null, cx, cy, cz, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2.4F, 0.7F);
	}

	//endregion

	//region 归墟奇点

	private void startP2Singularity(LivingEntity target) {
		this.activeSkill = SKILL_P2_SINGULARITY;
		this.skillElapsed = 0;
		this.p2SingularityCooldown = P2_SING_COOLDOWN_TICKS;
		this.p2SingImploded = false;
		double sx = target != null && target.isAlive() ? target.getX() : getX();
		double sz = target != null && target.isAlive() ? target.getZ() : getZ();
		double refY = target != null && target.isAlive() ? target.getY() : getY();
		this.p2SingX = sx;
		this.p2SingZ = sz;
		this.p2SingY = surfaceY(sx, sz, refY);
		playSound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 2.4F, 0.5F);
	}

	private void tickP2Singularity(ServerLevel server) {
		int elapsed = this.skillElapsed++;
		if (server == null) {
			endSkill();
			return;
		}
		if (elapsed < P2_SING_IMPLODE_TICK) {
			if (elapsed % 2 == 0) {
				drawP2Singularity(server, elapsed);
				drawGroundRing(server, this.p2SingX, this.p2SingZ, this.p2SingY, P2_SING_RADIUS, ABYSS_DUST, 48);
			}
			AABB pullArea = new AABB(this.p2SingX - P2_SING_RADIUS, this.p2SingY - 8.0, this.p2SingZ - P2_SING_RADIUS,
				this.p2SingX + P2_SING_RADIUS, this.p2SingY + 10.0, this.p2SingZ + P2_SING_RADIUS);
			for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, pullArea, this::isHostileTarget)) {
				double dx = this.p2SingX - victim.getX();
				double dz = this.p2SingZ - victim.getZ();
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > P2_SING_RADIUS || dist < 0.3) {
					continue;
				}
				// 越靠近奇点吸力越强；持续朝外移动/疾跑可以挣脱
				double pull = P2_SING_PULL_STRENGTH * (0.5 + (1.0 - dist / P2_SING_RADIUS));
				victim.push(dx / dist * pull, 0.0, dz / dist * pull);
				victim.hurtMarked = true;
				if (elapsed % 10 == 0) {
					victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 50, 0, false, false), this);
				}
			}
			if (elapsed % 20 == 0) {
				playSound(SoundEvents.SCULK_CLICKING, 2.0F, 0.4F);
			}
			return;
		}
		if (!this.p2SingImploded) {
			this.p2SingImploded = true;
			implodeP2Singularity(server);
		}
		if (elapsed + 1 >= P2_SING_DURATION) {
			endSkill();
		}
	}

	private void drawP2Singularity(ServerLevel server, int elapsed) {
		double cy = this.p2SingY + 1.0;
		for (int arm = 0; arm < 4; arm++) {
			double a = elapsed * 0.22 + arm * Math.PI * 0.5;
			for (int j = 0; j < 3; j++) {
				double r = 2.0 + ((elapsed * 0.18 + j * 3.0 + arm * 1.3) % (P2_SING_RADIUS - 2.0));
				double px = this.p2SingX + Math.cos(a + r * 0.35) * r;
				double pz = this.p2SingZ + Math.sin(a + r * 0.35) * r;
				server.sendParticles(VOID_DUST, px, cy + Math.sin(elapsed * 0.2 + arm) * 0.4, pz, 1, 0.0, 0.0, 0.0, 0.0);
				if (j == 0) {
					server.sendParticles(ParticleTypes.REVERSE_PORTAL, px, cy, pz, 1, 0.0, 0.0, 0.0, 0.02);
				}
			}
		}
		server.sendParticles(ParticleTypes.SCULK_SOUL, this.p2SingX, cy, this.p2SingZ, 2, 0.25, 0.35, 0.25, 0.01);
	}

	private void implodeP2Singularity(ServerLevel server) {
		AABB area = new AABB(this.p2SingX - P2_SING_DAMAGE_RADIUS, this.p2SingY - 4.0, this.p2SingZ - P2_SING_DAMAGE_RADIUS,
			this.p2SingX + P2_SING_DAMAGE_RADIUS, this.p2SingY + 5.0, this.p2SingZ + P2_SING_DAMAGE_RADIUS);
		for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, area, this::isHostileTarget)) {
			double dx = victim.getX() - this.p2SingX;
			double dz = victim.getZ() - this.p2SingZ;
			if (dx * dx + dz * dz > P2_SING_DAMAGE_RADIUS * P2_SING_DAMAGE_RADIUS) {
				continue;
			}
			victim.hurt(damageSources().magic(), P2_SING_DAMAGE);
			victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0), this);
			victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), this);
			victim.hurtMarked = true;
		}
		server.sendParticles(ParticleTypes.SCULK_SOUL, this.p2SingX, this.p2SingY + 1.0, this.p2SingZ, 90, 2.2, 1.2, 2.2, 0.06);
		server.sendParticles(ParticleTypes.REVERSE_PORTAL, this.p2SingX, this.p2SingY + 1.0, this.p2SingZ, 60, 2.0, 1.0, 2.0, 0.08);
		server.sendParticles(ParticleTypes.EXPLOSION, this.p2SingX, this.p2SingY + 0.8, this.p2SingZ, 4, 1.2, 0.4, 1.2, 0.0);
		server.playSound(null, this.p2SingX, this.p2SingY, this.p2SingZ, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2.6F, 0.45F);
		drawGroundRing(server, this.p2SingX, this.p2SingZ, this.p2SingY, P2_SING_DAMAGE_RADIUS, VOID_DUST, 48);
	}

	//endregion

	//region 瞳光轮转

	private void startP2Beams(LivingEntity target) {
		this.activeSkill = SKILL_P2_BEAMS;
		this.skillElapsed = 0;
		this.p2BeamsCooldown = P2_BEAMS_COOLDOWN_TICKS;
		double aim = Math.atan2(target.getZ() - getZ(), target.getX() - getX());
		this.p2BeamAngle = aim + Math.PI * 0.25;
		playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.4F, 0.6F);
	}

	private void tickP2Beams(ServerLevel server) {
		int elapsed = this.skillElapsed++;
		if (server == null) {
			if (elapsed + 1 >= P2_BEAMS_TOTAL) {
				endSkill();
			}
			return;
		}
		boolean active = elapsed >= P2_BEAMS_WINDUP;
		if (active && elapsed > P2_BEAMS_WINDUP) {
			this.p2BeamAngle += P2_BEAMS_SPIN;
		}
		if (elapsed == P2_BEAMS_WINDUP) {
			playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.2F, 0.85F);
		}
		if (elapsed % 2 == 0 || elapsed == P2_BEAMS_WINDUP) {
			drawP2Beams(server, active);
		}
		if (!active && elapsed % 8 == 0) {
			drawGroundRing(server, getX(), getZ(), getY(), P2_BEAMS_LENGTH, WARN_DUST, 56);
		}
		if (active && (elapsed - P2_BEAMS_WINDUP) % P2_BEAMS_PULSE_INTERVAL == 0) {
			pulseP2Beams(server);
		}
		if (elapsed + 1 >= P2_BEAMS_TOTAL) {
			endSkill();
		}
	}

	private double p2BeamReach(double angle) {
		Vec3 from = new Vec3(getX(), getY() + 1.0, getZ());
		Vec3 to = from.add(Math.cos(angle) * P2_BEAMS_LENGTH, 0.0, Math.sin(angle) * P2_BEAMS_LENGTH);
		BlockHitResult hit = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		return hit.getType() == HitResult.Type.MISS ? P2_BEAMS_LENGTH : from.distanceTo(hit.getLocation());
	}

	private void drawP2Beams(ServerLevel server, boolean active) {
		double ox = getX(), oy = getY() + 1.0, oz = getZ();
		for (int arm = 0; arm < P2_BEAMS_COUNT; arm++) {
			double a = this.p2BeamAngle + arm * Math.PI * 0.5;
			double reach = p2BeamReach(a);
			int steps = Math.max(1, (int) Math.floor(reach / 0.8));
			for (int i = 1; i <= steps; i++) {
				double d = reach * i / steps;
				double px = ox + Math.cos(a) * d;
				double pz = oz + Math.sin(a) * d;
				server.sendParticles(active ? ABYSS_DUST : WARN_DUST, px, oy, pz, 1, 0.0, 0.0, 0.0, 0.0);
				if (active && i % 3 == 0) {
					server.sendParticles(ParticleTypes.SCULK_SOUL, px, oy, pz, 1, 0.0, 0.0, 0.0, 0.0);
				}
			}
		}
	}

	private void pulseP2Beams(ServerLevel server) {
		double beamY = getY() + 1.0;
		double[] reach = new double[P2_BEAMS_COUNT];
		for (int arm = 0; arm < P2_BEAMS_COUNT; arm++) {
			reach[arm] = p2BeamReach(this.p2BeamAngle + arm * Math.PI * 0.5);
		}
		for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(P2_BEAMS_LENGTH + 1.0), this::isHostileTarget)) {
			double centerY = victim.getY() + victim.getBbHeight() * 0.5;
			if (Math.abs(centerY - (beamY + 0.2)) > 2.4) {
				continue;
			}
			double dx = victim.getX() - getX();
			double dz = victim.getZ() - getZ();
			boolean struck = false;
			for (int arm = 0; arm < P2_BEAMS_COUNT; arm++) {
				double a = this.p2BeamAngle + arm * Math.PI * 0.5;
				double ux = Math.cos(a), uz = Math.sin(a);
				double proj = dx * ux + dz * uz;
				if (proj < 0.5 || proj > reach[arm]) {
					continue;
				}
				double perp = Math.abs(dx * uz - dz * ux);
				if (perp <= P2_BEAMS_HALF_WIDTH) {
					struck = true;
					break;
				}
			}
			if (!struck) {
				continue;
			}
			victim.hurt(damageSources().magic(), P2_BEAMS_DAMAGE);
			victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0), this);
			victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0), this);
			victim.hurtMarked = true;
		}
	}

	//endregion

	//region 深渊兽潮

	private void startP2Swarm() {
		this.activeSkill = SKILL_P2_SWARM;
		this.skillElapsed = 0;
		this.p2SwarmCooldown = P2_SWARM_COOLDOWN_TICKS;
		playSound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 2.4F, 0.55F);
	}

	private void tickP2Swarm(ServerLevel server) {
		int elapsed = this.skillElapsed++;
		if (server == null) {
			endSkill();
			return;
		}
		if (elapsed < P2_SWARM_WINDUP) {
			if (elapsed % 2 == 0) {
				drawGroundRing(server, getX(), getZ(), getY(), P2_SWARM_RADIUS, ABYSS_DUST, 32);
			}
			return;
		}
		int total = P2_SWARM_BEASTS + P2_SWARM_WORMS;
		double baseAngle = this.random.nextDouble() * Math.PI * 2.0;
		LivingEntity target = getTarget();
		for (int k = 0; k < total; k++) {
			double a = baseAngle + 2.0 * Math.PI * k / total;
			double px = getX() + Math.cos(a) * P2_SWARM_RADIUS;
			double pz = getZ() + Math.sin(a) * P2_SWARM_RADIUS;
			double py = findStandY(px, pz, getY());
			if (Double.isNaN(py)) {
				py = getY();
			}
			EntityType<? extends Mob> type = k < P2_SWARM_BEASTS ? SaEntityTypes.ABYSS_BEAST.get() : SaEntityTypes.ABYSS_WORM.get();
			summonAdd(server, type, px, py, pz, target);
		}
		server.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 1.0, getZ(), 60, 3.0, 1.0, 3.0, 0.05);
		playSound(SoundEvents.WARDEN_ROAR, 2.4F, 0.6F);
		endSkill();
	}

	//endregion

	//region 终焉·千目风暴

	private void startP2Storm() {
		this.activeSkill = SKILL_P2_STORM;
		this.skillElapsed = 0;
		this.p2StormCooldown = P2_STORM_COOLDOWN_TICKS;
		this.p2StormBaseY = getY();
		this.p2StormAngle = this.random.nextDouble() * Math.PI * 2.0;
		setNoGravity(true);
		setDeltaMovement(0.0, 0.0, 0.0);
		getNavigation().stop();
		playSound(SoundEvents.WARDEN_ROAR, 2.6F, 0.55F);
	}

	private void tickP2Storm(ServerLevel server) {
		int elapsed = this.skillElapsed++;
		if (elapsed < P2_STORM_WINDUP) {
			if (getY() < this.p2StormBaseY + P2_STORM_LIFT) {
				setDeltaMovement(0.0, 0.055, 0.0);
			} else {
				setDeltaMovement(0.0, 0.0, 0.0);
			}
			if (server != null && elapsed % 2 == 0) {
				drawStormCharge(server, elapsed);
			}
			if (elapsed + 1 == P2_STORM_WINDUP) {
				playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.6F, 0.5F);
			}
			return;
		}
		setDeltaMovement(0.0, 0.0, 0.0);
		this.p2StormAngle += 0.09;
		if (server != null) {
			int active = elapsed - P2_STORM_WINDUP;
			if (active % 2 == 0) {
				server.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 1.0, getZ(), 4, 0.5, 0.4, 0.5, 0.03);
			}
			if (active % P2_STORM_WAVE_GAP == 0) {
				int wave = active / P2_STORM_WAVE_GAP;
				if (wave < P2_STORM_WAVES) {
					spawnP2StormWave(server, wave);
				}
			}
		}
		if (elapsed + 1 >= P2_STORM_DURATION) {
			setNoGravity(false);
			setDeltaMovement(0.0, -0.02, 0.0);
			endSkill();
		}
	}

	private void drawStormCharge(ServerLevel server, int elapsed) {
		double cx = getX(), cy = getY() + 0.9, cz = getZ();
		double rOuter = 8.0 - (elapsed % 40) * 0.16;
		int points = 24;
		for (int k = 0; k < points; k++) {
			double a = 2.0 * Math.PI * k / points + elapsed * 0.18;
			server.sendParticles(VOID_DUST, cx + Math.cos(a) * rOuter, cy, cz + Math.sin(a) * rOuter, 1, 0.0, 0.0, 0.0, 0.0);
		}
		for (int k = 0; k < 6; k++) {
			double a = elapsed * 0.25 + k * Math.PI / 3.0;
			double r = 4.0 + Math.sin(elapsed * 0.3 + k) * 1.2;
			server.sendParticles(ParticleTypes.SCULK_SOUL, cx + Math.cos(a) * r, cy + 0.6, cz + Math.sin(a) * r, 1, 0.0, 0.0, 0.0, 0.0);
		}
	}

	/** 从悬浮点下方的地面高度水平喷出一圈 10 颗瞳弹，五波依次旋转，形成可穿缝躲避的弹幕。 */
	private void spawnP2StormWave(ServerLevel server, int wave) {
		double originX = getX();
		double originY = this.p2StormBaseY + 1.2;
		double originZ = getZ();
		double base = this.p2StormAngle + wave * 0.31;
		for (int k = 0; k < P2_STORM_ORBS_PER_WAVE && this.orbCount < MAX_ORBS; k++) {
			double theta = base + 2.0 * Math.PI * k / P2_STORM_ORBS_PER_WAVE;
			double dx = Math.cos(theta), dz = Math.sin(theta);
			int i = this.orbCount++;
			this.orbX[i] = originX + dx * 1.6;
			this.orbY[i] = originY;
			this.orbZ[i] = originZ + dz * 1.6;
			this.orbVx[i] = dx * P2_STORM_ORB_SPEED;
			this.orbVy[i] = 0.0;
			this.orbVz[i] = dz * P2_STORM_ORB_SPEED;
			this.orbAge[i] = 0;
		}
		playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 2.0F, 0.7F);
		server.sendParticles(ParticleTypes.SCULK_SOUL, originX, originY, originZ, 16, 0.5, 0.5, 0.5, 0.04);
	}

	//endregion

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.WARDEN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.WARDEN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.WARDEN_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 1.8F;
	}

	@Override
	public boolean isPreventingPlayerRest(Player player) {
		return true;
	}

	@Override
	public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
		return false;
	}
}