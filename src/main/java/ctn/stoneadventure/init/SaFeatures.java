package ctn.stoneadventure.init;

import ctn.stoneadventure.common.feature.MushroomRockFeature;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SaFeatures {
   public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, "stoneadventure");
   public static final Supplier<Feature<NoneFeatureConfiguration>> MUSHROOM_ROCK_1 = register("mushroom_rock_1");
   public static final Supplier<Feature<NoneFeatureConfiguration>> MUSHROOM_ROCK_2 = register("mushroom_rock_2");
   public static final Supplier<Feature<NoneFeatureConfiguration>> MUSHROOM_ROCK_3 = register("mushroom_rock_3");
   public static final Supplier<Feature<NoneFeatureConfiguration>> MUSHROOM_ROCK_4 = register("mushroom_rock_4");
   public static final Supplier<Feature<NoneFeatureConfiguration>> MUSHROOM_ROCK_5 = register("mushroom_rock_5");
   private static Supplier<Feature<NoneFeatureConfiguration>> register(String name) {
      return FEATURES.register(
         name, () -> new MushroomRockFeature(NoneFeatureConfiguration.CODEC, ResourceLocation.fromNamespaceAndPath("stoneadventure", name))
      );
   }
}
