package ctn.stoneadventure.datagen;

import ctn.stoneadventure.datagen.tag.SaBiomeTags;
import ctn.stoneadventure.datagen.worldgen.SaConfiguredFeatures;
import ctn.stoneadventure.datagen.worldgen.SaPlacedFeatures;
import ctn.stoneadventure.init.SaEntityTypes;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers.AddSpawnsBiomeModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

public class SaDatapackBuiltinEntriesProvider extends DatapackBuiltinEntriesProvider {
   public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
      .add(Registries.CONFIGURED_FEATURE, SaConfiguredFeatures::bootstrap)
      .add(Registries.PLACED_FEATURE, SaPlacedFeatures::bootstrap)
      .add(
         Keys.BIOME_MODIFIERS,
         bootstrap -> {
            HolderGetter<Biome> biomes = bootstrap.lookup(Registries.BIOME);
            HolderGetter<PlacedFeature> placedFeatures = bootstrap.lookup(Registries.PLACED_FEATURE);
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_wandering_collector")),
               new AddSpawnsBiomeModifier(biomes.getOrThrow(BiomeTags.IS_OVERWORLD), List.of(new SpawnerData(SaEntityTypes.WANDERING_COLLECTOR.get(), 1, 1, 1)))
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_sculk_statue")),
               new AddSpawnsBiomeModifier(
                  HolderSet.direct(new Holder[]{biomes.getOrThrow(Biomes.DEEP_DARK)}), List.of(new SpawnerData(SaEntityTypes.SCULK_STATUE.get(), 8, 1, 1))
               )
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_snatcher")),
               new AddSpawnsBiomeModifier(biomes.getOrThrow(BiomeTags.IS_OVERWORLD), List.of(new SpawnerData(SaEntityTypes.SNATCHER.get(), 5, 1, 2)))
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_stone_vendor")),
               new AddSpawnsBiomeModifier(biomes.getOrThrow(BiomeTags.IS_OVERWORLD), List.of(new SpawnerData(SaEntityTypes.STONE_VENDOR.get(), 1, 1, 1)))
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_stone_guard")),
               new AddSpawnsBiomeModifier(biomes.getOrThrow(BiomeTags.IS_OVERWORLD), List.of(new SpawnerData(SaEntityTypes.STONE_GUARD.get(), 25, 1, 3)))
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_mossy_stone_guard")),
               new AddSpawnsBiomeModifier(
                  biomes.getOrThrow(SaBiomeTags.MOSSY_STONE_GUARD_SPAWNS), List.of(new SpawnerData(SaEntityTypes.MOSSY_STONE_GUARD.get(), 50, 1, 3))
               )
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_molten_stone_guard")),
               new AddSpawnsBiomeModifier(biomes.getOrThrow(BiomeTags.IS_NETHER), List.of(new SpawnerData(SaEntityTypes.MOLTEN_STONE_GUARD.get(), 3, 1, 3)))
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_molten_stone_shooter")),
               new AddSpawnsBiomeModifier(biomes.getOrThrow(BiomeTags.IS_NETHER), List.of(new SpawnerData(SaEntityTypes.MOLTEN_STONE_SHOOTER.get(), 1, 1, 2)))
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_sandstone_guard")),
               new AddSpawnsBiomeModifier(
                  biomes.getOrThrow(SaBiomeTags.SANDSTONE_GUARD_SPAWNS), List.of(new SpawnerData(SaEntityTypes.SANDSTONE_GUARD.get(), 60, 1, 3))
               )
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_deepslate_stone_guard")),
               new AddSpawnsBiomeModifier(
                  biomes.getOrThrow(BiomeTags.IS_OVERWORLD), List.of(new SpawnerData(SaEntityTypes.DEEPSLATE_STONE_GUARD.get(), 80, 1, 3))
               )
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_deepslate_stone_shooter")),
               new AddSpawnsBiomeModifier(
                  biomes.getOrThrow(BiomeTags.IS_OVERWORLD), List.of(new SpawnerData(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(), 60, 1, 2))
               )
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_elder_stone_guard")),
               new AddSpawnsBiomeModifier(biomes.getOrThrow(BiomeTags.IS_NETHER), List.of(new SpawnerData(SaEntityTypes.ELDER_STONE_GUARD.get(), 5, 1, 1)))
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_stone_shooter")),
               new AddSpawnsBiomeModifier(
                  biomes.getOrThrow(SaBiomeTags.STONE_SHOOTER_SPAWNS), List.of(new SpawnerData(SaEntityTypes.STONE_SHOOTER.get(), 15, 1, 2))
               )
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_sandstone_shooter")),
               new AddSpawnsBiomeModifier(biomes.getOrThrow(BiomeTags.IS_OVERWORLD), List.of(new SpawnerData(SaEntityTypes.SANDSTONE_SHOOTER.get(), 50, 1, 2)))
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_mossy_stone_shooter")),
               new AddSpawnsBiomeModifier(
                  biomes.getOrThrow(SaBiomeTags.MOSSY_STONE_GUARD_SPAWNS), List.of(new SpawnerData(SaEntityTypes.MOSSY_STONE_SHOOTER.get(), 50, 1, 2))
               )
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_stone_essence_ore_high")),
               new AddFeaturesBiomeModifier(
                  biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                  HolderSet.direct(new Holder[]{placedFeatures.getOrThrow(SaPlacedFeatures.STONE_ESSENCE_ORE_HIGH)}),
                  Decoration.UNDERGROUND_ORES
               )
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_stone_essence_ore_normal")),
               new AddFeaturesBiomeModifier(
                  biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                  HolderSet.direct(new Holder[]{placedFeatures.getOrThrow(SaPlacedFeatures.STONE_ESSENCE_ORE_NORMAL)}),
                  Decoration.UNDERGROUND_ORES
               )
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_stone_essence_ore_buried")),
               new AddFeaturesBiomeModifier(
                  biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                  HolderSet.direct(new Holder[]{placedFeatures.getOrThrow(SaPlacedFeatures.STONE_ESSENCE_ORE_BURIED)}),
                  Decoration.UNDERGROUND_ORES
               )
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_stone_essence_ore_barren")),
               new AddFeaturesBiomeModifier(
                  biomes.getOrThrow(SaBiomeTags.BARREN_STONE_FIELDS),
                  HolderSet.direct(new Holder[]{placedFeatures.getOrThrow(SaPlacedFeatures.STONE_ESSENCE_ORE_BARREN)}),
                  Decoration.UNDERGROUND_ORES
               )
            );
            bootstrap.register(
               ResourceKey.create(Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath("stoneadventure", "add_stone_essence_ore_buried_barren")),
               new AddFeaturesBiomeModifier(
                  biomes.getOrThrow(SaBiomeTags.BARREN_STONE_FIELDS),
                  HolderSet.direct(new Holder[]{placedFeatures.getOrThrow(SaPlacedFeatures.STONE_ESSENCE_ORE_BURIED_BARREN)}),
                  Decoration.UNDERGROUND_ORES
               )
            );
         }
      );

   public SaDatapackBuiltinEntriesProvider(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, BUILDER, Set.of("stoneadventure"));
   }
}
