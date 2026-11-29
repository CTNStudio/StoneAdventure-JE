package ctn.stoneadventure.datagen.worldgen;

import ctn.stoneadventure.init.SaBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration.TargetBlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

import static ctn.stoneadventure.StoneAdventure.path;

/** 已配置特征（矿石生成规则）数据生成器。 */
public class SaConfiguredFeatures {
	public static final ResourceKey<ConfiguredFeature<?, ?>> STONE_ESSENCE_ORE = ResourceKey.create(
		Registries.CONFIGURED_FEATURE, path("stone_essence_ore")
	);
	public static final ResourceKey<ConfiguredFeature<?, ?>> STONE_ESSENCE_ORE_BARREN = ResourceKey.create(
		Registries.CONFIGURED_FEATURE, path("stone_essence_ore_barren")
	);
	public static final ResourceKey<ConfiguredFeature<?, ?>> STONE_ESSENCE_ORE_BURIED = ResourceKey.create(
		Registries.CONFIGURED_FEATURE, path("stone_essence_ore_buried")
	);
	public static final ResourceKey<ConfiguredFeature<?, ?>> STONE_ESSENCE_ORE_BURIED_BARREN = ResourceKey.create(
		Registries.CONFIGURED_FEATURE, path("stone_essence_ore_buried_barren")
	);

	/**
	 * 注册石髓矿的四种已配置特征。
	 *
	 * @param context 引导上下文
	 */
	public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
		List<TargetBlockState> targets = List.of(
			OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), (SaBlocks.STONE_ESSENCE_ORE.get()).defaultBlockState()),
			OreConfiguration.target(
				new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), (SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get()).defaultBlockState()
			)
		);
		context.register(STONE_ESSENCE_ORE, new ConfiguredFeature(Feature.ORE, new OreConfiguration(targets, 6)));
		context.register(STONE_ESSENCE_ORE_BARREN, new ConfiguredFeature(Feature.ORE, new OreConfiguration(targets, 10)));
		context.register(STONE_ESSENCE_ORE_BURIED, new ConfiguredFeature(Feature.ORE, new OreConfiguration(targets, 10)));
		context.register(STONE_ESSENCE_ORE_BURIED_BARREN, new ConfiguredFeature(Feature.ORE, new OreConfiguration(targets, 15)));
	}
}
