package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.init.SaSoundEvents;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class StoneBlockEntity extends Zombie {
   private int invulTimer = 30;
   private int stunTimer = 0;
   private int difficultyLevel = 1;

   public StoneBlockEntity(EntityType<? extends Zombie> type, Level level) {
      super(type, level);
      this.setInvulnerable(true);
   }

   public static Builder createAttributes() {
      return Zombie.createAttributes()
         .add(Attributes.MAX_HEALTH, 6.0)
         .add(Attributes.ATTACK_DAMAGE, 1.0)
         .add(Attributes.MOVEMENT_SPEED, 0.5)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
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
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(6.0 * healthMul);
      this.setHealth((float)(6.0 * healthMul));
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(1.0 * dmgMul);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.5 * speedMul);

      this.invulTimer = switch (this.difficultyLevel) {
         case 0 -> 20;
         case 2 -> 40;
         default -> 30;
      };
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

   protected SoundEvent getAmbientSound() {
      return null;
   }

   public int getBaseExperienceReward() {
      return switch (this.difficultyLevel) {
         case 0 -> 3;
         case 2 -> 8;
         default -> 5;
      };
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 0.5, false));
      this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.3));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         if (this.invulTimer > 0) {
            this.invulTimer--;
            if (this.invulTimer <= 0) {
               this.setInvulnerable(false);
               this.stunTimer = 0;
            }
         } else {
            int stunInterval = switch (this.difficultyLevel) {
               case 0 -> 30;
               case 2 -> 50;
               default -> 40;
            };

            int stunDuration = switch (this.difficultyLevel) {
               case 0 -> 30;
               case 2 -> 15;
               default -> 20;
            };
            this.stunTimer++;
            if (this.stunTimer >= stunInterval) {
               this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, stunDuration, 255, false, false));
               this.stunTimer = 0;
            }
         }
      }
   }

   public boolean doHurtTarget(Entity target) {
      boolean hit = super.doHurtTarget(target);
      if (hit && target instanceof LivingEntity living) {
         int duration = switch (this.difficultyLevel) {
            case 0 -> 10;
            case 2 -> 40;
            default -> 20;
         };

         int amplifier = switch (this.difficultyLevel) {
            case 2 -> 1;
            default -> 0;
         };
         living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, amplifier), this);
      }

      return hit;
   }

   public float getScale() {
      return 1.5F;
   }

   protected AABB makeBoundingBox() {
      return super.makeBoundingBox().setMinY(super.makeBoundingBox().minY).setMaxY(super.makeBoundingBox().minY + 0.3);
   }

   public static boolean checkStoneBlockSpawnRules(
      EntityType<StoneBlockEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
   ) {
      Difficulty diff = level.getDifficulty();

      int minLight = switch (diff) {
         case EASY -> 6;
         case NORMAL -> 6;
         case HARD -> 5;
         default -> 6;
      };

      int maxLight = switch (diff) {
         case EASY -> 7;
         case NORMAL -> 7;
         case HARD -> 8;
         default -> 7;
      };
      int brightness = level.getRawBrightness(pos, 0);
      return brightness >= minLight && brightness <= maxLight ? checkMobSpawnRules(type, level, spawnType, pos, random) : false;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SaSoundEvents.STONE_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SaSoundEvents.STONE_DEATH.get();
   }

   protected SoundEvent getStepSound() {
      return SaSoundEvents.STONE_STEP.get();
   }
}
