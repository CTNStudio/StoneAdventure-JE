package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.datagen.tag.SaEntityTypeTags;
import ctn.stoneadventure.init.SaSoundEvents;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class MossyStoneGuardEntity extends Zombie {
   boolean searchingForLand;
   protected final WaterBoundPathNavigation waterNavigation;
   protected final GroundPathNavigation groundNavigation;
   private int difficultyLevel = 1;

   public MossyStoneGuardEntity(EntityType<? extends Zombie> type, Level level) {
      super(type, level);
      this.moveControl = new MossyStoneGuardEntity.MossyMoveControl(this);
      this.setPathfindingMalus(PathType.WATER, 0.0F);
      this.waterNavigation = new WaterBoundPathNavigation(this, level);
      this.groundNavigation = new GroundPathNavigation(this, level);
   }

   public static Builder createAttributes() {
      return Zombie.createAttributes()
         .add(Attributes.MAX_HEALTH, 30.0)
         .add(Attributes.ATTACK_DAMAGE, 6.0)
         .add(Attributes.MOVEMENT_SPEED, 0.2)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
         .add(Attributes.STEP_HEIGHT, 1.0);
   }

   private int getDifficultyLevel() {
      if (this.level() instanceof ServerLevel serverLevel) {
         Difficulty var5 = serverLevel.getDifficulty();
         int level;
         switch (var5) {
            case PEACEFUL:
               return 0;
            case EASY:
               level = 0;
               break;
            case NORMAL:
               level = 1;
               break;
            case HARD:
               level = 2;
               break;
            default:
               level = 1;
         }

         List<Player> players = serverLevel.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0), p -> !p.isSpectator() && !p.isCreative());
         if (players.size() >= 3 && level < 2) {
            level++;
         }

         return Math.max(0, Math.min(2, level));
      } else {
         return 1;
      }
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData spawnData) {
      SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
      this.difficultyLevel = this.getDifficultyLevel();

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
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(30.0 * healthMul);
      this.setHealth((float)(30.0 * healthMul));
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(6.0 * dmgMul);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.2 * speedMul);
      return data;
   }

   protected boolean isSunSensitive() {
      return false;
   }

   protected boolean convertsInWater() {
      return false;
   }

   public boolean isBaby() {
      return false;
   }

   public void setBaby(boolean baby) {
   }

   public boolean canBreakDoors() {
      return true;
   }

   public int getBaseExperienceReward() {
      return switch (this.difficultyLevel) {
         case 0 -> 20;
         case 2 -> 45;
         default -> 30;
      };
   }

   boolean wantsToSwim() {
      if (this.searchingForLand) {
         return true;
      } else {
         LivingEntity target = this.getTarget();
         return target != null && target.isInWater();
      }
   }

   public void travel(Vec3 travelVector) {
      if (this.isControlledByLocalInstance() && this.isInWater() && this.wantsToSwim()) {
         this.moveRelative(0.01F, travelVector);
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
      } else {
         super.travel(travelVector);
      }
   }

   public void updateSwimming() {
      if (!this.level().isClientSide) {
         if (this.isEffectiveAi() && this.isInWater() && this.wantsToSwim()) {
            this.navigation = this.waterNavigation;
            this.setSwimming(true);
         } else {
            this.navigation = this.groundNavigation;
            this.setSwimming(false);
         }
      }
   }

   public boolean isVisuallySwimming() {
      return this.isSwimming();
   }

   public boolean isPushedByFluid() {
      return !this.isSwimming();
   }

   public boolean doHurtTarget(Entity target) {
      boolean hit = super.doHurtTarget(target);
      if (hit && target instanceof LivingEntity living) {
         int duration = switch (this.difficultyLevel) {
            case 0 -> 0;
            case 2 -> 180;
            default -> 60;
         };

         int amplifier = switch (this.difficultyLevel) {
            case 2 -> 1;
            default -> 0;
         };
         if (duration > 0) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, duration, amplifier), this);
         }
      }

      return hit;
   }

   public static boolean checkMossyStoneGuardSpawnRules(
      EntityType<MossyStoneGuardEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
   ) {
      Difficulty diff = level.getDifficulty();
      int light = level.getMaxLocalRawBrightness(pos);

      int aboveMaxLight = switch (diff) {
         case EASY -> 5;
         case NORMAL -> 7;
         case HARD -> 9;
         default -> 7;
      };

      int belowMaxLight = switch (diff) {
         case EASY -> 10;
         case NORMAL -> 12;
         case HARD -> 14;
         default -> 12;
      };
      if (pos.getY() > 60 && light > aboveMaxLight) {
         return false;
      } else {
         return pos.getY() <= 60 && light > belowMaxLight ? false : checkMobSpawnRules(type, level, spawnType, pos, random);
      }
   }

   protected SoundEvent getAmbientSound() {
      return null;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SaSoundEvents.MOSSY_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SaSoundEvents.MOSSY_DEATH.get();
   }

   protected SoundEvent getStepSound() {
      return SaSoundEvents.MOSSY_STEP.get();
   }

   public boolean canAttack(LivingEntity target) {
      return target.getType().is(SaEntityTypeTags.STONE) ? false : super.canAttack(target);
   }

   static class MossyMoveControl extends MoveControl {
      private final MossyStoneGuardEntity mob;

      public MossyMoveControl(MossyStoneGuardEntity mob) {
         super(mob);
         this.mob = mob;
      }

      public void tick() {
         LivingEntity target = this.mob.getTarget();
         if (this.mob.wantsToSwim() && this.mob.isInWater()) {
            if (target != null && target.getY() > this.mob.getY() || this.mob.searchingForLand) {
               this.mob.setDeltaMovement(this.mob.getDeltaMovement().add(0.0, 0.002, 0.0));
            }

            if (this.operation != Operation.MOVE_TO || this.mob.getNavigation().isDone()) {
               this.mob.setSpeed(0.0F);
               return;
            }

            double d0 = this.wantedX - this.mob.getX();
            double d1 = this.wantedY - this.mob.getY();
            double d2 = this.wantedZ - this.mob.getZ();
            double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
            d1 /= d3;
            float f = (float)(Mth.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
            this.mob.setYRot(this.rotlerp(this.mob.getYRot(), f, 90.0F));
            this.mob.yBodyRot = this.mob.getYRot();
            float f1 = (float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
            float f2 = Mth.lerp(0.125F, this.mob.getSpeed(), f1);
            this.mob.setSpeed(f2);
            this.mob.setDeltaMovement(this.mob.getDeltaMovement().add(f2 * d0 * 0.005, f2 * d1 * 0.1, f2 * d2 * 0.005));
         } else {
            if (!this.mob.onGround()) {
               this.mob.setDeltaMovement(this.mob.getDeltaMovement().add(0.0, -0.008, 0.0));
            }

            super.tick();
         }
      }
   }
}
