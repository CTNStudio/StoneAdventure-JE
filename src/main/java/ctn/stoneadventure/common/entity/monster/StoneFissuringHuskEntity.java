package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.init.SaEntityTypes;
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
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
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
import net.minecraft.world.level.Level.ExplosionInteraction;
import org.jetbrains.annotations.Nullable;

public class StoneFissuringHuskEntity extends Zombie {
   private int waterTimer = 0;
   private boolean isExploding = false;
   private int fuseTimer = 0;
   private int difficultyLevel = 1;

   public StoneFissuringHuskEntity(EntityType<? extends Zombie> type, Level level) {
      super(type, level);
   }

   public static Builder createAttributes() {
      return Zombie.createAttributes()
         .add(Attributes.MAX_HEALTH, 24.0)
         .add(Attributes.ATTACK_DAMAGE, 5.0)
         .add(Attributes.MOVEMENT_SPEED, 0.25)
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
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(24.0 * healthMul);
      this.setHealth((float)(24.0 * healthMul));
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(5.0 * dmgMul);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.25 * speedMul);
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
         case 0 -> 20;
         case 2 -> 45;
         default -> 30;
      };
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 0.65, false));
      this.goalSelector.addGoal(4, new MoveTowardsTargetGoal(this, 0.6, 6.0F));
      this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.3));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, SnowGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Villager.class, true));
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         if (this.waterTimer <= 0) {
            Player player = this.level().getNearestPlayer(this, 1.0);
            if (player != null && !player.isCreative() && !player.isSpectator()) {
               this.isExploding = true;
            } else if (this.getTarget() != null && this.distanceToSqr(this.getTarget()) > 36.0) {
               this.isExploding = false;
               this.fuseTimer = 0;
            }

            if (this.isExploding) {
               this.fuseTimer++;

               int fuseDuration = switch (this.difficultyLevel) {
                  case 0 -> 60;
                  case 2 -> 28;
                  default -> 40;
               };
               if (this.fuseTimer >= fuseDuration) {
                  this.explode((ServerLevel)this.level());
                  return;
               }
            }
         }

         if (this.isInWater()) {
            this.waterTimer = 1200;
         } else if (this.waterTimer > 0) {
            this.waterTimer--;
         }
      }
   }

   private void explode(ServerLevel serverLevel) {
      float power = switch (this.difficultyLevel) {
         case 0 -> 2.0F;
         case 2 -> 4.0F;
         default -> 3.0F;
      };
      this.level().explode(this, this.getX(), this.getY(), this.getZ(), power, ExplosionInteraction.NONE);

      int blocks = switch (this.difficultyLevel) {
         case 0 -> 2;
         case 2 -> 4;
         default -> 3;
      };

      for (int i = 0; i < blocks; i++) {
         this.spawnStoneBlock(serverLevel);
      }

      this.discard();
   }

   public boolean doHurtTarget(Entity target) {
      boolean hit = super.doHurtTarget(target);
      if (hit && target instanceof LivingEntity living) {
         int duration = switch (this.difficultyLevel) {
            case 0 -> 120;
            case 2 -> 300;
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

   public boolean hurt(DamageSource source, float amount) {
      boolean damaged = super.hurt(source, amount);
      if (damaged && !this.level().isClientSide) {
         int chance = switch (this.difficultyLevel) {
            case 0 -> 30;
            case 2 -> 70;
            default -> 50;
         };
         if (this.random.nextInt(100) < chance) {
            this.spawnStoneBlock((ServerLevel)this.level());
         }
      }

      return damaged;
   }

   public void die(DamageSource cause) {
      super.die(cause);
      if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
         int blocks = switch (this.difficultyLevel) {
            case 0 -> 2;
            case 2 -> 5;
            default -> 3;
         };

         for (int i = 0; i < blocks; i++) {
            this.spawnStoneBlock(serverLevel);
         }
      }
   }

   private void spawnStoneBlock(ServerLevel serverLevel) {
      StoneBlockEntity block = (StoneBlockEntity)SaEntityTypes.STONE_BLOCK.get().create(serverLevel);
      if (block != null) {
         double dx = (this.random.nextDouble() - 0.5) * 1.5;
         double dz = (this.random.nextDouble() - 0.5) * 1.5;
         block.moveTo(this.getX() + dx, this.getY(), this.getZ() + dz, this.getYRot(), 0.0F);
         serverLevel.addFreshEntity(block);
      }
   }

   public static boolean checkStoneFissuringHuskSpawnRules(
      EntityType<StoneFissuringHuskEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
   ) {
      Difficulty diff = level.getDifficulty();

      int maxLight = switch (diff) {
         case EASY -> 4;
         case NORMAL -> 6;
         case HARD -> 8;
         default -> 6;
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
}
