package ctn.stoneadventure.common.entity.animal;

import ctn.stonecraft.init.ScItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class StoneVendorEntity extends Monster implements Merchant {
   private boolean isAngry = false;
   private int despawnTimer = 0;
   private MerchantOffers offers;
   private Player tradingPlayer;

   public StoneVendorEntity(EntityType<? extends Monster> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 36.0)
         .add(Attributes.MOVEMENT_SPEED, 0.4)
         .add(Attributes.ATTACK_DAMAGE, 5.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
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
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(36.0 * healthMul);
      this.setHealth((float)(36.0 * healthMul));
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(5.0 * dmgMul);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.4 * speedMul);
      return data;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false) {
         public boolean canUse() {
            return StoneVendorEntity.this.isAngry && this.mob.getTarget() != null;
         }
      });
      this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.4));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
         public void start() {
            super.start();
            StoneVendorEntity.this.becomeAngry();
         }
      });
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Player>(this, Player.class, true) {
         public boolean canUse() {
            return StoneVendorEntity.this.isAngry && super.canUse();
         }

         protected boolean canAttack(@Nullable LivingEntity target, TargetingConditions conditions) {
            return !(target instanceof Player player && (player.isCreative() || player.isSpectator())) ? super.canAttack(target, conditions) : false;
         }
      });
   }

   public boolean hurt(DamageSource source, float amount) {
      boolean damaged = super.hurt(source, amount);
      if (damaged && !this.level().isClientSide) {
         this.becomeAngry();
         if (source.getEntity() instanceof LivingEntity attacker) {
            if (attacker instanceof Player player && (player.isCreative() || player.isSpectator())) {
               return damaged;
            }

            this.setTarget(attacker);
         }
      }

      return damaged;
   }

   private void becomeAngry() {
      if (!this.isAngry) {
         this.isAngry = true;
         if (this.tradingPlayer != null) {
            this.tradingPlayer.closeContainer();
            this.tradingPlayer = null;
         }
      }
   }

   public boolean doHurtTarget(Entity target) {
      boolean hit = super.doHurtTarget(target);
      if (hit && target instanceof LivingEntity living && this.isAngry) {
         living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 0), this);
      }

      return hit;
   }

   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (this.isAngry) {
         return InteractionResult.PASS;
      } else {
         if (!this.level().isClientSide) {
            this.setTradingPlayer(player);
            this.openTradingScreen(player, this.getDisplayName(), 0);
         }

         return InteractionResult.sidedSuccess(this.level().isClientSide);
      }
   }

   public void setTradingPlayer(@Nullable Player player) {
      this.tradingPlayer = player;
   }

   @Nullable
   public Player getTradingPlayer() {
      return this.tradingPlayer;
   }

   public MerchantOffers getOffers() {
      if (this.offers == null) {
         this.offers = new MerchantOffers();
         this.updateTrades();
      }

      return this.offers;
   }

   public void overrideOffers(MerchantOffers offers) {
      this.offers = offers;
   }

   public void notifyTrade(MerchantOffer offer) {
      offer.increaseUses();
   }

   public void notifyTradeUpdated(ItemStack stack) {
   }

   public boolean isClientSide() {
      return this.level().isClientSide;
   }

   public int getVillagerXp() {
      return 0;
   }

   public void overrideXp(int xp) {
   }

   public boolean showProgressBar() {
      return false;
   }

   public SoundEvent getNotifyTradeSound() {
      return null;
   }

   private void updateTrades() {
      MerchantOffers offers = this.getOffers();
      offers.clear();
      offers.add(new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 5), new ItemStack(Items.IRON_INGOT, 1), 22, 2, 0.05F));
      offers.add(new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 64), new ItemStack(Items.EMERALD, 1), 3, 10, 0.05F));
      offers.add(new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 32), new ItemStack(Items.DIAMOND, 1), 8, 5, 0.05F));
      offers.add(new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 64), new ItemStack(Items.NETHERITE_INGOT, 1), 4, 10, 0.05F));
      offers.add(new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 4), new ItemStack(Items.GOLD_INGOT, 1), 22, 2, 0.05F));
      offers.add(new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 1), new ItemStack(Items.LAPIS_LAZULI, 2), 22, 4, 0.05F));
      offers.add(new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 1), new ItemStack(Items.COAL, 2), 22, 1, 0.05F));
      offers.add(new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 2), new ItemStack(Items.REDSTONE, 10), 22, 2, 0.05F));
      offers.add(new MerchantOffer(new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 4), new ItemStack((ItemLike)ScItems.STONE_BREAD.get(), 8), 64, 5, 0.05F));
      offers.add(
         new MerchantOffer(
            new ItemCost((ItemLike)ScItems.STONE_COIN.get(), 32), new ItemStack((ItemLike)ScItems.COMPRESSED_STONE_PICKAXE_LV2.get(), 1), 3, 30, 0.05F
         )
      );
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         if (!this.isAngry) {
            this.despawnTimer++;
            if (this.despawnTimer >= 2400 + this.random.nextInt(1200)) {
               this.discard();
            }
         }

         if (this.isAngry && this.getTarget() != null) {
            if (this.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) {
               this.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
            }
         } else if (!this.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) {
            this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
         }
      }
   }

   public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
      return level.getRawBrightness(this.blockPosition(), 0) > 7 ? false : super.checkSpawnRules(level, spawnType);
   }

   protected SoundEvent getAmbientSound() {
      return null;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return null;
   }

   protected SoundEvent getDeathSound() {
      return null;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("IsAngry", this.isAngry);
      tag.putInt("DespawnTimer", this.despawnTimer);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.isAngry = tag.getBoolean("IsAngry");
      this.despawnTimer = tag.getInt("DespawnTimer");
   }
}
