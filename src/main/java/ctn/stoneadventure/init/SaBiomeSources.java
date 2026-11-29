package ctn.stoneadventure.init;

import com.mojang.serialization.MapCodec;
import ctn.stoneadventure.StoneAdventure;
import ctn.stoneadventure.common.worldgen.StonehavenBiomeSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.BiomeSource;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class SaBiomeSources {
	public static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES =
		DeferredRegister.create(Registries.BIOME_SOURCE, StoneAdventure.SA_ID);

	public static final Supplier<MapCodec<StonehavenBiomeSource>> STONEHAVEN =
		BIOME_SOURCES.register("stonehaven", () -> StonehavenBiomeSource.CODEC);

	private SaBiomeSources() {
	}
}
