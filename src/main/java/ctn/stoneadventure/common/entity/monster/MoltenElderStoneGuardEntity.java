package ctn.stoneadventure.common.entity.monster;

import ctn.stoneadventure.init.SaSoundEvents;
import ctn.stonecraft.init.ScItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments.Mutable;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class MoltenElderStoneGuardEntity extends Zombie {
   private int difficultyLevel = 1;

   public MoltenElderStoneGuardEntity(EntityType<? extends Zombie> type, Level level) {
      super(type, level);
   }

   public static Builder createAttributes() {
      return Zombie.createAttributes()
         .add(Attributes.MAX_HEALTH, 24.0)
         .add(Attributes.ATTACK_DAMAGE, 6.0)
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
            case 0 -> 160;
            case 2 -> 500;
            default -> 400;
         };

         int amplifier = switch (this.difficultyLevel) {
            case 2 -> 1;
            default -> 0;
         };
         living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, amplifier), this);
      }

      return hit;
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
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(24.0 * healthMul);
      this.setHealth((float)(24.0 * healthMul));
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(6.0 * dmgMul);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.3 * speedMul);
      this.equipRandomSword();
      return data;
   }

   private void equipRandomSword() {
      int roll = this.random.nextInt(7);

      int adjusted = switch (this.difficultyLevel) {
         case 0 -> Math.min(6, roll + 2);
         case 2 -> Math.max(0, roll - 2);
         default -> roll;
      };
      ItemStack sword;
      float enchantChance;
      if (adjusted < 4) {
         sword = new ItemStack((ItemLike)ScItems.COMPRESSED_STONE_SWORD_LV1.get());

         enchantChance = switch (this.difficultyLevel) {
            case 0 -> 0.08F;
            case 2 -> 0.3F;
            default -> 0.15F;
         };
      } else if (adjusted < 6) {
         sword = new ItemStack((ItemLike)ScItems.COMPRESSED_STONE_SWORD_LV2.get());

         enchantChance = switch (this.difficultyLevel) {
            case 0 -> 0.03F;
            case 2 -> 0.2F;
            default -> 0.05F;
         };
      } else {
         sword = new ItemStack((ItemLike)ScItems.COMPRESSED_STONE_SWORD_LV3.get());

         enchantChance = switch (this.difficultyLevel) {
            case 0 -> 0.0F;
            case 2 -> 0.1F;
            default -> 0.01F;
         };
      }

      this.enchantEquipment(sword, enchantChance);
      this.setItemSlot(EquipmentSlot.MAINHAND, sword);
      this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
   }

   private void enchantEquipment(ItemStack stack, float chance) {
      if (!(this.random.nextFloat() >= chance)) {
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
   }

   public boolean canPickUpLoot() {
      return true;
   }

   public boolean wantsToPickUp(ItemStack stack) {
      Item item = stack.getItem();
      if (!(item instanceof SwordItem) && !(item instanceof ArmorItem)) {
         return false;
      } else {
         EquipmentSlot slot = this.getSlotForItem(stack);
         ItemStack current = this.getItemBySlot(slot);

         int threshold = switch (this.difficultyLevel) {
            case 0 -> 30;
            case 2 -> 0;
            default -> 10;
         };
         return this.getEquipmentScore(stack) > this.getEquipmentScore(current) + threshold;
      }
   }

   protected void pickUpItem(ItemEntity itemEntity) {
      ItemStack stack = itemEntity.getItem();
      EquipmentSlot slot = this.getSlotForItem(stack);
      this.onItemPickup(itemEntity);
      this.take(itemEntity, stack.getCount());
      ItemStack old = this.getItemBySlot(slot);
      if (!old.isEmpty()) {
         this.spawnAtLocation(old);
      }

      this.setItemSlot(slot, stack.copy());
      this.setDropChance(slot, 0.0F);
      itemEntity.discard();
   }

   private EquipmentSlot getSlotForItem(ItemStack stack) {
      return stack.getItem() instanceof ArmorItem armor ? armor.getEquipmentSlot() : EquipmentSlot.MAINHAND;
   }

   private int getEquipmentScore(ItemStack stack) {
      if (stack.isEmpty()) {
         return 0;
      } else {
         Item item = stack.getItem();
         if (item == Items.NETHERITE_SWORD) {
            return 200;
         } else if (item == Items.DIAMOND_SWORD) {
            return 190;
         } else if (item == Items.IRON_SWORD) {
            return 180;
         } else if (item == Items.STONE_SWORD) {
            return 170;
         } else if (item == Items.GOLDEN_SWORD) {
            return 160;
         } else if (item == Items.WOODEN_SWORD) {
            return 150;
         } else if (item == ScItems.COMPRESSED_STONE_SWORD_LV5.get()) {
            return 300;
         } else if (item == ScItems.COMPRESSED_STONE_SWORD_LV4.get()) {
            return 290;
         } else if (item == ScItems.COMPRESSED_STONE_SWORD_LV3.get()) {
            return 280;
         } else if (item == ScItems.COMPRESSED_STONE_SWORD_LV2.get()) {
            return 270;
         } else if (item == ScItems.COMPRESSED_STONE_SWORD_LV1.get()) {
            return 260;
         } else if (item == Items.NETHERITE_HELMET) {
            return 200;
         } else if (item == Items.DIAMOND_HELMET) {
            return 190;
         } else if (item == Items.IRON_HELMET) {
            return 180;
         } else if (item == Items.CHAINMAIL_HELMET) {
            return 170;
         } else if (item == Items.GOLDEN_HELMET) {
            return 160;
         } else if (item == Items.LEATHER_HELMET) {
            return 150;
         } else if (item == Items.TURTLE_HELMET) {
            return 140;
         } else if (item == Items.PLAYER_HEAD || item == Items.SKELETON_SKULL || item == Items.ZOMBIE_HEAD || item == Items.CREEPER_HEAD) {
            return 130;
         } else if (item == Items.CARVED_PUMPKIN) {
            return 120;
         } else if (item == Items.NETHERITE_CHESTPLATE) {
            return 200;
         } else if (item == Items.DIAMOND_CHESTPLATE) {
            return 190;
         } else if (item == Items.IRON_CHESTPLATE) {
            return 180;
         } else if (item == Items.CHAINMAIL_CHESTPLATE) {
            return 170;
         } else if (item == Items.GOLDEN_CHESTPLATE) {
            return 160;
         } else if (item == Items.LEATHER_CHESTPLATE) {
            return 150;
         } else if (item == Items.NETHERITE_LEGGINGS) {
            return 200;
         } else if (item == Items.DIAMOND_LEGGINGS) {
            return 190;
         } else if (item == Items.IRON_LEGGINGS) {
            return 180;
         } else if (item == Items.CHAINMAIL_LEGGINGS) {
            return 170;
         } else if (item == Items.GOLDEN_LEGGINGS) {
            return 160;
         } else if (item == Items.LEATHER_LEGGINGS) {
            return 150;
         } else if (item == ScItems.COMPRESSED_STONE_BOOTS_LV5.get()) {
            return 300;
         } else if (item == ScItems.COMPRESSED_STONE_BOOTS_LV4.get()) {
            return 290;
         } else if (item == ScItems.COMPRESSED_STONE_BOOTS_LV3.get()) {
            return 280;
         } else if (item == ScItems.COMPRESSED_STONE_BOOTS_LV2.get()) {
            return 270;
         } else if (item == ScItems.COMPRESSED_STONE_BOOTS_LV1.get()) {
            return 260;
         } else if (item == ScItems.STONE_BOOTS.get()) {
            return 250;
         } else if (item == Items.NETHERITE_BOOTS) {
            return 200;
         } else if (item == Items.DIAMOND_BOOTS) {
            return 190;
         } else if (item == Items.IRON_BOOTS) {
            return 180;
         } else if (item == Items.CHAINMAIL_BOOTS) {
            return 170;
         } else if (item == Items.GOLDEN_BOOTS) {
            return 160;
         } else {
            return item == Items.LEATHER_BOOTS ? 150 : 0;
         }
      }
   }

   public static boolean checkMoltenElderStoneGuardSpawnRules(
      EntityType<MoltenElderStoneGuardEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
   ) {
      Difficulty diff = level.getDifficulty();

      int maxLight = switch (diff) {
         case EASY -> 5;
         case NORMAL -> 7;
         case HARD -> 9;
         default -> 7;
      };
      return level.getRawBrightness(pos, 0) > maxLight ? false : checkMobSpawnRules(type, level, spawnType, pos, random);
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
}
