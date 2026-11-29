package ctn.stoneadventure.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class SaBleedingEffect extends MobEffect {
   public SaBleedingEffect() {
      super(MobEffectCategory.HARMFUL, 9109504);
   }

   public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
      return tickCount % 20 == 0;
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      if (entity.level().isClientSide) {
         return true;
      } else {
         int level = amplifier + 1;
         float damage;
         if (level < 2) {
            damage = level;
         } else {
            damage = Math.max(1.0F, (float)Math.floor(3.0F + entity.getMaxHealth() * 0.01F));
         }

         entity.hurt(entity.damageSources().magic(), damage);
         return true;
      }
   }
}
