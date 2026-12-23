package ctn.stoneadventure.datagen;

import ctn.stoneadventure.common.block.StoneSummonerBlock;
import ctn.stoneadventure.init.SaBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 方块状态与方块模型数据生成器。 */
public class SaBlockModel extends BlockStateProvider {
	public SaBlockModel(PackOutput output, ExistingFileHelper exFileHelper) {
		super(output, SA_ID, exFileHelper);
	}

	@Override
	protected void registerStatesAndModels() {
		blockItems(SaBlocks.STONE_ESSENCE_ORE);
		blockItems(SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE);
		blockItems(SaBlocks.ABYSS_ORE);
		blockItems(SaBlocks.DEEPSLATE_ABYSS_ORE);
		blockItems(SaBlocks.GLASSROCK_BLOCK);
		simpleBlockWithItem(SaBlocks.VOLCANIC_ROCK.get(), cubeAll(SaBlocks.VOLCANIC_ROCK.get()));
		simpleBlockWithItem(SaBlocks.COOLED_VOLCANIC_ROCK.get(), cubeAll(SaBlocks.COOLED_VOLCANIC_ROCK.get()));
		simpleBlockWithItem(SaBlocks.MOLTEN_VOLCANIC_ROCK.get(), cubeAll(SaBlocks.MOLTEN_VOLCANIC_ROCK.get()));
		simpleBlockWithItem(SaBlocks.PUMICE.get(), cubeAll(SaBlocks.PUMICE.get()));
		simpleBlockWithItem(SaBlocks.RED_SCORIA.get(), cubeAll(SaBlocks.RED_SCORIA.get()));
		ModelFile volcanicAshBlockModel = models().cube(
			"volcanic_ash_block",
			modLoc("block/volcanic_ash_block_top"),
			modLoc("block/volcanic_ash_block_top"),
			modLoc("block/volcanic_ash_block_side"),
			modLoc("block/volcanic_ash_block_side"),
			modLoc("block/volcanic_ash_block_side"),
			modLoc("block/volcanic_ash_block_side")
		).texture("particle", modLoc("block/volcanic_ash_block_side"));
		simpleBlockWithItem(SaBlocks.VOLCANIC_ASH_BLOCK.get(), volcanicAshBlockModel);
		ModelFile volcanicVentModel = models().cube(
			"volcanic_vent",
			modLoc("block/volcanic_rock"),
			modLoc("block/volcanic_vent_top"),
			modLoc("block/volcanic_rock"),
			modLoc("block/volcanic_rock"),
			modLoc("block/volcanic_rock"),
			modLoc("block/volcanic_rock")
		).texture("particle", modLoc("block/volcanic_rock"));
		simpleBlockWithItem(SaBlocks.VOLCANIC_VENT.get(), volcanicVentModel);
		summonerBlock(SaBlocks.STONE_SUMMONER, "stone_summoner_front");
		summonerBlock(SaBlocks.STONE_SUMMONER_ACTIVATED, "activated_stone_summoner_front");
		logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_OAK_LOG.get());
		logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_SPRUCE_LOG.get());
		logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_BIRCH_LOG.get());
		logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_JUNGLE_LOG.get());
		logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_ACACIA_LOG.get());
		logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_DARK_OAK_LOG.get());
		logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_MANGROVE_LOG.get());
		logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_CHERRY_LOG.get());
		simpleBlockWithItem(SaBlocks.PETRIFIED_OAK_LEAVES.get(), cubeAll(SaBlocks.PETRIFIED_OAK_LEAVES.get()));
		simpleBlockWithItem(SaBlocks.PETRIFIED_SPRUCE_LEAVES.get(), cubeAll(SaBlocks.PETRIFIED_SPRUCE_LEAVES.get()));
		simpleBlockWithItem(SaBlocks.PETRIFIED_BIRCH_LEAVES.get(), cubeAll(SaBlocks.PETRIFIED_BIRCH_LEAVES.get()));
		simpleBlockWithItem(SaBlocks.PETRIFIED_JUNGLE_LEAVES.get(), cubeAll(SaBlocks.PETRIFIED_JUNGLE_LEAVES.get()));
		simpleBlockWithItem(SaBlocks.PETRIFIED_ACACIA_LEAVES.get(), cubeAll(SaBlocks.PETRIFIED_ACACIA_LEAVES.get()));
		simpleBlockWithItem(SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get(), cubeAll(SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get()));
		simpleBlockWithItem(SaBlocks.PETRIFIED_MANGROVE_LEAVES.get(), cubeAll(SaBlocks.PETRIFIED_MANGROVE_LEAVES.get()));
		simpleBlockWithItem(SaBlocks.PETRIFIED_CHERRY_LEAVES.get(), cubeAll(SaBlocks.PETRIFIED_CHERRY_LEAVES.get()));
	}

	/**
	 * 生成简单方块与其方块物品模型。
	 *
	 * @param blockItem 方块注册项
	 */
	private void blockItems(DeferredBlock<Block> blockItem) {
		Block block = blockItem.get();
		simpleBlockWithItem(block, cubeAll(block));
	}

	/**
	 * 生成石头召唤柱的方块状态与方块物品模型。
	 *
	 * @param blockItem    方块注册项
	 * @param northTexture 北面的纹理名
	 */
	private void summonerBlock(DeferredBlock<StoneSummonerBlock> blockItem, String northTexture) {
		Block block = blockItem.get();
		String name = name(block);
		ModelFile model = models()
			.cube(
				name,
				modLoc("block/stone_summoner"),
				modLoc("block/stone_summoner"),
				modLoc("block/" + northTexture),
				modLoc("block/stone_summoner"),
				modLoc("block/stone_summoner"),
				modLoc("block/stone_summoner")
			)
			.texture("particle", modLoc("block/stone_summoner"));
		getVariantBuilder(block).forAllStates(state -> {
			Direction facing = state.getValue(StoneSummonerBlock.FACING);

			int yRot = switch (facing) {
				case SOUTH -> 180;
				case WEST -> 270;
				case EAST -> 90;
				default -> 0;
			};
			return ConfiguredModel.builder().modelFile(model).rotationY(yRot).build();
		});
		itemModels().getBuilder(name).parent(model);
	}

	/**
	 * 生成压缩方块（路径形如 {@code ***_lv*}）的方块状态与方块物品模型。
	 *
	 * @param blockItems 方块注册项列表
	 */
	private void blockItems(List<DeferredBlock<Block>> blockItems) {
		for (DeferredBlock<Block> blockItem : blockItems) {
			Block block = blockItem.get();
			ResourceLocation name = key(block);
			String path = name.getPath();
			String nameBlock = name(block);
			String[] split = path.split("_lv");
			if (split.length < 2) {
				throw new IllegalArgumentException("Invalid block path format: " + path + ". Expected pattern '***_lv*'");
			}

			String namespace = name.getNamespace();
			String modelName = split[0] + "/lv" + split[1];
			ResourceLocation modelLocation = ResourceLocation.fromNamespaceAndPath(namespace, "block/" + modelName);
			ModelFile modelFile = models().cubeAll(nameBlock, modelLocation);
			ConfiguredModel configuredModel = new ConfiguredModel(modelFile);
			getVariantBuilder(block).partialState().setModels(configuredModel);
			itemModels().getBuilder(path).parent(modelFile);
		}
	}

	/**
	 * 获取方块的注册名。
	 *
	 * @param block 方块
	 * @return 注册名
	 */
	private ResourceLocation key(Block block) {
		return BuiltInRegistries.BLOCK.getKey(block);
	}

	/**
	 * 获取方块注册名的路径部分。
	 *
	 * @param block 方块
	 * @return 注册名路径
	 */
	private String name(Block block) {
		return key(block).getPath();
	}
}
