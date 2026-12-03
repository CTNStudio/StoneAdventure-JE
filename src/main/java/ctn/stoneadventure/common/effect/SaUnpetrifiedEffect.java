package ctn.stoneadventure.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** 不石药水：石化值 ≤50% 时完全免疫，>50% 只能暂停增长。 */
public class SaUnpetrifiedEffect extends MobEffect {
	public SaUnpetrifiedEffect() {
		super(MobEffectCategory.BENEFICIAL, 0xE6E6E6);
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
