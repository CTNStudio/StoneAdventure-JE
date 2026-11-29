package ctn.stoneadventure.init;

import ctn.stoneadventure.StoneAdventure;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SaSoundEvents {
   public static final DeferredRegister<SoundEvent> SOUND_EVENT = DeferredRegister.create(Registries.SOUND_EVENT, "stoneadventure");
   public static final Supplier<SoundEvent> SACRIFICIAL_BLOOD_INFUSION = registerVariableRange("sacrificial_blood_infusion");
   public static final Supplier<SoundEvent> STONE_HEART_HURT = registerVariableRange("stone_heart_hurt");
   public static final Supplier<SoundEvent> STONE_HEART_BROKEN = registerVariableRange("stone_heart_broken");
   public static final Supplier<SoundEvent> POURED_INTO_THE_BOTTLE = registerVariableRange("poured_into_the_bottle");
   public static final Supplier<SoundEvent> STONE_HURT = registerVariableRange("stone_hurt");
   public static final Supplier<SoundEvent> STONE_STEP = registerVariableRange("stone_step");
   public static final Supplier<SoundEvent> STONE_DEATH = registerVariableRange("stone_death");
   public static final Supplier<SoundEvent> STONE_SHOOTER_HURT = registerVariableRange("stone_shooter_hurt");
   public static final Supplier<SoundEvent> STONE_SHOOTER_STEP = registerVariableRange("stone_shooter_step");
   public static final Supplier<SoundEvent> STONE_SHOOTER_DEATH = registerVariableRange("stone_shooter_death");
   public static final Supplier<SoundEvent> MOSSY_STEP = registerVariableRange("mossy_step");
   public static final Supplier<SoundEvent> MOSSY_HURT = registerVariableRange("mossy_hurt");
   public static final Supplier<SoundEvent> MOSSY_DEATH = registerVariableRange("mossy_death");
   public static final Supplier<SoundEvent> MOSSY_STONE_SHOOTER_HURT = registerVariableRange("mossy_shooter_hurt");
   public static final Supplier<SoundEvent> MOSSY_STONE_SHOOTER_STEP = registerVariableRange("mossy_shooter_step");
   public static final Supplier<SoundEvent> MOSSY_STONE_SHOOTER_DEATH = registerVariableRange("mossy_shooter_death");
   public static final Supplier<SoundEvent> STONE_TRANSFORM = registerVariableRange("stone_transform");
   public static final Supplier<SoundEvent> STONE_TRANSFORM2 = registerVariableRange("stone_transform2");
   public static final Supplier<SoundEvent> MOLTEN_STEP = registerVariableRange("molten_step");
   public static final Supplier<SoundEvent> MOLTEN_HURT = registerVariableRange("molten_hurt");
   public static final Supplier<SoundEvent> MOLTEN_DEATH = registerVariableRange("molten_death");
   public static final Supplier<SoundEvent> DEEPSLATE_SHOOTER_HURT = registerVariableRange("deepslate_shooter_hurt");
   public static final Supplier<SoundEvent> DEEPSLATE_SHOOTER_STEP = registerVariableRange("deepslate_shooter_step");
   public static final Supplier<SoundEvent> DEEPSLATE_SHOOTER_DEATH = registerVariableRange("deepslate_shooter_death");
   public static final Supplier<SoundEvent> SANDSTONE_SHOOTER_HURT = registerVariableRange("sandstone_shooter_hurt");
   public static final Supplier<SoundEvent> SANDSTONE_SHOOTER_STEP = registerVariableRange("sandstone_shooter_step");
   public static final Supplier<SoundEvent> SANDSTONE_SHOOTER_DEATH = registerVariableRange("sandstone_shooter_death");
   public static final Supplier<SoundEvent> MOLTEN_SHOOTER_HURT = registerVariableRange("molten_shooter_hurt");
   public static final Supplier<SoundEvent> MOLTEN_SHOOTER_STEP = registerVariableRange("molten_shooter_step");
   public static final Supplier<SoundEvent> MOLTEN_SHOOTER_DEATH = registerVariableRange("molten_shooter_death");

   private static Supplier<SoundEvent> registerVariableRange(String name) {
      return SOUND_EVENT.register(name, () -> SoundEvent.createVariableRangeEvent(StoneAdventure.path(name)));
   }

   private static Supplier<SoundEvent> registerFixedRange(String name, float range) {
      return SOUND_EVENT.register(name, () -> SoundEvent.createFixedRangeEvent(StoneAdventure.path(name), range));
   }
}
