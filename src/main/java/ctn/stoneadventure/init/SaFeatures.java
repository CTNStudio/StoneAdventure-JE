package ctn.stoneadventure.init;

import ctn.stoneadventure.common.feature.MushroomRockFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static ctn.stoneadventure.StoneAdventure.SA_ID;
import static ctn.stoneadventure.StoneAdventure.path;

public class SaFeatures {
	public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, SA_ID);
	public static final Supplier<Feature<NoneFeatureConfiguration>> MUSHROOM_ROCK_1 = register("mushroom_rock_1");
	public static final Supplier<Feature<NoneFeatureConfiguration>> MUSHROOM_ROCK_2 = register("mushroom_rock_2");
	public static final Supplier<Feature<NoneFeatureConfiguration>> MUSHROOM_ROCK_3 = register("mushroom_rock_3");
	public static final Supplier<Feature<NoneFeatureConfiguration>> MUSHROOM_ROCK_4 = register("mushroom_rock_4");
	public static final Supplier<Feature<NoneFeatureConfiguration>> MUSHROOM_ROCK_5 = register("mushroom_rock_5");

	private static Supplier<Feature<NoneFeatureConfiguration>> register(String name) {
		return FEATURES.register(
			name, () -> new MushroomRockFeature(NoneFeatureConfiguration.CODEC, path(name))
		);
	}
}
