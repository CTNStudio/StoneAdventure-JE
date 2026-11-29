package ctn.stoneadventure.datagen.worldgen;

import ctn.stoneadventure.init.SaBlocks;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration.TargetBlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

public class SaConfiguredFeatures {
   public static final ResourceKey<ConfiguredFeature<?, ?>> STONE_ESSENCE_ORE = ResourceKey.create(
      Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_essence_ore")
   );
   public static final ResourceKey<ConfiguredFeature<?, ?>> STONE_ESSENCE_ORE_BARREN = ResourceKey.create(
      Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_essence_ore_barren")
   );
   public static final ResourceKey<ConfiguredFeature<?, ?>> STONE_ESSENCE_ORE_BURIED = ResourceKey.create(
      Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_essence_ore_buried")
   );
   public static final ResourceKey<ConfiguredFeature<?, ?>> STONE_ESSENCE_ORE_BURIED_BARREN = ResourceKey.create(
      Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_essence_ore_buried_barren")
   );

   public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
      List<TargetBlockState> targets = List.of(
         OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ((Block)SaBlocks.STONE_ESSENCE_ORE.get()).defaultBlockState()),
         OreConfiguration.target(
            new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ((Block)SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get()).defaultBlockState()
         )
      );
      context.register(STONE_ESSENCE_ORE, new ConfiguredFeature(Feature.ORE, new OreConfiguration(targets, 6)));
      context.register(STONE_ESSENCE_ORE_BARREN, new ConfiguredFeature(Feature.ORE, new OreConfiguration(targets, 10)));
      context.register(STONE_ESSENCE_ORE_BURIED, new ConfiguredFeature(Feature.ORE, new OreConfiguration(targets, 10)));
      context.register(STONE_ESSENCE_ORE_BURIED_BARREN, new ConfiguredFeature(Feature.ORE, new OreConfiguration(targets, 15)));
   }
}
