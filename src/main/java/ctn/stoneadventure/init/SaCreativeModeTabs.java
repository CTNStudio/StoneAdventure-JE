package ctn.stoneadventure.init;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.minecraft.world.item.CreativeModeTab.DisplayItemsGenerator;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

public class SaCreativeModeTabs {
   public static final DeferredRegister<CreativeModeTab> PROJECT_MOON_TAB_REGISTER = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "stoneadventure");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> STONE_ADVENTURE = register(
      "stone_adventure", name -> registerCreativeModeTab(name, (parameters, output) -> {
         output.accept((ItemLike)SaItems.SACRIFICIAL_BLADE.get());
         output.accept((ItemLike)SaItems.TRAIL_COMPASS.get());
         output.accept((ItemLike)SaItems.SEPTEM_SEAL_STONE.get());
         output.accept((ItemLike)SaItems.BUDDING_STONE.get());
         output.accept((ItemLike)SaItems.VEILED_STONE.get());
         output.accept((ItemLike)SaItems.STONE_HEART.get());
         output.accept((ItemLike)SaItems.WITHERED_STONE.get());
         output.accept((ItemLike)SaItems.BURSTING_CORE.get());
         output.accept((ItemLike)SaItems.HEAD_DEBRIS.get());
         output.accept((ItemLike)SaItems.HEAD_SHARD.get());
         output.accept((ItemLike)SaItems.LAVATIC_REMAINS.get());
         output.accept((ItemLike)SaItems.STONE_TEAR.get());
         output.accept((ItemLike)SaItems.WITHERED_REMAINS.get());
         output.accept((ItemLike)SaItems.OILY_WITHERED_REMAINS.get());
         output.accept((ItemLike)SaItems.RAW_STONE_ESSENCE.get());
         output.accept((ItemLike)SaItems.STONE_ESSENCE.get());
         output.accept((ItemLike)SaItems.STONE_ESSENCE_CRYSTAL.get());
         output.accept((ItemLike)SaItems.ABYSS_STONE_STAR.get());
         output.accept((ItemLike)SaItems.NETHER_STONE_STAR.get());
         output.accept((ItemLike)SaItems.END_STONE_STAR.get());
         output.accept((ItemLike)SaItems.BLOOD_BOTTLE.get());
         output.accept((ItemLike)SaItems.ERSATZ_BLOOD_VIAL.get());
         output.accept((ItemLike)SaItems.BLOOD_OFFERING_VIAL.get());
         output.accept((ItemLike)SaItems.POTION_OF_GROWTH.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_STUN.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_WITHER.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_DAZE.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_DASH.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_RETURN_BLADE.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_BLEEDING.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_COMBO.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_KEEN.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_EXECUTE.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_SUNDER.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_SONIC.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_RESISTANCE.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_BULWARK.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_COAGULATE_ARMOR.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_SPEED.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_VEIL.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_CONCUSS.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_UNPETRIFIED.get());
         output.accept((ItemLike)SaItems.INLAID_ESSENCE_BEAD_PETRIFICATION.get());
         output.accept((ItemLike)SaItems.TOTEM_OF_PETRIFICATION_WARD.get());
         output.accept((ItemLike)SaItems.EXPANSION_SLAB.get());
         output.accept((ItemLike)SaItems.SOLIDIFIED_SLAB.get());
         output.accept((ItemLike)SaItems.ADVANCED_EXPANSION_SLAB.get());
         output.accept(SaItems.OIL_BUCKET);
      }, () -> ((Item)SaItems.BUDDING_STONE.get()).getDefaultInstance())
   );
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> STONE_ADVENTURE_BLOCKS = register(
      "stone_adventure_blocks", name -> registerCreativeModeTab(name, (parameters, output) -> {
         output.accept((ItemLike)SaItems.STONE_ESSENCE_ORE.get());
         output.accept((ItemLike)SaItems.DEEPSLATE_STONE_ESSENCE_ORE.get());
         output.accept((ItemLike)SaItems.STONE_SUMMONER.get());
         output.accept((ItemLike)SaItems.STONE_SUMMONER_ACTIVATED.get());
         output.accept((ItemLike)SaItems.STONE_SMITHING_TABLE.get());
         output.accept((ItemLike)SaItems.STONE_CRAFTING_TABLE.get());
         output.accept((ItemLike)SaItems.STONE_TOTEM_DOLL.get());
         output.accept((ItemLike)SaItems.PETRIFIED_HUSK.get());
      }, () -> ((BlockItem)SaItems.STONE_SMITHING_TABLE.get()).getDefaultInstance())
   );
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> STONE_ADVENTURE_SPAWN_EGGS = register(
      "stone_adventure_spawn_eggs", name -> registerCreativeModeTab(name, (parameters, output) -> {
         output.accept((ItemLike)SaItems.STONE_GUARD_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.SANDSTONE_GUARD_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.STONE_SHOOTER_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.STONE_PUPPET_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.STONE_BLOCK_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.STONE_VAGABOND_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.STONE_VENDOR_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.SPIRE_REMNANT_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.SNATCHER_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.SCULK_STATUE_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.ABYSS_WORM_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.ABYSS_EYE_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.ABYSSAL_SENTINEL_SPAWN_EGG.get());
         output.accept((ItemLike)SaItems.PALE_MARTYR_SPAWN_EGG.get());
      }, () -> ((DeferredSpawnEggItem)SaItems.STONE_GUARD_SPAWN_EGG.get()).getDefaultInstance())
   );
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PETRIFIED_BLOCK = register(
      "petrified_block", name -> registerCreativeModeTab(name, (parameters, output) -> {
         output.accept((ItemLike)SaItems.PETRIFIED_OAK_LOG.get());
         output.accept(SaItems.PETRIFIED_SPRUCE_LOG);
         output.accept(SaItems.PETRIFIED_BIRCH_LOG);
         output.accept(SaItems.PETRIFIED_JUNGLE_LOG);
         output.accept(SaItems.PETRIFIED_ACACIA_LOG);
         output.accept(SaItems.PETRIFIED_DARK_OAK_LOG);
         output.accept(SaItems.PETRIFIED_MANGROVE_LOG);
         output.accept(SaItems.PETRIFIED_CHERRY_LOG);
         output.accept((ItemLike)SaItems.PETRIFIED_OAK_LEAVES.get());
         output.accept(SaItems.PETRIFIED_SPRUCE_LEAVES);
         output.accept(SaItems.PETRIFIED_BIRCH_LEAVES);
         output.accept(SaItems.PETRIFIED_JUNGLE_LEAVES);
         output.accept(SaItems.PETRIFIED_ACACIA_LEAVES);
         output.accept(SaItems.PETRIFIED_DARK_OAK_LEAVES);
         output.accept(SaItems.PETRIFIED_MANGROVE_LEAVES);
         output.accept(SaItems.PETRIFIED_CHERRY_LEAVES);
      }, () -> ((BlockItem)SaItems.PETRIFIED_OAK_LOG.get()).getDefaultInstance())
   );

   private static void outputEnchantmentBook(ItemDisplayParameters parameters, Output output, ResourceKey<Enchantment> stoneDestroyer) {
      parameters.holders().lookup(Registries.ENCHANTMENT).ifPresent(lookup -> generateEnchantmentBookTypesAllLevels(output, lookup, stoneDestroyer));
   }

   private static void generateEnchantmentBookTypesAllLevels(Output output, HolderLookup<Enchantment> enchantments, ResourceKey<Enchantment> resourceKey) {
      enchantments.listElements()
         .filter(reference -> reference.is(resourceKey))
         .flatMap(
            reference -> IntStream.rangeClosed(((Enchantment)reference.value()).getMinLevel(), ((Enchantment)reference.value()).getMaxLevel())
               .mapToObj(i -> EnchantedBookItem.createForEnchantment(new EnchantmentInstance(reference, i)))
         )
         .forEach(output::accept);
   }

   public static void registerBlockListItems(Output output, List<DeferredItem<BlockItem>> listItem) {
      for (DeferredItem<BlockItem> item : listItem) {
         output.accept(item);
      }
   }

   public static DeferredHolder<CreativeModeTab, CreativeModeTab> register(String name, Function<String, Builder> builder) {
      return PROJECT_MOON_TAB_REGISTER.register(name, builder.apply(name)::build);
   }

   public static Builder registerCreativeModeTab(
      String name, DisplayItemsGenerator displayItemsGenerator, Supplier<ItemStack> icon, ResourceKey<CreativeModeTab> withTabsBefore
   ) {
      return registerCreativeModeTab(name, displayItemsGenerator, icon).withTabsBefore(new ResourceKey[]{withTabsBefore});
   }

   public static Builder registerCreativeModeTab(String name, DisplayItemsGenerator displayItemsGenerator, Supplier<ItemStack> icon) {
      return registerCreativeModeTab(name, displayItemsGenerator).icon(icon);
   }

   public static Builder registerCreativeModeTab(String name, DisplayItemsGenerator displayItemsGenerator) {
      return CreativeModeTab.builder().title(getComponent(name)).displayItems(displayItemsGenerator);
   }

   @NotNull
   private static MutableComponent getComponent(String imagePath) {
      return Component.translatable("itemGroup.stoneadventure." + imagePath);
   }
}
