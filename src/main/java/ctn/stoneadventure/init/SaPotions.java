package ctn.stoneadventure.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SaPotions {
   public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, "stoneadventure");
   public static final DeferredHolder<Potion, Potion> BLINDNESS = POTIONS.register(
      "blindness", () -> new Potion("blindness", new MobEffectInstance[]{new MobEffectInstance(MobEffects.BLINDNESS, 400)})
   );
   public static final DeferredHolder<Potion, Potion> LONGER_BLINDNESS = POTIONS.register(
      "longer_blindness", () -> new Potion("longer_blindness", new MobEffectInstance[]{new MobEffectInstance(MobEffects.BLINDNESS, 800)})
   );
   public static final DeferredHolder<Potion, Potion> GROWTH = POTIONS.register(
      "growth",
      () -> new Potion(
         "growth", new MobEffectInstance[]{new MobEffectInstance(MobEffects.REGENERATION, 400), new MobEffectInstance(MobEffects.ABSORPTION, 400, 1)}
      )
   );
   public static final DeferredHolder<Potion, Potion> CORRUPTION = POTIONS.register(
      "corruption",
      () -> new Potion("corruption", new MobEffectInstance[]{new MobEffectInstance(MobEffects.WITHER, 400), new MobEffectInstance(MobEffects.POISON, 400, 1)})
   );
}
