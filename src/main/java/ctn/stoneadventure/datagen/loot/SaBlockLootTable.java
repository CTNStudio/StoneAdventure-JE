package ctn.stoneadventure.datagen.loot;

import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaItems;
import ctn.stonecraft.init.ScItems;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** 方块战利品表数据生成器。 */
public class SaBlockLootTable extends BlockLootSubProvider {
	public SaBlockLootTable(Provider lookupProvider) {
		super(Set.of(), FeatureFlags.DEFAULT_FLAGS, lookupProvider);
	}

	@Override
	protected void generate() {
		add(SaBlocks.STONE_ESSENCE_ORE.get(), createOreDrop(SaBlocks.STONE_ESSENCE_ORE.get(), SaItems.RAW_STONE_ESSENCE.get()));
		add(
			SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(),
			createOreDrop(SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(), SaItems.RAW_STONE_ESSENCE.get())
		);
		add(SaBlocks.ABYSS_ORE.get(), createOreDrop(SaBlocks.ABYSS_ORE.get(), Items.ECHO_SHARD));
		add(SaBlocks.DEEPSLATE_ABYSS_ORE.get(), createOreDrop(SaBlocks.DEEPSLATE_ABYSS_ORE.get(), Items.ECHO_SHARD));
		add(SaBlocks.GLASSROCK_BLOCK.get(), createOreDrop(SaBlocks.GLASSROCK_BLOCK.get(), SaItems.GLASSROCK_SHARD.get()));
		dropSelf(SaBlocks.VOLCANIC_ROCK.get());
		dropSelf(SaBlocks.COOLED_VOLCANIC_ROCK.get());
		dropSelf(SaBlocks.MOLTEN_VOLCANIC_ROCK.get());
		dropSelf(SaBlocks.PUMICE.get());
		dropSelf(SaBlocks.RED_SCORIA.get());
		dropSelf(SaBlocks.VOLCANIC_VENT.get());
		add(SaBlocks.VOLCANIC_ASH_BLOCK.get(), createSilkTouchDispatchTable(
			SaBlocks.VOLCANIC_ASH_BLOCK.get(),
			applyExplosionDecay(
				SaBlocks.VOLCANIC_ASH_BLOCK.get(),
				LootItem.lootTableItem(SaItems.VOLCANIC_ASH.get()).apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F)))
			)
		));
		add(SaBlocks.STONE_SUMMONER_ACTIVATED.get(), createSingleItemTable(SaBlocks.STONE_SUMMONER_ACTIVATED.get()));
		add(
			SaBlocks.MIMIC_STONE_FLOWER.get(),
			LootTable.lootTable()
				.withPool(
					LootPool.lootPool()
						.setRolls(ConstantValue.exactly(1.0F))
						.add(LootItem.lootTableItem(SaItems.BUDDING_STONE.get()).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
				)
				.withPool(
					LootPool.lootPool()
						.setRolls(ConstantValue.exactly(1.0F))
						.when(LootItemRandomChanceCondition.randomChance(0.11F))
						.add(LootItem.lootTableItem(SaItems.WITHERED_STONE.get()))
				)
				.withPool(
					LootPool.lootPool()
						.setRolls(ConstantValue.exactly(1.0F))
						.when(LootItemRandomChanceCondition.randomChance(0.35F))
						.add(LootItem.lootTableItem(ScItems.STONE_SWEET_BERRIES.get()))
						.add(LootItem.lootTableItem(ScItems.STONE_GLOW_BERRIES.get()))
						.add(LootItem.lootTableItem(ScItems.STONE_CARROT.get()))
						.add(LootItem.lootTableItem(ScItems.STONE_KELP.get()))
						.add(LootItem.lootTableItem(ScItems.STONE_MELON_SLICE.get()))
						.add(LootItem.lootTableItem(ScItems.STONE_POTATO.get()))
						.add(LootItem.lootTableItem(ScItems.STONE_APPLE.get()))
				)
		);
		dropSelf(SaBlocks.STONE_SMITHING_TABLE.get());
		dropSelf(SaBlocks.STONE_CRAFTING_TABLE.get());
		dropSelf(SaBlocks.PETRIFIED_HUSK.get());
		dropSelf(SaBlocks.STONE_TOTEM_DOLL.get());
		dropSelf(SaBlocks.PETRIFIED_OAK_LOG.get());
		dropSelf(SaBlocks.PETRIFIED_OAK_LEAVES.get());
		dropSelf(SaBlocks.PETRIFIED_SPRUCE_LOG.get());
		dropSelf(SaBlocks.PETRIFIED_BIRCH_LOG.get());
		dropSelf(SaBlocks.PETRIFIED_JUNGLE_LOG.get());
		dropSelf(SaBlocks.PETRIFIED_ACACIA_LOG.get());
		dropSelf(SaBlocks.PETRIFIED_DARK_OAK_LOG.get());
		dropSelf(SaBlocks.PETRIFIED_MANGROVE_LOG.get());
		dropSelf(SaBlocks.PETRIFIED_CHERRY_LOG.get());
		dropSelf(SaBlocks.PETRIFIED_SPRUCE_LEAVES.get());
		dropSelf(SaBlocks.PETRIFIED_BIRCH_LEAVES.get());
		dropSelf(SaBlocks.PETRIFIED_JUNGLE_LEAVES.get());
		dropSelf(SaBlocks.PETRIFIED_ACACIA_LEAVES.get());
		dropSelf(SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get());
		dropSelf(SaBlocks.PETRIFIED_MANGROVE_LEAVES.get());
		dropSelf(SaBlocks.PETRIFIED_CHERRY_LEAVES.get());
	}

	@NotNull
	@Override
	protected Iterable<Block> getKnownBlocks() {
		List<Block> blocks = new ArrayList<>(SaBlocks.BLOCK_REGISTER.getEntries().stream().map(e -> (Block)e.value()).toList());
		return blocks;
	}

	/**
	 * 让一组方块掉落自身。
	 *
	 * @param blocks 方块注册项列表
	 */
	protected void dropSelf(List<DeferredBlock<Block>> blocks) {
		for (DeferredBlock<Block> block : blocks) {
			dropSelf((Block)block.get());
		}
	}
}
