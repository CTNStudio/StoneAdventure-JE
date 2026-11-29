package ctn.stoneadventure.common.entity.monster;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class AbyssEyeEntity extends Monster {
   private static final float ENRAGE_RATIO = 0.33F;
   private final ServerBossEvent bossEvent = new ServerBossEvent(
      Component.translatable("entity.stoneadventure.abyss_eye"), BossBarColor.BLUE, BossBarOverlay.PROGRESS
   );

   public AbyssEyeEntity(EntityType<? extends AbyssEyeEntity> type, Level level) {
      super(type, level);
      this.xpReward = 240;
      this.setPersistenceRequired();
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 320.0)
         .add(Attributes.ARMOR, 14.0)
         .add(Attributes.ARMOR_TOUGHNESS, 8.0)
         .add(Attributes.ATTACK_DAMAGE, 16.0)
         .add(Attributes.MOVEMENT_SPEED, 0.2)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
         .add(Attributes.FOLLOW_RANGE, 48.0)
         .add(Attributes.STEP_HEIGHT, 1.2);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 0.9, true));
      this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 32.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bossEvent.addPlayer(player);
   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossEvent.removePlayer(player);
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide) {
         float ratio = this.getHealth() / this.getMaxHealth();
         this.bossEvent.setProgress(ratio);
         this.bossEvent.setColor(ratio <= 0.33F ? BossBarColor.RED : BossBarColor.BLUE);
         if (this.tickCount % 10 == 0 && this.level() instanceof ServerLevel server) {
            server.sendParticles(
               ParticleTypes.SCULK_SOUL,
               this.getX() + (this.random.nextDouble() - 0.5) * 2.6,
               this.getY() + 1.2 + this.random.nextDouble() * 1.6,
               this.getZ() + (this.random.nextDouble() - 0.5) * 2.6,
               1,
               0.0,
               0.02,
               0.0,
               0.0
            );
         }
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      boolean hurt = super.hurt(source, amount);
      if (hurt && !this.level().isClientSide && source.getEntity() instanceof LivingEntity attacker && this.random.nextFloat() < 0.35F) {
         attacker.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0), this);
      }

      return hurt;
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

   protected float getSoundVolume() {
      return 1.8F;
   }

   public boolean isPreventingPlayerRest(Player player) {
      return true;
   }

   public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
      return false;
   }
}
