package ctn.stoneadventure.datagen.loot;

import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaItems;
import ctn.stonecraft.init.ScItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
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

public class SaBlockLootTable extends BlockLootSubProvider {
   public SaBlockLootTable(Provider lookupProvider) {
      super(Set.of(), FeatureFlags.DEFAULT_FLAGS, lookupProvider);
   }

   protected void generate() {
      this.add((Block)SaBlocks.STONE_ESSENCE_ORE.get(), this.createOreDrop((Block)SaBlocks.STONE_ESSENCE_ORE.get(), (Item)SaItems.RAW_STONE_ESSENCE.get()));
      this.add(
         (Block)SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(),
         this.createOreDrop((Block)SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(), (Item)SaItems.RAW_STONE_ESSENCE.get())
      );
      this.add((Block)SaBlocks.STONE_SUMMONER_ACTIVATED.get(), this.createSingleItemTable((ItemLike)SaBlocks.STONE_SUMMONER_ACTIVATED.get()));
      this.add(
         (Block)SaBlocks.MIMIC_STONE_FLOWER.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(LootItem.lootTableItem((ItemLike)SaItems.BUDDING_STONE.get()).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .when(LootItemRandomChanceCondition.randomChance(0.11F))
                  .add(LootItem.lootTableItem((ItemLike)SaItems.WITHERED_STONE.get()))
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .when(LootItemRandomChanceCondition.randomChance(0.35F))
                  .add(LootItem.lootTableItem((ItemLike)ScItems.STONE_SWEET_BERRIES.get()))
                  .add(LootItem.lootTableItem((ItemLike)ScItems.STONE_GLOW_BERRIES.get()))
                  .add(LootItem.lootTableItem((ItemLike)ScItems.STONE_CARROT.get()))
                  .add(LootItem.lootTableItem((ItemLike)ScItems.STONE_KELP.get()))
                  .add(LootItem.lootTableItem((ItemLike)ScItems.STONE_MELON_SLICE.get()))
                  .add(LootItem.lootTableItem((ItemLike)ScItems.STONE_POTATO.get()))
                  .add(LootItem.lootTableItem((ItemLike)ScItems.STONE_APPLE.get()))
            )
      );
      this.dropSelf((Block)SaBlocks.STONE_SMITHING_TABLE.get());
      this.dropSelf((Block)SaBlocks.STONE_CRAFTING_TABLE.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_HUSK.get());
      this.dropSelf((Block)SaBlocks.STONE_TOTEM_DOLL.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_OAK_LOG.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_OAK_LEAVES.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_SPRUCE_LOG.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_BIRCH_LOG.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_JUNGLE_LOG.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_ACACIA_LOG.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_DARK_OAK_LOG.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_MANGROVE_LOG.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_CHERRY_LOG.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_SPRUCE_LEAVES.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_BIRCH_LEAVES.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_JUNGLE_LEAVES.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_ACACIA_LEAVES.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_MANGROVE_LEAVES.get());
      this.dropSelf((Block)SaBlocks.PETRIFIED_CHERRY_LEAVES.get());
   }

   @NotNull
   protected Iterable<Block> getKnownBlocks() {
      List<Block> blocks = new ArrayList<>(SaBlocks.BLOCK_REGISTER.getEntries().stream().map(e -> (Block)e.value()).toList());
      return blocks;
   }

   protected void dropSelf(List<DeferredBlock<Block>> blocks) {
      for (DeferredBlock<Block> block : blocks) {
         this.dropSelf((Block)block.get());
      }
   }
}
