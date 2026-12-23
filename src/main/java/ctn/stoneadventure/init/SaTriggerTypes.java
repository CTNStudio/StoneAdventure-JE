package ctn.stoneadventure.init;

import ctn.stoneadventure.common.trigger.SaCountTrigger;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class SaTriggerTypes {
	public static final DeferredRegister<CriterionTrigger<?>> TRIGGER_TYPES = DeferredRegister.create(Registries.TRIGGER_TYPE, SA_ID);
	
	public static final DeferredHolder<CriterionTrigger<?>, SaCountTrigger> QUEST_COUNT_TRIGGER =
		TRIGGER_TYPES.register("quest_count", SaCountTrigger::new);
}
