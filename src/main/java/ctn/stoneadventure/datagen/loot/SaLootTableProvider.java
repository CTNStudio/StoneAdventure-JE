package ctn.stoneadventure.datagen.loot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableProvider.SubProviderEntry;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

public class SaLootTableProvider extends LootTableProvider {
   public SaLootTableProvider(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, Collections.emptySet(), createTables(), registries);
   }

   private static List<SubProviderEntry> createTables() {
      List<SubProviderEntry> tables = new ArrayList<>();
      tables.add(new SubProviderEntry(SaBlockLootTable::new, LootContextParamSets.BLOCK));
      tables.add(new SubProviderEntry(SaEntityLootTable::new, LootContextParamSets.ENTITY));
      return tables;
   }
}
