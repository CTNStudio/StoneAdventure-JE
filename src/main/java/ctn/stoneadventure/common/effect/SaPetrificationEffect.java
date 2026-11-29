package ctn.stoneadventure.common.effect;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class SaPetrificationEffect extends MobEffect {
   public SaPetrificationEffect() {
      super(MobEffectCategory.HARMFUL, 8947848);
   }

   public Component getDisplayName() {
      return Component.translatable(this.getDescriptionId());
   }

   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return false;
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      return true;
   }
}
