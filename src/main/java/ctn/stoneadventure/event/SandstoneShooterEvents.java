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

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class SandstoneShooterEvents {
   @SubscribeEvent
   public static void onProjectileImpact(ProjectileImpactEvent event) {
      if (event.getProjectile() instanceof AbstractArrow arrow) {
         if (event.getRayTraceResult() instanceof EntityHitResult hit) {
            if (hit.getEntity() instanceof LivingEntity target) {
               if (arrow.getOwner() instanceof SandstoneShooterEntity) {
                  target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 0), arrow);
               }
            }
         }
      }
   }
}
