package ctn.stoneadventure.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public class SaDazeEffect extends MobEffect {
   public SaDazeEffect() {
      super(MobEffectCategory.HARMFUL, 1710618);
   }

   public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
      return tickCount % 5 == 0;
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      if (entity instanceof Mob mob) {
         mob.setTarget(null);
         mob.setLastHurtByMob(null);
         mob.setLastHurtByPlayer(null);
      }

      return true;
   }
}
