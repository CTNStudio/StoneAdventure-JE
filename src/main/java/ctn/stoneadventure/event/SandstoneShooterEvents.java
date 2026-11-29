package ctn.stoneadventure.event;

import ctn.stoneadventure.common.entity.monster.SandstoneShooterEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@EventBusSubscriber(
	modid = SA_ID
)
public class SandstoneShooterEvents {
	/** 砂岩射手射出的箭命中生物时附加 10 秒饥饿。 */
	@SubscribeEvent
	public static void onProjectileImpact(ProjectileImpactEvent event) {
		if (!(event.getProjectile() instanceof AbstractArrow arrow)) {
			return;
		}
		if (!(event.getRayTraceResult() instanceof EntityHitResult hit)) {
			return;
		}
		if (!(hit.getEntity() instanceof LivingEntity target)) {
			return;
		}
		if (arrow.getOwner() instanceof SandstoneShooterEntity) {
			target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 0), arrow);
		}
	}
}
