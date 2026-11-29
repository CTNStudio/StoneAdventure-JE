package ctn.stoneadventure.common.entity.monster;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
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
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class PaleMartyrShardEntity extends Monster {
   private static final int SONIC_COOLDOWN_TICKS = 80;
   private Optional<UUID> ownerUUID = Optional.empty();
   private boolean sonicShard;
   private int sonicCooldown;

   public PaleMartyrShardEntity(EntityType<? extends PaleMartyrShardEntity> type, Level level) {
      super(type, level);
      this.moveControl = new FlyingMoveControl(this, 20, true);
      this.setNoGravity(true);
      this.setPersistenceRequired();
      this.xpReward = 0;
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 50.0)
         .add(Attributes.ATTACK_DAMAGE, 6.0)
         .add(Attributes.MOVEMENT_SPEED, 0.28)
         .add(Attributes.FLYING_SPEED, 0.28)
         .add(Attributes.FOLLOW_RANGE, 40.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
   }

   protected PathNavigation createNavigation(Level level) {
      return new FlyingPathNavigation(this, level);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, true));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 24.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
   }

   protected void customServerAiStep() {
      super.customServerAiStep();
      if (this.sonicCooldown > 0) {
         this.sonicCooldown--;
      }
   }

   public boolean doHurtTarget(Entity target) {
      boolean hit = super.doHurtTarget(target);
      if (hit && this.sonicShard && this.sonicCooldown <= 0 && target instanceof LivingEntity living) {
         this.sonicCooldown = 80;
         living.hurt(this.damageSources().indirectMagic(this, this), 4.0F);
         living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0), this);
         living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0), this);
         this.playSound(SoundEvents.WARDEN_SONIC_BOOM, 1.0F, 1.2F);
         if (this.level() instanceof ServerLevel server) {
            Vec3 from = this.position().add(0.0, this.getBbHeight() * 0.5, 0.0);
            Vec3 to = living.position().add(0.0, living.getBbHeight() * 0.5, 0.0);

            for (int i = 1; i <= 10; i++) {
               double f = i / 10.0;
               server.sendParticles(
                  ParticleTypes.SONIC_BOOM, from.x + (to.x - from.x) * f, from.y + (to.y - from.y) * f, from.z + (to.z - from.z) * f, 1, 0.0, 0.0, 0.0, 0.0
               );
            }
         }

         return true;
      } else {
         return hit;
      }
   }

   public void setOwner(PaleMartyrEntity owner) {
      this.ownerUUID = Optional.of(owner.getUUID());
   }

   public boolean isOwnedBy(PaleMartyrEntity owner) {
      return this.ownerUUID.<Boolean>map(uuid -> uuid.equals(owner.getUUID())).orElse(false);
   }

   public void setSonicShard(boolean sonicShard) {
      this.sonicShard = sonicShard;
   }

   public boolean isSonicShard() {
      return this.sonicShard;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      this.ownerUUID.ifPresent(uuid -> tag.putUUID("Owner", uuid));
      tag.putBoolean("SonicShard", this.sonicShard);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("Owner")) {
         this.ownerUUID = Optional.of(tag.getUUID("Owner"));
      }

      this.sonicShard = tag.getBoolean("SonicShard");
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundEvents.WARDEN_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.WARDEN_DEATH;
   }
}
