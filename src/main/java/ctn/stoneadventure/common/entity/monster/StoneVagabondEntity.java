package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.init.SaSoundEvents;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class StoneVagabondEntity extends Zombie {
   private int angryTimer = 0;
   private boolean isHostile = false;
   private int moltenTimer = 0;
   private int difficultyLevel = 1;

   public StoneVagabondEntity(EntityType<? extends Zombie> type, Level level) {
      super(type, level);
   }

   public static Builder createAttributes() {
      return Zombie.createAttributes()
         .add(Attributes.MAX_HEALTH, 36.0)
         .add(Attributes.ATTACK_DAMAGE, 6.0)
         .add(Attributes.MOVEMENT_SPEED, 0.6)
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
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(36.0 * healthMul);
      this.setHealth((float)(36.0 * healthMul));
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(6.0 * dmgMul);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.6 * speedMul);
      return data;
   }

   private int getAngryDuration() {
      return switch (this.difficultyLevel) {
         case 0 -> 240;
         case 2 -> 100;
         default -> 160;
      };
   }

   private double getAngryRange() {
      return switch (this.difficultyLevel) {
         case 0 -> 7.0;
         case 2 -> 12.0;
         default -> 10.0;
      };
   }

   private double getCalmRange() {
      return switch (this.difficultyLevel) {
         case 0 -> 11.0;
         case 2 -> 18.0;
         default -> 15.0;
      };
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

   protected void registerGoals() {
      double meleeSpeed = switch (this.difficultyLevel) {
         case 0 -> 0.55;
         case 2 -> 0.75;
         default -> 0.65;
      };
      this.goalSelector.addGoal(3, new MeleeAttackGoal(this, meleeSpeed, false));
      this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.3));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

      float avoidDistance = switch (this.difficultyLevel) {
         case 0 -> 10.0F;
         case 2 -> 6.0F;
         default -> 8.0F;
      };
      this.goalSelector.addGoal(4, new AvoidEntityGoal<Player>(this, Player.class, avoidDistance, 0.7, 0.7) {
         public boolean canUse() {
            return !StoneVagabondEntity.this.isHostile && super.canUse();
         }
      });
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Player>(this, Player.class, true) {
         public boolean canUse() {
            return StoneVagabondEntity.this.isHostile && super.canUse();
         }
      });
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<SnowGolem>(this, SnowGolem.class, true) {
         public boolean canUse() {
            return StoneVagabondEntity.this.isHostile && super.canUse();
         }
      });
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<IronGolem>(this, IronGolem.class, true) {
         public boolean canUse() {
            return StoneVagabondEntity.this.isHostile && super.canUse();
         }
      });
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Villager>(this, Villager.class, true) {
         public boolean canUse() {
            return StoneVagabondEntity.this.isHostile && super.canUse();
         }
      });
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         double angryRange = this.getAngryRange();
         double calmRange = this.getCalmRange();
         if (!this.isHostile) {
            Player nearestPlayer = this.level().getNearestPlayer(this, angryRange);
            if (nearestPlayer != null && !nearestPlayer.isCreative() && !nearestPlayer.isSpectator()) {
               this.angryTimer++;
               if (this.angryTimer >= this.getAngryDuration()) {
                  this.becomeHostile(nearestPlayer);
               }
            } else {
               this.angryTimer = 0;
            }
         } else {
            Player nearestPlayer = this.level().getNearestPlayer(this, calmRange);
            if (nearestPlayer == null) {
               this.isHostile = false;
               this.angryTimer = 0;
            }
         }

         boolean shouldMelt = this.isOnFire() || this.level().dimension() == Level.NETHER;
         if (shouldMelt) {
            this.moltenTimer++;

            int meltTime = switch (this.difficultyLevel) {
               case 0 -> 70;
               case 2 -> 35;
               default -> 50;
            };
            if (this.moltenTimer >= meltTime) {
               this.convertToMolten();
            }
         } else {
            this.moltenTimer = 0;
         }
      }
   }

   private void becomeHostile(Player target) {
      this.isHostile = true;
      this.setLastHurtByMob(target);
      this.setTarget(target);
   }

   private void convertToMolten() {
   }

   public boolean doHurtTarget(Entity target) {
      boolean hit = super.doHurtTarget(target);
      if (hit && target instanceof LivingEntity living) {
         int duration = switch (this.difficultyLevel) {
            case 0 -> 120;
            case 2 -> 320;
            default -> 200;
         };

         int amplifier = switch (this.difficultyLevel) {
            case 2 -> 1;
            default -> 0;
         };
         living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, amplifier), this);
      }

      return hit;
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("IsHostile", this.isHostile);
      compound.putInt("DifficultyLevel", this.difficultyLevel);
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.isHostile = compound.getBoolean("IsHostile");
      if (compound.contains("DifficultyLevel")) {
         this.difficultyLevel = compound.getInt("DifficultyLevel");
      }
   }

   public static boolean checkStoneVagabondSpawnRules(
      EntityType<StoneVagabondEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
   ) {
      Difficulty diff = level.getDifficulty();

      int maxLight = switch (diff) {
         case EASY -> 8;
         case NORMAL -> 10;
         case HARD -> 12;
         default -> 10;
      };
      return level.getRawBrightness(pos, 0) > maxLight ? false : checkMobSpawnRules(type, level, spawnType, pos, random);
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

   protected SoundEvent getAmbientSound() {
      return null;
   }
}
