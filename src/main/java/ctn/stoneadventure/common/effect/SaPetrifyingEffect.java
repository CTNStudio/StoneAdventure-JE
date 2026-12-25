package ctn.stoneadventure.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class SaPetrifyingEffect extends MobEffect {
	public SaPetrifyingEffect() {
		super(MobEffectCategory.HARMFUL, 0x6B6B6B);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return false;
	}

	@Override
	public boolean applyEffectTick(LivingEntity entity, int amplifier) {
		return true;
	}
}
