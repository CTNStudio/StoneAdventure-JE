package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.datagen.tag.SaEntityTypeTags;
import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaSoundEvents;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class StonePuppetEntity extends Zombie {
   private int moltenTimer = 0;
   private int spawnTimer = 0;
   private static final int MOLTEN_CONVERSION_TIME = 50;
   private static final int SLOWNESS_DURATION = 300;
   private int difficultyLevel = 1;

   public StonePuppetEntity(EntityType<? extends Zombie> type, Level level) {
      super(type, level);
   }

   public static Builder createAttributes() {
      return Zombie.createAttributes()
         .add(Attributes.MAX_HEALTH, 20.0)
         .add(Attributes.ATTACK_DAMAGE, 4.0)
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
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0 * healthMul);
      this.setHealth((float)(20.0 * healthMul));
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(4.0 * dmgMul);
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
            case 0 -> 200;
            case 2 -> 400;
            default -> 300;
         };

         int amplifier = switch (this.difficultyLevel) {
            case 2 -> 1;
            default -> 0;
         };
         living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, amplifier), this);
      }

      return hit;
   }

   public void tick() {
      super.tick();
      if (this.level() instanceof ServerLevel serverLevel) {
         if (!this.isOnFire() && serverLevel.dimension() != Level.NETHER) {
            this.moltenTimer = 0;
         } else {
            this.moltenTimer++;

            int meltTime = switch (this.difficultyLevel) {
               case 0 -> 70;
               case 2 -> 35;
               default -> 50;
            };
            if (this.moltenTimer >= meltTime) {
               this.convertToMolten(serverLevel);
               return;
            }
         }
         int minInterval = switch (this.difficultyLevel) {
            case 0 -> 300;
            case 2 -> 120;
            default -> 200;
         };

         int maxInterval = switch (this.difficultyLevel) {
            case 0 -> 200;
            case 2 -> 80;
            default -> 100;
         };
         this.spawnTimer++;
         if (this.spawnTimer >= minInterval + this.random.nextInt(maxInterval)) {
            this.spawnTimer = 0;
            this.spawnStoneGuard(serverLevel);
         }
      }
   }

   private void spawnStoneGuard(ServerLevel level) {
      StoneGuardEntity guard = (StoneGuardEntity)SaEntityTypes.STONE_GUARD.get().create(level);
      if (guard != null) {
         double x = this.getX() + (this.random.nextDouble() - 0.5) * 2.0;
         double y = this.getY();
         double z = this.getZ() + (this.random.nextDouble() - 0.5) * 2.0;
         guard.moveTo(x, y, z, this.random.nextFloat() * 360.0F, 0.0F);
         level.addFreshEntity(guard);
      }
   }

   private void convertToMolten(ServerLevel level) {
      MoltenStonePuppetEntity molten = (MoltenStonePuppetEntity)SaEntityTypes.MOLTEN_STONE_PUPPET.get().create(level);
      if (molten != null) {
         this.copyStateTo(molten);
         level.playSound(null, this.getX(), this.getY(), this.getZ(), SaSoundEvents.STONE_TRANSFORM.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
         level.addFreshEntity(molten);
         this.discard();
      }
   }

   private void copyStateTo(Zombie newEntity) {
      newEntity.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
      newEntity.setYHeadRot(this.getYHeadRot());
      newEntity.setHealth(newEntity.getMaxHealth());
      if (this.hasCustomName()) {
         newEntity.setCustomName(this.getCustomName());
         newEntity.setCustomNameVisible(this.isCustomNameVisible());
      }

      newEntity.getPersistentData().merge(this.getPersistentData());

      for (EquipmentSlot slot : EquipmentSlot.values()) {
         ItemStack stack = this.getItemBySlot(slot);
         if (!stack.isEmpty()) {
            this.spawnAtLocation(stack);
            this.setItemSlot(slot, ItemStack.EMPTY);
         }
      }
   }

   public static boolean checkStonePuppetSpawnRules(
      EntityType<StonePuppetEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
   ) {
      Difficulty diff = level.getDifficulty();

      int maxLight = switch (diff) {
         case EASY -> 5;
         case NORMAL -> 7;
         case HARD -> 9;
         default -> 7;
      };
      if (level.getRawBrightness(pos, 0) > maxLight) {
         return false;
      } else {
         return pos.getY() < 0 ? false : checkMobSpawnRules(type, level, spawnType, pos, random);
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

   protected SoundEvent getStepSound() {
      return SaSoundEvents.STONE_STEP.get();
   }

   public boolean canAttack(LivingEntity target) {
      return target.getType().is(SaEntityTypeTags.STONE) ? false : super.canAttack(target);
   }
}
