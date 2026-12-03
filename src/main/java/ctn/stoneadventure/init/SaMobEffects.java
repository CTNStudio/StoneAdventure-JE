package ctn.stoneadventure.init;

import ctn.stoneadventure.common.effect.SaBleedingEffect;
import ctn.stoneadventure.common.effect.SaDazeEffect;
import ctn.stoneadventure.common.effect.SaPetrificationEffect;
import ctn.stoneadventure.common.effect.SaPetrifyingEffect;
import ctn.stoneadventure.common.effect.SaTotemWardEffect;
import ctn.stoneadventure.common.effect.SaUnpetrificationEffect;
import ctn.stoneadventure.common.effect.SaUnpetrifiedEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class SaMobEffects {
	public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, SA_ID);
	public static final DeferredHolder<MobEffect, MobEffect> BLEEDING = MOB_EFFECTS.register("bleeding", SaBleedingEffect::new);
	public static final DeferredHolder<MobEffect, MobEffect> DAZE = MOB_EFFECTS.register("daze", SaDazeEffect::new);
	public static final DeferredHolder<MobEffect, MobEffect> PETRIFICATION = MOB_EFFECTS.register("petrification", SaPetrificationEffect::new);
	public static final DeferredHolder<MobEffect, MobEffect> TOTEM_WARD = MOB_EFFECTS.register("totem_ward", SaTotemWardEffect::new);
	public static final DeferredHolder<MobEffect, MobEffect> PETRIFYING = MOB_EFFECTS.register("petrifying", SaPetrifyingEffect::new);
	public static final DeferredHolder<MobEffect, MobEffect> UNPETRIFIED = MOB_EFFECTS.register("unpetrified", SaUnpetrifiedEffect::new);
	public static final DeferredHolder<MobEffect, MobEffect> UNPETRIFICATION = MOB_EFFECTS.register(
		"unpetrification", SaUnpetrificationEffect::new
	);
}
