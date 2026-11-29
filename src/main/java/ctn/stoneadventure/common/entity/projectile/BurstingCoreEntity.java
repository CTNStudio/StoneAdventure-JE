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

	@Override
	protected Item getDefaultItem() {
		return SaItems.BURSTING_CORE.get();
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		if (!level().isClientSide) {
			level().explode(this, getX(), getY(), getZ(), 2.0F, false, ExplosionInteraction.BLOCK);
			discard();
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		result.getEntity().hurt(damageSources().thrown(this, getOwner()), 1.0F);
	}
}
