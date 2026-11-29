package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.datagen.tag.SaEntityTypeTags;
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
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class MoltenStoneGuardEntity extends Zombie {
   private int difficultyLevel = 1;

   public MoltenStoneGuardEntity(EntityType<? extends Zombie> type, Level level) {
      super(type, level);
   }

   public static Builder createAttributes() {
      return Zombie.createAttributes()
         .add(Attributes.MAX_HEALTH, 20.0)
         .add(Attributes.ATTACK_DAMAGE, 8.0)
         .add(Attributes.MOVEMENT_SPEED, 0.3)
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

   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData
   ) {
      SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
      this.difficultyLevel = this.getDifficultyLevel();

      double healthMul = switch (this.difficultyLevel) {
         case 0 -> 0.6;
         case 2 -> 1.5;
         default -> 1.0;
      };

      double dmgMul = switch (this.difficultyLevel) {
         case 0 -> 0.7;
         case 2 -> 1.5;
         default -> 1.0;
      };

      double speedMul = switch (this.difficultyLevel) {
         case 0 -> 0.9;
         case 2 -> 1.1;
         default -> 1.0;
      };
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0 * healthMul);
      this.setHealth((float)(20.0 * healthMul));
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(8.0 * dmgMul);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.3 * speedMul);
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

   public boolean doHurtTarget(Entity target) {
      boolean hit = super.doHurtTarget(target);
      if (hit && target instanceof LivingEntity living) {
         int duration = switch (this.difficultyLevel) {
            case 0 -> 100;
            case 2 -> 320;
            default -> 200;
         };

         int amplifier = switch (this.difficultyLevel) {
            case 2 -> 1;
            default -> 0;
         };
         if (duration > 0) {
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, amplifier), this);
         }
      }

      return hit;
   }

   public static boolean checkMoltenStoneGuardSpawnRules(
      EntityType<MoltenStoneGuardEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
   ) {
      Difficulty diff = level.getDifficulty();

      int maxLight = switch (diff) {
         case EASY -> 12;
         case NORMAL -> 14;
         case HARD -> 15;
         default -> 14;
      };
      return level.getMaxLocalRawBrightness(pos) > maxLight ? false : checkMobSpawnRules(type, level, spawnType, pos, random);
   }

   protected SoundEvent getAmbientSound() {
      return null;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SaSoundEvents.MOLTEN_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SaSoundEvents.MOLTEN_DEATH.get();
   }

   protected SoundEvent getStepSound() {
      return SaSoundEvents.MOLTEN_STEP.get();
   }

   public boolean canAttack(LivingEntity target) {
      return target.getType().is(SaEntityTypeTags.STONE) ? false : super.canAttack(target);
   }
}
