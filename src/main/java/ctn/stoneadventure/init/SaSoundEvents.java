package ctn.stoneadventure.init;

import ctn.stoneadventure.StoneAdventure;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class SaSoundEvents {
	public static final DeferredRegister<SoundEvent> SOUND_EVENT = DeferredRegister.create(Registries.SOUND_EVENT, SA_ID);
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

	//region 音乐
	public static final ResourceKey<SoundEvent> MUSIC_STONE_ADVENTURE_KEY = ResourceKey.create(Registries.SOUND_EVENT, StoneAdventure.path("music.stone_adventure"));
	public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_STONE_ADVENTURE = SOUND_EVENT.register(
		"music.stone_adventure", () -> SoundEvent.createVariableRangeEvent(MUSIC_STONE_ADVENTURE_KEY.location())
	);
	//endregion

	//region 深渊之眼
	public static final Supplier<SoundEvent> ABYSS_EYE_AMBIENT = registerAbyssEye("ambient");
	public static final Supplier<SoundEvent> ABYSS_EYE_HURT = registerAbyssEye("hurt");
	public static final Supplier<SoundEvent> ABYSS_EYE_DEATH = registerAbyssEye("death");
	public static final Supplier<SoundEvent> ABYSS_EYE_GAZE_CHARGE = registerAbyssEye("gaze_charge");
	public static final Supplier<SoundEvent> ABYSS_EYE_GAZE_FIRE = registerAbyssEye("gaze_fire");
	public static final Supplier<SoundEvent> ABYSS_EYE_GAZE_HIT = registerAbyssEye("gaze_hit");
	public static final Supplier<SoundEvent> ABYSS_EYE_GAZE_PULSE = registerAbyssEye("gaze_pulse");
	public static final Supplier<SoundEvent> ABYSS_EYE_GAZE_BURST = registerAbyssEye("gaze_burst");
	public static final Supplier<SoundEvent> ABYSS_EYE_PETRIFY_CHARGE = registerAbyssEye("petrify_charge");
	public static final Supplier<SoundEvent> ABYSS_EYE_PETRIFY_SCAN = registerAbyssEye("petrify_scan");
	public static final Supplier<SoundEvent> ABYSS_EYE_VOLLEY_CHARGE = registerAbyssEye("volley_charge");
	public static final Supplier<SoundEvent> ABYSS_EYE_VOLLEY = registerAbyssEye("volley");
	public static final Supplier<SoundEvent> ABYSS_EYE_ORB_POP = registerAbyssEye("orb_pop");
	public static final Supplier<SoundEvent> ABYSS_EYE_TIDE_CHARGE = registerAbyssEye("tide_charge");
	public static final Supplier<SoundEvent> ABYSS_EYE_TIDE = registerAbyssEye("tide");
	public static final Supplier<SoundEvent> ABYSS_EYE_SHIFT = registerAbyssEye("shift");
	public static final Supplier<SoundEvent> ABYSS_EYE_SHIFT_ARRIVE = registerAbyssEye("shift_arrive");
	public static final Supplier<SoundEvent> ABYSS_EYE_DECOY = registerAbyssEye("decoy");
	public static final Supplier<SoundEvent> ABYSS_EYE_CALL = registerAbyssEye("call");
	public static final Supplier<SoundEvent> ABYSS_EYE_CALL_SPAWN = registerAbyssEye("call_spawn");
	public static final Supplier<SoundEvent> ABYSS_EYE_ROAR = registerAbyssEye("roar");
	public static final Supplier<SoundEvent> ABYSS_EYE_FINALE_LOCK = registerAbyssEye("finale_lock");
	public static final Supplier<SoundEvent> ABYSS_EYE_FINALE_STRIKE = registerAbyssEye("finale_strike");
	public static final Supplier<SoundEvent> ABYSS_EYE_PHASE_TRANSITION = registerAbyssEye("phase_transition");
	public static final Supplier<SoundEvent> ABYSS_EYE_TRIPLE_CHARGE = registerAbyssEye("triple_charge");
	public static final Supplier<SoundEvent> ABYSS_EYE_TRIPLE_FIRE = registerAbyssEye("triple_fire");
	public static final Supplier<SoundEvent> ABYSS_EYE_TRIPLE_HIT = registerAbyssEye("triple_hit");
	public static final Supplier<SoundEvent> ABYSS_EYE_TRIPLE_PULSE = registerAbyssEye("triple_pulse");
	public static final Supplier<SoundEvent> ABYSS_EYE_TRIPLE_BURST = registerAbyssEye("triple_burst");
	public static final Supplier<SoundEvent> ABYSS_EYE_RIFT_LOCK = registerAbyssEye("rift_lock");
	public static final Supplier<SoundEvent> ABYSS_EYE_RIFT_CUT = registerAbyssEye("rift_cut");
	public static final Supplier<SoundEvent> ABYSS_EYE_SINGULARITY_PULL = registerAbyssEye("singularity_pull");
	public static final Supplier<SoundEvent> ABYSS_EYE_SINGULARITY_BEAT = registerAbyssEye("singularity_beat");
	public static final Supplier<SoundEvent> ABYSS_EYE_SINGULARITY = registerAbyssEye("singularity");
	public static final Supplier<SoundEvent> ABYSS_EYE_BEAMS_CHARGE = registerAbyssEye("beams_charge");
	public static final Supplier<SoundEvent> ABYSS_EYE_BEAMS_OPEN = registerAbyssEye("beams_open");
	public static final Supplier<SoundEvent> ABYSS_EYE_BEAMS_SWEEP = registerAbyssEye("beams_sweep");
	public static final Supplier<SoundEvent> ABYSS_EYE_SWARM = registerAbyssEye("swarm");
	public static final Supplier<SoundEvent> ABYSS_EYE_SWARM_SPAWN = registerAbyssEye("swarm_spawn");
	public static final Supplier<SoundEvent> ABYSS_EYE_STORM_CHARGE = registerAbyssEye("storm_charge");
	public static final Supplier<SoundEvent> ABYSS_EYE_STORM_OPEN = registerAbyssEye("storm_open");
	public static final Supplier<SoundEvent> ABYSS_EYE_STORM_WAVE = registerAbyssEye("storm_wave");
	public static final Supplier<SoundEvent> ABYSS_EYE_STORM_LAST = registerAbyssEye("storm_last");
	//endregion

	private static Supplier<SoundEvent> registerAbyssEye(String name) {
		return registerVariableRange("entity.abyss_eye." + name);
	}

	private static Supplier<SoundEvent> registerVariableRange(String name) {
		return SOUND_EVENT.register(name, () -> SoundEvent.createVariableRangeEvent(StoneAdventure.path(name)));
	}

	private static Supplier<SoundEvent> registerFixedRange(String name, float range) {
		return SOUND_EVENT.register(name, () -> SoundEvent.createFixedRangeEvent(StoneAdventure.path(name), range));
	}
}
