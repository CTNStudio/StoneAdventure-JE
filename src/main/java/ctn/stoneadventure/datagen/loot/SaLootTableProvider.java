package ctn.stoneadventure.datagen.loot;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableProvider.SubProviderEntry;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** 汇总方块与实体战利品表的数据生成入口。 */
public class SaLootTableProvider extends LootTableProvider {
	public SaLootTableProvider(PackOutput output, CompletableFuture<Provider> registries) {
		super(output, Collections.emptySet(), createTables(), registries);
	}

	/**
	 * 注册方块与实体两个战利品子生成器。
	 *
	 * @return 子生成器列表
	 */
	private static List<SubProviderEntry> createTables() {
		List<SubProviderEntry> tables = new ArrayList<>();
		tables.add(new SubProviderEntry(SaBlockLootTable::new, LootContextParamSets.BLOCK));
		tables.add(new SubProviderEntry(SaEntityLootTable::new, LootContextParamSets.ENTITY));
		return tables;
	}
}
