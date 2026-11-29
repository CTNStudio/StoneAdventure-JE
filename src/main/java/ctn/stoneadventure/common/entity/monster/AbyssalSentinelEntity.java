package ctn.stoneadventure.common.entity.monster;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class AbyssalSentinelEntity extends Monster {
   private static final int SLAM_WINDUP = 26;
   private static final int SLAM_COOLDOWN_TICKS = 160;
   private static final int SHRIEK_WINDUP = 40;
   private static final int SHRIEK_COOLDOWN_TICKS = 240;
   private int slamTicks;
   private int slamCooldown;
   private int shriekTicks;
   private int shriekCooldown;
   private boolean skillFired;
   private static final EntityDataAccessor<Float> DATA_SLAM_POSE = SynchedEntityData.defineId(AbyssalSentinelEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_SHRIEK_POSE = SynchedEntityData.defineId(AbyssalSentinelEntity.class, EntityDataSerializers.FLOAT);
   private float slamPose;
   private float slamPoseO;
   private float shriekPose;
   private float shriekPoseO;

   public AbyssalSentinelEntity(EntityType<? extends AbyssalSentinelEntity> type, Level level) {
      super(type, level);
      this.xpReward = 40;
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_SLAM_POSE, 0.0F);
      builder.define(DATA_SHRIEK_POSE, 0.0F);
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 160.0)
         .add(Attributes.ARMOR, 12.0)
         .add(Attributes.ARMOR_TOUGHNESS, 6.0)
         .add(Attributes.ATTACK_DAMAGE, 14.0)
         .add(Attributes.MOVEMENT_SPEED, 0.24)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
         .add(Attributes.FOLLOW_RANGE, 40.0)
         .add(Attributes.STEP_HEIGHT, 1.5);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, true));
      this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.9));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
   }

   protected void customServerAiStep() {
      if (this.slamCooldown > 0) {
         this.slamCooldown--;
      }

      if (this.shriekCooldown > 0) {
         this.shriekCooldown--;
      }

      if (this.slamTicks > 0) {
         this.slamTicks--;
         if (!this.skillFired && this.slamTicks <= 14) {
            this.skillFired = true;
            this.slamImpact();
         }
      } else if (this.shriekTicks > 0) {
         this.shriekTicks--;
         if (!this.skillFired && this.shriekTicks <= 20) {
            this.skillFired = true;
            this.shriekBurst();
         }
      } else {
         if (this.tickCount % 40 == 0) {
            this.sculkRegen();
         }

         LivingEntity target = this.getTarget();
         if (target != null && target.isAlive()) {
            double distance = this.distanceToSqr(target);
            if (this.slamCooldown <= 0 && distance <= 36.0 && this.hasLineOfSight(target)) {
               this.beginSlam();
            } else if (this.shriekCooldown <= 0 && distance <= 400.0 && this.hasLineOfSight(target)) {
               this.beginShriek();
            }
         }
      }
   }

   private void beginSlam() {
      this.slamTicks = 26;
      this.slamCooldown = 160;
      this.skillFired = false;
      this.getNavigation().stop();
      this.playSound(SoundEvents.WARDEN_ROAR, 1.6F, 0.75F);
      if (this.level() instanceof ServerLevel server) {
         server.sendParticles(ParticleTypes.SCULK_CHARGE_POP, this.getX(), this.getY() + 2.6, this.getZ(), 18, 0.6, 0.4, 0.6, 0.0);
      }
   }

   private void slamImpact() {
      if (this.level() instanceof ServerLevel server) {
         double var12 = 6.0;

         for (LivingEntity victim : server.getEntitiesOfClass(
            LivingEntity.class, this.getBoundingBox().inflate(var12), e -> e != this && !(e instanceof AbyssalSentinelEntity) && e.isAlive()
         )) {
            if (this.hasLineOfSight(victim)) {
               victim.hurt(this.damageSources().mobAttack(this), 9.0F);
               victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 2), this);
               double dx = victim.getX() - this.getX();
               double dz = victim.getZ() - this.getZ();
               double length = Math.max(0.01, Math.sqrt(dx * dx + dz * dz));
               victim.push(dx / length * 1.3, 0.6, dz / length * 1.3);
               victim.hurtMarked = true;
            }
         }

         server.sendParticles(ParticleTypes.SCULK_SOUL, this.getX(), this.getY() + 0.4, this.getZ(), 70, 3.4, 0.25, 3.4, 0.02);
         server.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.6, this.getZ(), 3, 1.6, 0.1, 1.6, 0.0);
         this.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 2.0F, 0.7F);
         this.playSound(SoundEvents.SCULK_CATALYST_BLOOM, 1.4F, 0.6F);
      }
   }

   private void beginShriek() {
      this.shriekTicks = 40;
      this.shriekCooldown = 240;
      this.skillFired = false;
      this.getNavigation().stop();
      this.playSound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 2.0F, 0.7F);
   }

   private void shriekBurst() {
      if (this.level() instanceof ServerLevel server) {
         for (LivingEntity victim : server.getEntitiesOfClass(
            LivingEntity.class, this.getBoundingBox().inflate(16.0), e -> e != this && !(e instanceof AbyssalSentinelEntity) && e.isAlive()
         )) {
            victim.hurt(this.damageSources().magic(), 5.0F);
            victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 220, 0), this);
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), this);
            victim.hurtMarked = true;
            this.spawnSonicBeam(server, victim);
         }

         server.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY() + 2.4, this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
         this.playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.0F, 0.8F);
      }
   }

   private void spawnSonicBeam(ServerLevel server, LivingEntity victim) {
      double dx = victim.getX() - this.getX();
      double dy = victim.getY() + victim.getBbHeight() * 0.5 - (this.getY() + 2.4);
      double dz = victim.getZ() - this.getZ();
      int steps = 14;

      for (int i = 1; i <= steps; i++) {
         double f = (double)i / steps;
         server.sendParticles(ParticleTypes.SONIC_BOOM, this.getX() + dx * f, this.getY() + 2.4 + dy * f, this.getZ() + dz * f, 1, 0.0, 0.0, 0.0, 0.0);
      }
   }

   private void sculkRegen() {
      if (!(this.getHealth() >= this.getMaxHealth())) {
         BlockPos below = this.blockPosition().below();
         BlockState state = this.level().getBlockState(below);
         if (isAbyssGround(state)) {
            this.heal(4.0F);
            if (this.level() instanceof ServerLevel server) {
               server.sendParticles(ParticleTypes.SCULK_SOUL, this.getX(), this.getY() + 1.2, this.getZ(), 8, 0.5, 0.8, 0.5, 0.01);
            }
         }
      }
   }

   private static boolean isAbyssGround(BlockState state) {
      return state.is(Blocks.SCULK)
         || state.is(Blocks.SCULK_CATALYST)
         || state.is(Blocks.SCULK_SHRIEKER)
         || state.is(Blocks.SCULK_SENSOR)
         || state.is(Blocks.CALIBRATED_SCULK_SENSOR)
         || state.is(Blocks.DEEPSLATE)
         || state.is(Blocks.COBBLED_DEEPSLATE)
         || state.is(Blocks.DEEPSLATE_BRICKS)
         || state.is(Blocks.DEEPSLATE_TILES);
   }

   public void tick() {
      super.tick();
      this.slamPoseO = this.slamPose;
      this.shriekPoseO = this.shriekPose;
      float slamTarget;
      float shriekTarget;
      if (this.level().isClientSide) {
         slamTarget = (Float)this.entityData.get(DATA_SLAM_POSE);
         shriekTarget = (Float)this.entityData.get(DATA_SHRIEK_POSE);
      } else {
         slamTarget = 0.0F;
         if (this.slamTicks > 0) {
            int elapsed = 26 - this.slamTicks;
            slamTarget = elapsed <= 12 ? Mth.clamp(elapsed / 12.0F, 0.0F, 1.0F) : 0.0F;
         }

         shriekTarget = this.shriekTicks > 0 ? 1.0F : 0.0F;
         this.entityData.set(DATA_SLAM_POSE, slamTarget);
         this.entityData.set(DATA_SHRIEK_POSE, shriekTarget);
      }

      this.slamPose = Mth.lerp(slamTarget > this.slamPose ? 0.35F : 0.6F, this.slamPose, slamTarget);
      this.shriekPose = Mth.lerp(0.2F, this.shriekPose, shriekTarget);
   }

   public float getSlamPose(float partialTick) {
      return Mth.lerp(partialTick, this.slamPoseO, this.slamPose);
   }

   public float getShriekPose(float partialTick) {
      return Mth.lerp(partialTick, this.shriekPoseO, this.shriekPose);
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.WARDEN_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.WARDEN_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.WARDEN_DEATH;
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(SoundEvents.WARDEN_STEP, 1.0F, 1.0F);
   }

   public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
      return false;
   }

   public boolean isPreventingPlayerRest(Player player) {
      return true;
   }

   protected float getSoundVolume() {
      return 1.6F;
   }

   public static boolean checkSpawnRules(
      EntityType<AbyssalSentinelEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
   ) {
      if (spawnType != MobSpawnType.SPAWN_EGG && spawnType != MobSpawnType.COMMAND && spawnType != MobSpawnType.SPAWNER) {
         if (level.getRawBrightness(pos, 0) > 5) {
            return false;
         } else {
            BlockState below = level.getBlockState(pos.below());
            boolean abyssGround = below.is(Blocks.SCULK)
               || below.is(Blocks.DEEPSLATE)
               || below.is(Blocks.SCULK_CATALYST)
               || below.is(Blocks.SCULK_SHRIEKER)
               || below.is(Blocks.COBBLED_DEEPSLATE);
            return abyssGround && Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random);
         }
      } else {
         return true;
      }
   }
}
