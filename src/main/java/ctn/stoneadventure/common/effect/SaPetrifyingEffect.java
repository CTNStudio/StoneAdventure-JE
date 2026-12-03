package ctn.stoneadventure.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** 石化药水带来的加速石化标记：存在期间石化值增长更快。 */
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
