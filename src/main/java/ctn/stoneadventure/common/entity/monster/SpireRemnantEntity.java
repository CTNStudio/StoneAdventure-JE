package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.init.SaEntityTypes;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SpireRemnantEntity extends Zombie {
   private boolean phaseTwo = false;
   private int fireballCooldown = 0;
   private int summonCooldown = 0;
   private int shockwaveCooldown = 0;
   private int spikeCooldown = 0;
   private int blinkCooldown = 0;
   private int rockfallCooldown = 0;
   private final List<BlockPos> spikePositions = new ArrayList<>();
   private int spikeTimer = 0;
   private final List<SpireRemnantEntity.RockfallEntry> rockfallEntries = new ArrayList<>();
   private int difficultyLevel = 1;
   private final ServerBossEvent bossEvent = (ServerBossEvent)new ServerBossEvent(Component.literal("高塔余裔"), BossBarColor.PURPLE, BossBarOverlay.PROGRESS)
      .setDarkenScreen(true);

   public SpireRemnantEntity(EntityType<? extends Zombie> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
      this.xpReward = 200;
      this.fireballCooldown = 80;
      this.summonCooldown = 120;
      this.shockwaveCooldown = 100;
   }

   public static Builder createAttributes() {
      return Zombie.createAttributes()
         .add(Attributes.MAX_HEALTH, 150.0)
         .add(Attributes.MOVEMENT_SPEED, 0.23)
         .add(Attributes.ATTACK_DAMAGE, 8.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
         .add(Attributes.FOLLOW_RANGE, 48.0);
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean isInvulnerableTo(DamageSource source) {
      return source.is(DamageTypeTags.IS_FIRE) ? true : super.isInvulnerableTo(source);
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

   private void applyDifficultyAttributes() {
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
      double baseAttack = 8.0 * dmgMul;
      double baseSpeed = 0.23 * speedMul;
      if (this.phaseTwo) {
         baseAttack += switch (this.difficultyLevel) {
            case 0 -> 2.0;
            case 2 -> 6.0;
            default -> 4.0;
         };

         baseSpeed += switch (this.difficultyLevel) {
            case 0 -> 0.05;
            case 2 -> 0.15;
            default -> 0.1;
         };
      }

      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(150.0);
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(baseAttack);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(baseSpeed);
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData spawnData) {
      SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
      this.difficultyLevel = this.getDifficultyLevel();
      this.applyDifficultyAttributes();
      this.setHealth(this.getMaxHealth());
      return data;
   }

   private float getPhaseTwoThreshold() {
      return switch (this.difficultyLevel) {
         case 0 -> 0.5F;
         case 2 -> 0.65F;
         default -> 0.6F;
      };
   }

   private float getPhaseTwoDamageReduction() {
      return switch (this.difficultyLevel) {
         case 0 -> 0.4F;
         case 2 -> 0.25F;
         default -> 0.3F;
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
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public void push(double x, double y, double z) {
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
      this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.3));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public void tick() {
      super.tick();
      if (this.level() instanceof ServerLevel serverLevel) {
         if (!this.phaseTwo && this.getHealth() <= this.getMaxHealth() * this.getPhaseTwoThreshold()) {
            this.enterPhaseTwo(serverLevel);
         }

         if (this.fireballCooldown > 0) {
            this.fireballCooldown--;
         }

         if (this.summonCooldown > 0) {
            this.summonCooldown--;
         }

         if (this.shockwaveCooldown > 0) {
            this.shockwaveCooldown--;
         }

         if (this.spikeCooldown > 0) {
            this.spikeCooldown--;
         }

         if (this.blinkCooldown > 0) {
            this.blinkCooldown--;
         }

         if (this.rockfallCooldown > 0) {
            this.rockfallCooldown--;
         }

         LivingEntity target = this.getTarget();
         if (this.phaseTwo) {
            int slowDur = switch (this.difficultyLevel) {
               case 0 -> 30;
               case 2 -> 60;
               default -> 40;
            };

            for (Player player : serverLevel.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(2.5))) {
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowDur, 1), this);
            }
         }

         if (target != null && this.fireballCooldown <= 0) {
            int count = switch (this.difficultyLevel) {
               case 0 -> 1;
               case 2 -> 3;
               default -> 2;
            };

            for (int i = 0; i < count; i++) {
               Vec3 aim = target.position().add(0.0, target.getEyeHeight() / 2.0, 0.0);
               if (count > 1) {
                  aim = aim.add((this.random.nextDouble() - 0.5) * 2.0, 0.0, (this.random.nextDouble() - 0.5) * 2.0);
               }

               Vec3 dir = aim.subtract(this.getEyePosition());
               SmallFireball fireball = new SmallFireball(serverLevel, this.getX(), this.getY() + 1.5, this.getZ(), dir);
               fireball.setOwner(this);
               fireball.moveTo(this.getX(), this.getY() + 1.5, this.getZ(), this.getYRot(), this.getXRot());
               serverLevel.addFreshEntity(fireball);
            }
            this.fireballCooldown = switch (this.difficultyLevel) {
               case 0 -> 220;
               case 2 -> 120;
               default -> 160;
            };
         }

         if (target != null && this.summonCooldown <= 0) {
            int count = switch (this.difficultyLevel) {
               case 0 -> 1;
               case 2 -> 3;
               default -> 2;
            };

            for (int i = 0; i < count; i++) {
               StoneBlockEntity puppet = (StoneBlockEntity)SaEntityTypes.STONE_BLOCK.get().create(serverLevel);
               if (puppet != null) {
                  double ox = (this.random.nextDouble() - 0.5) * 4.0;
                  double oz = (this.random.nextDouble() - 0.5) * 4.0;
                  puppet.moveTo(this.getX() + ox, this.getY(), this.getZ() + oz, 0.0F, 0.0F);
                  serverLevel.addFreshEntity(puppet);
               }
            }
            this.summonCooldown = switch (this.difficultyLevel) {
               case 0 -> 300;
               case 2 -> 180;
               default -> 240;
            };
         }

         if (target != null && this.shockwaveCooldown <= 0) {
            double range = switch (this.difficultyLevel) {
               case 0 -> 2.5;
               case 2 -> 4.0;
               default -> 3.0;
            };

            float dmg = switch (this.difficultyLevel) {
               case 0 -> 2.5F;
               case 2 -> 6.0F;
               default -> 4.0F;
            };

            double lift = switch (this.difficultyLevel) {
               case 0 -> 0.5;
               case 2 -> 1.1;
               default -> 0.8;
            };

            for (Player player : serverLevel.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(range))) {
               if (!player.isCreative() && !player.isSpectator()) {
                  player.hurt(this.damageSources().mobAttack(this), dmg);
                  player.setDeltaMovement(player.getDeltaMovement().add(0.0, lift, 0.0));
                  player.hurtMarked = true;
                  player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 0), this);
               }
            }

            serverLevel.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.5, this.getZ(), 30, range, 0.2, range, 0.1);

            this.shockwaveCooldown = switch (this.difficultyLevel) {
               case 0 -> 260;
               case 2 -> 160;
               default -> 200;
            };
         }

         if (target != null && this.blinkCooldown <= 0 && !this.phaseTwo) {
            double distSqr = this.distanceToSqr(target);
            if (distSqr > 36.0 && distSqr < 256.0) {
               this.castBlinkStrike(serverLevel, target);

               this.blinkCooldown = switch (this.difficultyLevel) {
                  case 0 -> 300;
                  case 2 -> 180;
                  default -> 240;
               };
            }
         }

         if (this.phaseTwo && this.spikeCooldown <= 0 && target != null) {
            this.castDisintegrationSpikes(serverLevel, target);

            this.spikeCooldown = switch (this.difficultyLevel) {
               case 0 -> 320;
               case 2 -> 200;
               default -> 240;
            };
         }

         if (this.phaseTwo && target != null && this.rockfallCooldown <= 0) {
            this.castRockfall(serverLevel, target);

            this.rockfallCooldown = switch (this.difficultyLevel) {
               case 0 -> 360;
               case 2 -> 280;
               default -> 320;
            };
         }

         this.tickDisintegrationSpikes(serverLevel);
         this.tickRockfall(serverLevel);
      }
   }

   private void castBlinkStrike(ServerLevel level, LivingEntity target) {
      Vec3 look = target.getLookAngle();
      double bx = target.getX() - look.x * 2.0;
      double bz = target.getZ() - look.z * 2.0;
      double by = target.getY();
      BlockPos pos = BlockPos.containing(bx, by, bz);
      if (level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above())) {
         level.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1.0, this.getZ(), 20, 0.3, 0.3, 0.3, 0.1);
         this.teleportTo(bx, by, bz);
         level.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1.0, this.getZ(), 20, 0.3, 0.3, 0.3, 0.1);
         target.hurt(this.damageSources().mobAttack(this), (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE));

         int slowDur = switch (this.difficultyLevel) {
            case 0 -> 20;
            case 2 -> 60;
            default -> 40;
         };
         if (target instanceof Player p) {
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowDur, 0), this);
         }

         level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDERMAN_TELEPORT, this.getSoundSource(), 1.0F, 0.7F);
      }
   }

   private void castDisintegrationSpikes(ServerLevel level, LivingEntity target) {
      this.spikePositions.clear();
      this.spikeTimer = 0;
      BlockPos targetPos = target.blockPosition();

      int radius = switch (this.difficultyLevel) {
         case 0 -> 1;
         case 2 -> 3;
         default -> 2;
      };
      int radiusSq = radius * radius + radius;

      for (int x = -radius; x <= radius; x++) {
         for (int z = -radius; z <= radius; z++) {
            if (x * x + z * z <= radiusSq) {
               this.spikePositions.add(targetPos.offset(x, 0, z));
            }
         }
      }

      for (BlockPos pos : this.spikePositions) {
         level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 5, 0.2, 0.1, 0.2, 0.02);
      }

      level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.EVOKER_PREPARE_ATTACK, this.getSoundSource(), 1.0F, 0.5F);
   }

   private void tickDisintegrationSpikes(ServerLevel level) {
      if (!this.spikePositions.isEmpty()) {
         this.spikeTimer++;
         if (this.spikeTimer >= 20) {
            for (BlockPos pos : this.spikePositions) {
               level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 10, 0.1, 0.5, 0.1, 0.1);
               level.sendParticles(ParticleTypes.DRAGON_BREATH, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 5, 0.2, 0.5, 0.2, 0.05);
            }
            float dmg = switch (this.difficultyLevel) {
               case 0 -> 4.0F;
               case 2 -> 10.0F;
               default -> 8.0F;
            };

            int witherAmp = switch (this.difficultyLevel) {
               case 0 -> 0;
               case 2 -> 2;
               default -> 1;
            };

            int witherDur = switch (this.difficultyLevel) {
               case 0 -> 40;
               case 2 -> 100;
               default -> 60;
            };
            Vec3 center = Vec3.ZERO;
            if (!this.spikePositions.isEmpty()) {
               double sx = 0.0;
               double sy = 0.0;
               double sz = 0.0;

               for (BlockPos p : this.spikePositions) {
                  sx += p.getX() + 0.5;
                  sy += p.getY() + 0.5;
                  sz += p.getZ() + 0.5;
               }

               center = new Vec3(sx / this.spikePositions.size(), sy / this.spikePositions.size(), sz / this.spikePositions.size());
            }

            AABB searchBox = new AABB(center.x - 8.0, center.y - 2.0, center.z - 8.0, center.x + 8.0, center.y + 3.0, center.z + 8.0);

            for (Player player : level.getEntitiesOfClass(Player.class, searchBox)) {
               if (!player.isCreative() && !player.isSpectator()) {
                  AABB playerBox = player.getBoundingBox().inflate(0.5, 2.0, 0.5);
                  boolean hit = this.spikePositions
                     .stream()
                     .anyMatch(pos -> playerBox.intersects(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1));
                  if (hit) {
                     player.hurt(this.damageSources().mobAttack(this), dmg);
                     player.addEffect(new MobEffectInstance(MobEffects.WITHER, witherDur, witherAmp), this);
                  }
               }
            }

            level.playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)SoundEvents.GENERIC_EXPLODE.value(), this.getSoundSource(), 1.0F, 0.8F);
            this.spikePositions.clear();
         }
      }
   }

   private void castRockfall(ServerLevel level, LivingEntity target) {
      int count = switch (this.difficultyLevel) {
         case 0 -> 3;
         case 2 -> 6;
         default -> 4;
      };

      for (int i = 0; i < count; i++) {
         double dx = target.getX() + (this.random.nextDouble() - 0.5) * 6.0;
         double dz = target.getZ() + (this.random.nextDouble() - 0.5) * 6.0;
         double dy = target.getY() + 10.0 + this.random.nextDouble() * 4.0;
         this.rockfallEntries.add(new SpireRemnantEntity.RockfallEntry(new Vec3(dx, dy, dz), 20));
      }

      level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WARDEN_SONIC_CHARGE, this.getSoundSource(), 1.0F, 0.6F);
   }

   private void tickRockfall(ServerLevel level) {
      if (!this.rockfallEntries.isEmpty()) {
         Iterator<SpireRemnantEntity.RockfallEntry> it = this.rockfallEntries.iterator();

         while (it.hasNext()) {
            SpireRemnantEntity.RockfallEntry entry = it.next();
            entry.ticksLeft--;
            level.sendParticles(
               new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.STONE.defaultBlockState()),
               entry.pos.x,
               entry.pos.y,
               entry.pos.z,
               4,
               0.2,
               0.2,
               0.2,
               0.05
            );
            if (entry.ticksLeft <= 0) {
               float dmg = switch (this.difficultyLevel) {
                  case 0 -> 3.0F;
                  case 2 -> 7.0F;
                  default -> 5.0F;
               };

               for (Player player : level.getEntitiesOfClass(
                  Player.class, new AABB(entry.pos.x - 1.5, entry.pos.y - 0.5, entry.pos.z - 1.5, entry.pos.x + 1.5, entry.pos.y + 2.0, entry.pos.z + 1.5)
               )) {
                  if (!player.isCreative() && !player.isSpectator()) {
                     player.hurt(this.damageSources().mobAttack(this), dmg);
                  }
               }

               level.sendParticles(ParticleTypes.EXPLOSION, entry.pos.x, entry.pos.y, entry.pos.z, 1, 0.0, 0.0, 0.0, 0.0);
               level.playSound(null, entry.pos.x, entry.pos.y, entry.pos.z, SoundEvents.STONE_BREAK, this.getSoundSource(), 1.0F, 0.8F);
               it.remove();
            }
         }
      }
   }

   private void enterPhaseTwo(ServerLevel level) {
      this.phaseTwo = true;
      this.applyDifficultyAttributes();

      for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0))) {
         player.sendSystemMessage(Component.literal("§5高塔余裔进入狂暴阶段"));
      }

      level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITHER_SPAWN, this.getSoundSource(), 1.0F, 1.0F);

      for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(4.0))) {
         Vec3 push = player.position().subtract(this.position()).normalize().scale(1.2);
         player.setDeltaMovement(player.getDeltaMovement().add(push.x, 0.6, push.z));
         player.hurtMarked = true;
      }

      level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.0, this.getZ(), 3, 1.0, 0.5, 1.0, 0.0);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.phaseTwo) {
         amount *= 1.0F - this.getPhaseTwoDamageReduction();
      }

      return super.hurt(source, amount);
   }

   public void die(DamageSource source) {
      super.die(source);
      this.bossEvent.removeAllPlayers();
   }

   protected SoundEvent getAmbientSound() {
      return null;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.STONE_HIT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.STONE_BREAK;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("PhaseTwo", this.phaseTwo);
      tag.putInt("FireballCooldown", this.fireballCooldown);
      tag.putInt("SummonCooldown", this.summonCooldown);
      tag.putInt("ShockwaveCooldown", this.shockwaveCooldown);
      tag.putInt("SpikeCooldown", this.spikeCooldown);
      tag.putInt("BlinkCooldown", this.blinkCooldown);
      tag.putInt("RockfallCooldown", this.rockfallCooldown);
      tag.putInt("DifficultyLevel", this.difficultyLevel);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      if (tag.contains("DifficultyLevel")) {
         this.difficultyLevel = Mth.clamp(tag.getInt("DifficultyLevel"), 0, 2);
      }

      this.phaseTwo = tag.getBoolean("PhaseTwo");
      this.applyDifficultyAttributes();
      super.readAdditionalSaveData(tag);
      this.fireballCooldown = tag.getInt("FireballCooldown");
      this.summonCooldown = tag.getInt("SummonCooldown");
      this.shockwaveCooldown = tag.getInt("ShockwaveCooldown");
      this.spikeCooldown = tag.getInt("SpikeCooldown");
      this.blinkCooldown = tag.getInt("BlinkCooldown");
      this.rockfallCooldown = tag.getInt("RockfallCooldown");
   }

   private static class RockfallEntry {
      final Vec3 pos;
      int ticksLeft;

      RockfallEntry(Vec3 pos, int ticksLeft) {
         this.pos = pos;
         this.ticksLeft = ticksLeft;
      }
   }
}
