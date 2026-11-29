package ctn.stoneadventure.datagen.worldgen;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class SaPlacedFeatures {
   public static final ResourceKey<PlacedFeature> STONE_ESSENCE_ORE_HIGH = ResourceKey.create(
      Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_essence_ore_high")
   );
   public static final ResourceKey<PlacedFeature> STONE_ESSENCE_ORE_NORMAL = ResourceKey.create(
      Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_essence_ore_normal")
   );
   public static final ResourceKey<PlacedFeature> STONE_ESSENCE_ORE_BURIED = ResourceKey.create(
      Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_essence_ore_buried")
   );
   public static final ResourceKey<PlacedFeature> STONE_ESSENCE_ORE_BARREN = ResourceKey.create(
      Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_essence_ore_barren")
   );
   public static final ResourceKey<PlacedFeature> STONE_ESSENCE_ORE_BURIED_BARREN = ResourceKey.create(
      Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_essence_ore_buried_barren")
   );

   public static void bootstrap(BootstrapContext<PlacedFeature> context) {
      Holder<ConfiguredFeature<?, ?>> normalOre = context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(SaConfiguredFeatures.STONE_ESSENCE_ORE);
      Holder<ConfiguredFeature<?, ?>> barrenOre = context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(SaConfiguredFeatures.STONE_ESSENCE_ORE_BARREN);
      Holder<ConfiguredFeature<?, ?>> buriedOre = context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(SaConfiguredFeatures.STONE_ESSENCE_ORE_BURIED);
      Holder<ConfiguredFeature<?, ?>> buriedBarrenOre = context.lookup(Registries.CONFIGURED_FEATURE)
         .getOrThrow(SaConfiguredFeatures.STONE_ESSENCE_ORE_BURIED_BARREN);
      context.register(
         STONE_ESSENCE_ORE_HIGH,
         new PlacedFeature(
            normalOre,
            List.of(
               CountPlacement.of(2),
               InSquarePlacement.spread(),
               HeightRangePlacement.uniform(VerticalAnchor.absolute(72), VerticalAnchor.absolute(344)),
               BiomeFilter.biome()
            )
         )
      );
      context.register(
         STONE_ESSENCE_ORE_NORMAL,
         new PlacedFeature(
            normalOre,
            List.of(
               CountPlacement.of(2),
               InSquarePlacement.spread(),
               HeightRangePlacement.triangle(VerticalAnchor.absolute(-8), VerticalAnchor.absolute(12)),
               BiomeFilter.biome()
            )
         )
      );
      context.register(
         STONE_ESSENCE_ORE_BURIED,
         new PlacedFeature(
            buriedOre,
            List.of(
               CountPlacement.of(4),
               InSquarePlacement.spread(),
               HeightRangePlacement.triangle(VerticalAnchor.absolute(-60), VerticalAnchor.absolute(0)),
               BiomeFilter.biome()
            )
         )
      );
      context.register(
         STONE_ESSENCE_ORE_BURIED_BARREN,
         new PlacedFeature(
            buriedBarrenOre,
            List.of(
               CountPlacement.of(12),
               InSquarePlacement.spread(),
               HeightRangePlacement.triangle(VerticalAnchor.absolute(-60), VerticalAnchor.absolute(-24)),
               BiomeFilter.biome()
            )
         )
      );
      context.register(
         STONE_ESSENCE_ORE_BARREN,
         new PlacedFeature(
            barrenOre,
            List.of(
               CountPlacement.of(8),
               InSquarePlacement.spread(),
               HeightRangePlacement.triangle(VerticalAnchor.absolute(-8), VerticalAnchor.absolute(128)),
               BiomeFilter.biome()
            )
         )
      );
   }
}
