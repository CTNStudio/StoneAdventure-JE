package ctn.stoneadventure.common.entity.projectile;

import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class BurstingCoreEntity extends ThrowableItemProjectile {
   public BurstingCoreEntity(EntityType<? extends BurstingCoreEntity> type, Level level) {
      super(type, level);
   }

   public BurstingCoreEntity(Level level, LivingEntity shooter) {
      super(SaEntityTypes.BURSTING_CORE.get(), shooter, level);
   }

   protected Item getDefaultItem() {
      return (Item)SaItems.BURSTING_CORE.get();
   }

   protected void onHitBlock(BlockHitResult result) {
      super.onHitBlock(result);
      if (!this.level().isClientSide) {
         this.level().explode(this, this.getX(), this.getY(), this.getZ(), 2.0F, false, ExplosionInteraction.BLOCK);
         this.discard();
      }
   }

   protected void onHitEntity(EntityHitResult result) {
      super.onHitEntity(result);
      result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), 1.0F);
   }
}
