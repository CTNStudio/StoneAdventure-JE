package ctn.stoneadventure.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.neoforge.registries.DeferredRegister;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class SaDamageType {
	public static final DeferredRegister<DamageType> DAMAGE_TYPE = DeferredRegister.create(Registries.DAMAGE_TYPE, SA_ID);
}
