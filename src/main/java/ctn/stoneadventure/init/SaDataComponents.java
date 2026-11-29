package ctn.stoneadventure.init;

import ctn.stoneadventure.common.component.ForgeData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class SaDataComponents {
	public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, SA_ID);
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<ForgeData>> FORGE_DATA = DATA_COMPONENTS.register(
		"forge_data", () -> DataComponentType.<ForgeData>builder().persistent(ForgeData.CODEC).networkSynchronized(ForgeData.STREAM_CODEC).build()
	);
}
