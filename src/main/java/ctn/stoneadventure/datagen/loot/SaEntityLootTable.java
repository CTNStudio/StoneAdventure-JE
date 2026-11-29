package ctn.stoneadventure.datagen.loot;

import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaItems;
import ctn.stonecraft.init.ScItems;
import java.util.stream.Stream;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

public class SaEntityLootTable extends EntityLootSubProvider {
   private final Provider registries;

   public SaEntityLootTable(Provider registries) {
      super(FeatureFlags.REGISTRY.allFlags(), registries);
      this.registries = registries;
   }

   private Item item(String namespace, String path) {
      return (Item)this.registries
         .lookupOrThrow(Registries.ITEM)
         .getOrThrow(ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(namespace, path)))
         .value();
   }

   public void generate() {
      this.add(
         SaEntityTypes.ABYSS_WORM.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(Blocks.SCULK)
                        .setWeight(60)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.DEEPSLATE)
                        .setWeight(40)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.STONE_VAGABOND.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv3"))
                        .setWeight(10)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv2"))
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv1"))
                        .setWeight(40)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.COBBLESTONE)
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     ((Builder)LootItem.lootTableItem((ItemLike)SaItems.STONE_TEAR.get())
                           .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                           .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                           .when(LootItemKilledByPlayerCondition.killedByPlayer()))
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.5F, 1.0F))
                  )
            )
      );
      this.add(
         SaEntityTypes.STONE_FISSURING_HUSK.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv3"))
                        .setWeight(10)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv2"))
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv1"))
                        .setWeight(40)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.COBBLESTONE)
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     ((Builder)LootItem.lootTableItem((ItemLike)SaItems.BURSTING_CORE.get())
                           .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                           .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                           .when(LootItemKilledByPlayerCondition.killedByPlayer()))
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.5F, 1.0F))
                  )
            )
      );
      this.add(
         SaEntityTypes.STONE_BLOCK.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "stone_nugget")).apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 2.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.STONE_GUARD.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv3"))
                        .setWeight(10)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv2"))
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv1"))
                        .setWeight(40)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.COBBLESTONE)
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.STONE_SHOOTER.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv3"))
                        .setWeight(10)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv2"))
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv1"))
                        .setWeight(40)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.COBBLESTONE)
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .when(LootItemKilledByPlayerCondition.killedByPlayer())
                  .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.5F, 0.1F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "stone_arrow"))
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.MOSSY_STONE_GUARD.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_mossy_cobblestone_lv5"))
                        .setWeight(5)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_mossy_cobblestone_lv4"))
                        .setWeight(10)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_mossy_cobblestone_lv3"))
                        .setWeight(15)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_mossy_cobblestone_lv2"))
                        .setWeight(25)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_mossy_cobblestone_lv1"))
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.MOSSY_COBBLESTONE)
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .when(LootItemKilledByPlayerCondition.killedByPlayer())
                  .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.5F, 1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.VEILED_STONE.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.MOSSY_STONE_SHOOTER.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_mossy_cobblestone_lv3"))
                        .setWeight(15)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_mossy_cobblestone_lv2"))
                        .setWeight(25)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_mossy_cobblestone_lv1"))
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                  )
                  .add(LootItem.lootTableItem(Items.MOSSY_COBBLESTONE).setWeight(30).apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))))
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .when(LootItemKilledByPlayerCondition.killedByPlayer())
                  .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.5F, 1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.VEILED_STONE.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.MOLTEN_STONE_GUARD.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_blackstone_lv5"))
                        .setWeight(5)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_blackstone_lv4"))
                        .setWeight(10)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_blackstone_lv3"))
                        .setWeight(15)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_blackstone_lv2"))
                        .setWeight(25)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_blackstone_lv1"))
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.BLACKSTONE)
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .when(LootItemKilledByPlayerCondition.killedByPlayer())
                  .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.35F, 1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.LAVATIC_REMAINS.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.MOLTEN_STONE_SHOOTER.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv3"))
                        .setWeight(10)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv2"))
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv1"))
                        .setWeight(40)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.BLACKSTONE)
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .when(LootItemKilledByPlayerCondition.killedByPlayer())
                  .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.5F, 0.1F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "stone_arrow"))
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.LAVATIC_REMAINS.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.SANDSTONE_GUARD.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv3"))
                        .setWeight(10)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv2"))
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv1"))
                        .setWeight(40)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.SANDSTONE)
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .when(LootItemKilledByPlayerCondition.killedByPlayer())
                  .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 1.0F, 1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.WITHERED_REMAINS.get())
                        .setWeight(9)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.OILY_WITHERED_REMAINS.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.SANDSTONE_SHOOTER.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv3"))
                        .setWeight(10)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv2"))
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv1"))
                        .setWeight(40)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.SANDSTONE)
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .when(LootItemKilledByPlayerCondition.killedByPlayer())
                  .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 1.0F, 1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.WITHERED_REMAINS.get())
                        .setWeight(9)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.OILY_WITHERED_REMAINS.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.DEEPSLATE_STONE_GUARD.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobbled_deepslate_lv3"))
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobbled_deepslate_lv2"))
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobbled_deepslate_lv1"))
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.COBBLED_DEEPSLATE)
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv3"))
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv2"))
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv1"))
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.COBBLED_DEEPSLATE)
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .when(LootItemKilledByPlayerCondition.killedByPlayer())
                  .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.5F, 0.1F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "stone_arrow"))
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.ELDER_STONE_GUARD.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv3"))
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv2"))
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv1"))
                        .setWeight(40)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.COBBLESTONE)
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .when(LootItemKilledByPlayerCondition.killedByPlayer())
                  .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 1.0F, 1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.HEAD_DEBRIS.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv3"))
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv2"))
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv1"))
                        .setWeight(40)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.COBBLESTONE)
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .when(LootItemKilledByPlayerCondition.killedByPlayer())
                  .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 1.0F, 1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.HEAD_DEBRIS.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.LAVATIC_REMAINS.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.ANCIENT_STONE_TOTEM.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_stone_lv5"))
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0F, 16.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)ScItems.STONE_STAR.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)ScItems.STONE_COIN.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(32.0F, 64.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.INLAID_ESSENCE_BEAD.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.RAW_STONE_ESSENCE.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0F, 16.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .when(LootItemKilledByPlayerCondition.killedByPlayer())
                  .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 1.0F, 1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.STONE_TOTEM_DOLL.get())
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                  )
            )
      );
      this.add(
         SaEntityTypes.SNATCHER.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(LootItem.lootTableItem(Items.EMERALD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F))))
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     ((Builder)LootItem.lootTableItem((ItemLike)SaItems.VEILED_STONE.get())
                           .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                           .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                           .when(LootItemKilledByPlayerCondition.killedByPlayer()))
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.5F, 0.1F))
                  )
                  .add(
                     ((Builder)LootItem.lootTableItem((ItemLike)SaItems.WITHERED_REMAINS.get())
                           .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                           .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                           .when(LootItemKilledByPlayerCondition.killedByPlayer()))
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.5F, 0.1F))
                  )
                  .add(
                     ((Builder)LootItem.lootTableItem((ItemLike)SaItems.BURSTING_CORE.get())
                           .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                           .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                           .when(LootItemKilledByPlayerCondition.killedByPlayer()))
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.5F, 0.1F))
                  )
                  .add(
                     ((Builder)LootItem.lootTableItem((ItemLike)SaItems.LAVATIC_REMAINS.get())
                           .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                           .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                           .when(LootItemKilledByPlayerCondition.killedByPlayer()))
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.5F, 0.1F))
                  )
                  .add(
                     ((Builder)LootItem.lootTableItem((ItemLike)SaItems.STONE_TEAR.get())
                           .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                           .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                           .when(LootItemKilledByPlayerCondition.killedByPlayer()))
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.5F, 0.1F))
                  )
            )
      );
      this.add(
         SaEntityTypes.SCULK_STATUE.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv3"))
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv2"))
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv1"))
                        .setWeight(30)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
                  .add(
                     LootItem.lootTableItem(Items.COBBLED_DEEPSLATE)
                        .setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(Items.ECHO_SHARD)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                  )
            )
      );
      this.add(
         SaEntityTypes.SPIRE_REMNANT.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_cobblestone_lv3"))
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0F, 8.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(LootItem.lootTableItem((ItemLike)ScItems.STONE_COIN.get()).apply(SetItemCountFunction.setCount(UniformGenerator.between(8.0F, 16.0F))))
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.STONE_HEART.get())
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                  )
            )
      );
      this.add(
         SaEntityTypes.PALE_MARTYR.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem(this.item("stonecraft", "compressed_stone_lv5"))
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0F, 16.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)ScItems.STONE_STAR.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)ScItems.STONE_COIN.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(32.0F, 64.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.INLAID_ESSENCE_BEAD.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     LootItem.lootTableItem((ItemLike)SaItems.RAW_STONE_ESSENCE.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0F, 16.0F)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(
                     ((Builder)LootItem.lootTableItem((ItemLike)SaItems.STONE_TEAR.get())
                           .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                           .when(LootItemKilledByPlayerCondition.killedByPlayer()))
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 1.0F, 1.0F))
                  )
            )
      );
      this.add(SaEntityTypes.PALE_MARTYR_SHARD.get(), LootTable.lootTable());
   }

   protected Stream<EntityType<?>> getKnownEntityTypes() {
      return Stream.of(
         SaEntityTypes.STONE_GUARD.get(),
         SaEntityTypes.MOSSY_STONE_GUARD.get(),
         SaEntityTypes.MOLTEN_STONE_GUARD.get(),
         SaEntityTypes.SANDSTONE_GUARD.get(),
         SaEntityTypes.DEEPSLATE_STONE_GUARD.get(),
         SaEntityTypes.ELDER_STONE_GUARD.get(),
         SaEntityTypes.STONE_SHOOTER.get(),
         SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(),
         SaEntityTypes.MOSSY_STONE_SHOOTER.get(),
         SaEntityTypes.SANDSTONE_SHOOTER.get(),
         SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(),
         SaEntityTypes.MOLTEN_STONE_SHOOTER.get(),
         SaEntityTypes.ANCIENT_STONE_TOTEM.get(),
         SaEntityTypes.STONE_VAGABOND.get(),
         SaEntityTypes.STONE_BLOCK.get(),
         SaEntityTypes.SNATCHER.get(),
         SaEntityTypes.STONE_FISSURING_HUSK.get(),
         SaEntityTypes.SPIRE_REMNANT.get(),
         SaEntityTypes.ABYSS_WORM.get(),
         SaEntityTypes.SCULK_STATUE.get(),
         SaEntityTypes.PALE_MARTYR.get(),
         SaEntityTypes.PALE_MARTYR_SHARD.get()
      );
   }
}
