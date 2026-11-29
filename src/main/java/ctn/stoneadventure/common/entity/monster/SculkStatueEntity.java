package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaSoundEvents;
import java.util.List;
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
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class SculkStatueEntity extends Monster {
   private int summonTimer = 0;
   private boolean isActive = false;
   private int difficultyLevel = 1;

   public SculkStatueEntity(EntityType<? extends Monster> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 20.0)
         .add(Attributes.MOVEMENT_SPEED, 0.0)
         .add(Attributes.ATTACK_DAMAGE, 0.0)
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
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0 * healthMul);
      this.setHealth((float)(20.0 * healthMul));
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

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public boolean isPushable() {
      return false;
   }

   public void push(double x, double y, double z) {
   }

   public int getBaseExperienceReward() {
      return switch (this.difficultyLevel) {
         case 0 -> 20;
         case 2 -> 45;
         default -> 30;
      };
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         if (this.level() instanceof ServerLevel serverLevel) {
            double var14 = this.getActivationRange();
            double deactivationRange = this.getDeactivationRange();
            boolean hasTarget = false;

            for (Player player : serverLevel.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(var14))) {
               if (!player.isCreative() && !player.isSpectator() && player.hasLineOfSight(this)) {
                  hasTarget = true;
                  break;
               }
            }

            if (this.isActive && !hasTarget) {
               AABB outOfRange = this.getBoundingBox().inflate(deactivationRange);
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
               if (this.summonTimer >= this.getSummonInterval()) {
                  this.summonTimer = 0;

                  for (int i = 0; i < 4; i++) {
                     serverLevel.sendParticles(
                        ParticleTypes.FLAME,
                        this.getX() + (this.random.nextDouble() - 0.5),
                        this.getY() + this.random.nextDouble() * 1.9,
                        this.getZ() + (this.random.nextDouble() - 0.5),
                        2,
                        0.1,
                        0.1,
                        0.1,
                        0.05
                     );
                  }

                  int count = this.getSummonCount();

                  for (int i = 0; i < count; i++) {
                     StonePuppetEntity puppet = (StonePuppetEntity)SaEntityTypes.STONE_PUPPET.get().create(serverLevel);
                     if (puppet != null) {
                        double dx = (this.random.nextDouble() - 0.5) * 1.5;
                        double dz = (this.random.nextDouble() - 0.5) * 1.5;
                        puppet.moveTo(this.getX() + dx, this.getY(), this.getZ() + dz, this.getYRot(), 0.0F);
                        serverLevel.addFreshEntity(puppet);
                     }
                  }
               }
            }
         }
      }
   }

   public void setYHeadRot(float rotation) {
   }

   public void setYBodyRot(float rotation) {
   }

   public static boolean checkSculkStatueSpawnRules(
      EntityType<SculkStatueEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
   ) {
      if (pos.getY() >= 0) {
         return false;
      } else {
         Difficulty diff = level.getDifficulty();

         int maxLight = switch (diff) {
            case EASY -> 5;
            case NORMAL -> 7;
            case HARD -> 9;
            default -> 7;
         };
         return level.getRawBrightness(pos, 0) > maxLight ? false : checkMobSpawnRules(type, level, spawnType, pos, random);
      }
   }

   protected SoundEvent getAmbientSound() {
      return null;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SaSoundEvents.STONE_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SaSoundEvents.STONE_DEATH.get();
   }
}
