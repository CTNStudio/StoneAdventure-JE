package ctn.stoneadventure.common.effect;

import ctn.stoneadventure.common.petrification.SaPetrificationState;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** 去石药水：瞬间清空石化值。 */
public class SaUnpetrificationEffect extends MobEffect {
	public SaUnpetrificationEffect() {
		super(MobEffectCategory.BENEFICIAL, 0xF2F2F2);
	}

	@Override
	public boolean isInstantenous() {
		return true;
	}

	@Override
	public void applyInstantenousEffect(Entity source, Entity indirectSource, LivingEntity entity, int amplifier, double health) {
		SaPetrificationState.cureWithPotion(entity);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return true;
	}

	@Override
	public boolean applyEffectTick(LivingEntity entity, int amplifier) {
		SaPetrificationState.cureWithPotion(entity);
		return true;
	}
}
