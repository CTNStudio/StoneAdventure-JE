package ctn.stoneadventure.common.entity.animal;

import ctn.stoneadventure.init.SaItems;
import ctn.stonecraft.init.ScItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class WanderingCollectorEntity extends WanderingTrader {
   private boolean isAngry = false;

   public WanderingCollectorEntity(EntityType<? extends WanderingTrader> type, Level level) {
      super(type, level);
   }

   public static Builder createAttributes() {
      return WanderingTrader.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.ATTACK_DAMAGE, 4.0);
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData spawnData) {
      SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
      int players = level.getLevel().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0), p -> !p.isSpectator() && !p.isCreative()).size();
      int diffLevel = 1;
      if (level.getDifficulty() == Difficulty.EASY) {
         diffLevel = 0;
      } else if (level.getDifficulty() == Difficulty.HARD || players >= 3) {
         diffLevel = 2;
      }
      double healthMul = switch (diffLevel) {
         case 0 -> 0.6;
         case 2 -> 1.5;
         default -> 1.0;
      };

      double dmgMul = switch (diffLevel) {
         case 0 -> 0.7;
         case 2 -> 1.4;
         default -> 1.0;
      };

      double speedMul = switch (diffLevel) {
         case 0 -> 0.9;
         case 2 -> 1.1;
         default -> 1.0;
      };
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0 * healthMul);
      this.setHealth((float)(20.0 * healthMul));
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(4.0 * dmgMul);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.5 * speedMul);
      return data;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(1, new PanicGoal(this, 0.6));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.65, false) {
         public boolean canUse() {
            return WanderingCollectorEntity.this.isAngry && super.canUse();
         }
      });
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
         public void start() {
            super.start();
            WanderingCollectorEntity.this.becomeAngry();
         }
      });
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Player>(this, Player.class, true) {
         public boolean canUse() {
            return WanderingCollectorEntity.this.isAngry && super.canUse();
         }
      });
   }

   private void becomeAngry() {
      if (!this.isAngry) {
         this.isAngry = true;
         this.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
         this.setTradingPlayer(null);
      }
   }

   protected void updateTrades() {
      if (!this.isAngry) {
         MerchantOffers offers = this.getOffers();
         boolean isSpecial = this.getRandom().nextFloat() < 0.3F;
         if (!isSpecial) {
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)SaItems.HEAD_DEBRIS.get(), 1), new ItemStack((ItemLike)ScItems.STONE_COIN.get(), 1), 8, 6, 0.05F)
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)SaItems.HEAD_SHARD.get(), 1), new ItemStack((ItemLike)ScItems.STONE_COIN.get(), 2), 12, 3, 0.05F)
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)SaItems.BUDDING_STONE.get(), 1), new ItemStack((ItemLike)ScItems.STONE_COIN.get(), 1), 12, 3, 0.05F)
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)SaItems.VEILED_STONE.get(), 1), new ItemStack((ItemLike)ScItems.STONE_COIN.get(), 1), 12, 3, 0.05F)
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)SaItems.WITHERED_STONE.get(), 1), new ItemStack((ItemLike)ScItems.STONE_COIN.get(), 2), 12, 3, 0.05F)
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_ARROW.get(), 16), new ItemStack((ItemLike)ScItems.STONE_COIN.get(), 1), 32, 2, 0.05F)
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)SaItems.STONE_TEAR.get(), 1), new ItemStack((ItemLike)ScItems.STONE_COIN.get(), 1), 10, 4, 0.05F)
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)SaItems.BURSTING_CORE.get(), 1), new ItemStack((ItemLike)ScItems.STONE_COIN.get(), 2), 8, 5, 0.05F)
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)SaItems.LAVATIC_REMAINS.get(), 2), new ItemStack((ItemLike)ScItems.STONE_COIN.get(), 1), 10, 4, 0.05F)
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)SaItems.WITHERED_REMAINS.get(), 2), new ItemStack((ItemLike)ScItems.STONE_COIN.get(), 1), 12, 3, 0.05F)
            );
            offers.add(
               new MerchantOffer(
                  new ItemCost((ItemLike)SaItems.OILY_WITHERED_REMAINS.get(), 1), new ItemStack((ItemLike)ScItems.STONE_COIN.get(), 4), 3, 10, 0.05F
               )
            );
         } else {
            offers.add(new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 32), new ItemStack(Items.EMERALD, 1), 16, 10, 0.05F));
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 1), new ItemStack((ItemLike)ScItems.STONE_ARROW.get(), 16), 6, 2, 0.05F)
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 1), new ItemStack((ItemLike)ScItems.STONE_NUGGET.get(), 32), 6, 2, 0.05F)
            );
            offers.add(
               new MerchantOffer(
                  new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 32), new ItemStack((ItemLike)ScItems.COMPRESSED_STONE_PICKAXE_LV3.get(), 1), 4, 5, 0.05F
               )
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 2), new ItemStack((ItemLike)SaItems.HEAD_SHARD.get(), 1), 4, 4, 0.05F)
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 2), new ItemStack((ItemLike)SaItems.BUDDING_STONE.get(), 1), 4, 4, 0.05F)
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 2), new ItemStack((ItemLike)SaItems.VEILED_STONE.get(), 1), 4, 4, 0.05F)
            );
            offers.add(
               new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 3), new ItemStack((ItemLike)SaItems.BURSTING_CORE.get(), 1), 3, 6, 0.05F)
            );
         }
      }
   }

   public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
      if (level.getRawBrightness(this.blockPosition(), 0) < 12) {
         return false;
      } else {
         Player nearestPlayer = level.getNearestPlayer(this, 128.0);
         if (nearestPlayer == null) {
            return false;
         } else {
            double distSq = nearestPlayer.distanceToSqr(this.getX(), this.getY(), this.getZ());
            return !(distSq < 2304.0) && !(distSq > 16384.0) ? super.checkSpawnRules(level, spawnType) : false;
         }
      }
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.WANDERING_TRADER_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.WANDERING_TRADER_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.WANDERING_TRADER_DEATH;
   }
}
