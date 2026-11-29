package ctn.stoneadventure.common.entity.monster;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class AbyssWormEntity extends Monster {
   private static final double SCULK_SPEED_BOOST = 0.045;

   public AbyssWormEntity(EntityType<? extends AbyssWormEntity> type, Level level) {
      super(type, level);
      this.xpReward = 8;
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 32.0)
         .add(Attributes.ARMOR, 6.0)
         .add(Attributes.ATTACK_DAMAGE, 5.0)
         .add(Attributes.MOVEMENT_SPEED, 0.3)
         .add(Attributes.FOLLOW_RANGE, 24.0)
         .add(Attributes.STEP_HEIGHT, 0.6);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15, true));
      this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
   }

   protected void customServerAiStep() {
      super.customServerAiStep();
      BlockState below = this.level().getBlockState(this.blockPosition().below());
      boolean onSculk = below.is(Blocks.SCULK) || below.is(Blocks.SCULK_VEIN) || below.is(Blocks.SCULK_CATALYST) || below.is(Blocks.SCULK_SHRIEKER);
      if (this.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
         double base = 0.3;
         this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(onSculk ? base + 0.045 : base);
      }
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.SILVERFISH_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.SILVERFISH_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.SILVERFISH_DEATH;
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(SoundEvents.SILVERFISH_STEP, 0.45F, 1.4F);
   }

   protected float getSoundVolume() {
      return 0.7F;
   }

   public boolean isPreventingPlayerRest(Player player) {
      return true;
   }

   public static boolean checkSpawnRules(EntityType<AbyssWormEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
      if (spawnType != MobSpawnType.SPAWN_EGG
         && spawnType != MobSpawnType.COMMAND
         && spawnType != MobSpawnType.SPAWNER
         && spawnType != MobSpawnType.TRIAL_SPAWNER) {
         if (pos.getY() <= 0 && level.getRawBrightness(pos, 0) <= 4) {
            BlockState below = level.getBlockState(pos.below());
            boolean abyssGround = below.is(Blocks.DEEPSLATE)
               || below.is(Blocks.SCULK)
               || below.is(Blocks.SCULK_CATALYST)
               || below.is(Blocks.SCULK_SHRIEKER)
               || below.is(Blocks.COBBLED_DEEPSLATE)
               || below.is(Blocks.DEEPSLATE_TILES);
            return abyssGround && Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random);
         } else {
            return false;
         }
      } else {
         return true;
      }
   }
}
