package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaSoundEvents;
import ctn.stonecraft.init.ScItems;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments.Mutable;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class DeepslateStoneShooterEntity extends AbstractSkeleton {
   private int moltenTimer = 0;
   private static final int MOLTEN_CONVERSION_TIME = 100;
   private int difficultyLevel = 1;
   private float arrowBaseDamage = 8.0F;

   public DeepslateStoneShooterEntity(EntityType<? extends AbstractSkeleton> type, Level level) {
      super(type, level);
      this.xpReward = 30;
   }

   public static Builder createAttributes() {
      return AbstractSkeleton.createAttributes()
         .add(Attributes.MAX_HEALTH, 46.0)
         .add(Attributes.MOVEMENT_SPEED, 0.2)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
         .add(Attributes.FOLLOW_RANGE, 16.0);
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

      double speedMul = switch (this.difficultyLevel) {
         case 0 -> 0.9;
         case 2 -> 1.1;
         default -> 1.0;
      };

      double followBonus = switch (this.difficultyLevel) {
         case 0 -> -4.0;
         case 2 -> 8.0;
         default -> 0.0;
      };
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(46.0 * healthMul);
      this.setHealth((float)(46.0 * healthMul));
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.2 * speedMul);
      this.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(16.0 + followBonus);
      ItemStack bow = new ItemStack(Items.BOW);

      float enchantChance = switch (this.difficultyLevel) {
         case 0 -> 0.15F;
         case 2 -> 0.45F;
         default -> 0.25F;
      };
      if (this.random.nextFloat() < enchantChance) {
         this.enchantEquipment(bow);
      }

      this.setItemSlot(EquipmentSlot.MAINHAND, bow);
      this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);

      this.arrowBaseDamage = switch (this.difficultyLevel) {
         case 0 -> 5.0F;
         case 2 -> 11.0F;
         default -> 8.0F;
      };
      return data;
   }

   private void enchantEquipment(ItemStack stack) {
      if (this.level() instanceof ServerLevel serverLevel) {
         Registry<Enchantment> enchantmentRegistry = serverLevel.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
         List<Reference<Enchantment>> available = enchantmentRegistry.holders().filter(holderx -> ((Enchantment)holderx.value()).canEnchant(stack)).toList();
         if (!available.isEmpty()) {
            int count = switch (this.difficultyLevel) {
               case 0 -> 1;
               case 2 -> 2 + this.random.nextInt(2);
               default -> 1 + this.random.nextInt(2);
            };
            Mutable mutable = new Mutable(ItemEnchantments.EMPTY);

            for (int i = 0; i < count; i++) {
               Reference<Enchantment> holder = available.get(this.random.nextInt(available.size()));
               int maxLevel = ((Enchantment)holder.value()).getMaxLevel();

               int levelCap = switch (this.difficultyLevel) {
                  case 0 -> Math.max(1, maxLevel / 2);
                  default -> maxLevel;
               };
               int level = 1 + this.random.nextInt(levelCap);
               mutable.set(holder, level);
            }

            EnchantmentHelper.setEnchantments(stack, mutable.toImmutable());
         }
      }
   }

   public ItemStack getProjectile(ItemStack weapon) {
      return new ItemStack((ItemLike)ScItems.STONE_ARROW.get());
   }

   protected AbstractArrow getArrow(ItemStack arrow, float velocity, @Nullable ItemStack weapon) {
      AbstractArrow abstractArrow = super.getArrow(arrow, velocity, weapon);
      abstractArrow.setBaseDamage(this.arrowBaseDamage);
      return abstractArrow;
   }

   public boolean doHurtTarget(Entity target) {
      boolean hit = super.doHurtTarget(target);
      if (hit && target instanceof LivingEntity living) {
         int duration = switch (this.difficultyLevel) {
            case 0 -> 120;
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

   public boolean isBaby() {
      return false;
   }

   public void setBaby(boolean baby) {
   }

   public boolean isSunBurnTick() {
      return false;
   }

   protected int getBaseExperienceReward() {
      return switch (this.difficultyLevel) {
         case 0 -> 20;
         case 2 -> 45;
         default -> 30;
      };
   }

   protected SoundEvent getStepSound() {
      return SaSoundEvents.DEEPSLATE_SHOOTER_STEP.get();
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SaSoundEvents.DEEPSLATE_SHOOTER_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SaSoundEvents.DEEPSLATE_SHOOTER_DEATH.get();
   }

   public void tick() {
      super.tick();
      if (this.level() instanceof ServerLevel serverLevel) {
         if (!this.isOnFire() && serverLevel.dimension() != Level.NETHER) {
            this.moltenTimer = 0;
         } else {
            this.moltenTimer++;

            if (this.moltenTimer >= switch (this.difficultyLevel) {
               case 0 -> 140;
               case 2 -> 75;
               default -> 100;
            }) {
               this.convertToMolten(serverLevel);
               return;
            }
         }

         if (this.isInLava()) {
            float lavaDamage = switch (this.difficultyLevel) {
               case 0 -> 6.0F;
               case 2 -> 2.0F;
               default -> 4.0F;
            };
            this.hurt(this.damageSources().lava(), lavaDamage);
         }
      }
   }

   private void convertToMolten(ServerLevel level) {
      MoltenStoneShooterEntity molten = (MoltenStoneShooterEntity)SaEntityTypes.MOLTEN_STONE_SHOOTER.get().create(level);
      if (molten != null) {
         this.copyStateTo(molten);
         level.playSound(null, this.getX(), this.getY(), this.getZ(), SaSoundEvents.STONE_TRANSFORM.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
         level.addFreshEntity(molten);
         this.discard();
      }
   }

   private void copyStateTo(MoltenStoneShooterEntity newEntity) {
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
            newEntity.setItemSlot(slot, stack.copy());
            this.setItemSlot(slot, ItemStack.EMPTY);
         }
      }
   }
}
