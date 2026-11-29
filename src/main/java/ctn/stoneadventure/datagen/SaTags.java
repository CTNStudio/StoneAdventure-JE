package ctn.stoneadventure.datagen;

import ctn.stoneadventure.StoneAdventure;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;

public class SaTags {
   public static class ScBiomes {
      public static final TagKey<Biome> TRAIL_COMPASS_TARGETS = TagKey.create(Registries.BIOME, StoneAdventure.path("trail_compass_targets"));

      protected static TagKey<Biome> createTag(String name) {
         return TagKey.create(Registries.BIOME, StoneAdventure.path(name));
      }
   }

   public static class ScBlocks {
      protected static TagKey<Block> createTag(String name) {
         return BlockTags.create(StoneAdventure.path(name));
      }

      protected static TagKey<Block> createCTag(String name) {
         return BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
      }

      protected static TagKey<Block> createMcTag(String name) {
         return BlockTags.create(ResourceLocation.withDefaultNamespace(name));
      }
   }

   public static class ScEnchantmentTags {
   }

   public static class ScEntityTypes {
      /** 石头生物：不参与石化，永远不会累积石化进度 */
      public static final TagKey<EntityType<?>> PETRIFICATION_IMMUNE = createTag("petrification_immune");

      protected static TagKey<EntityType<?>> createTag(String name) {
         return TagKey.create(Registries.ENTITY_TYPE, StoneAdventure.path(name));
      }
   }

   public static class ScItems {
      public static final TagKey<Item> BUDDING_STONE_FLOWERS = createTag("budding_stone_flowers");
      public static final TagKey<Item> FORGE_WEAPON_LV4 = createTag("forge_weapon_lv4");
      public static final TagKey<Item> FORGE_HAMMER_LV4 = createTag("forge_hammer_lv4");
      public static final TagKey<Item> FORGE_ARMOR_LV4 = createTag("forge_armor_lv4");
      public static final TagKey<Item> FORGE_SWORD_LV4 = createTag("forge_sword_lv4");
      public static final TagKey<Item> FORGE_LEGGINGS_LV4 = createTag("forge_leggings_lv4");
      public static final TagKey<Item> FORGE_BOOTS_LV4 = createTag("forge_boots_lv4");
      public static final TagKey<Item> FORGE_CHESTPLATE_LV4 = createTag("forge_chestplate_lv4");
      public static final TagKey<Item> FORGE_AXE_LV4 = createTag("forge_axe_lv4");
      public static final TagKey<Item> FORGE_HELMET_LV4 = createTag("forge_helmet_lv4");

      protected static TagKey<Item> createTag(String name) {
         return ItemTags.create(StoneAdventure.path(name));
      }

      protected static TagKey<Item> createCTag(String name) {
         return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
      }

      protected static TagKey<Item> createMcTag(String name) {
         return ItemTags.create(ResourceLocation.withDefaultNamespace(name));
      }
   }

   public static class ScStructures {
      public static final TagKey<Structure> TRAIL_COMPASS_TARGETS = TagKey.create(Registries.STRUCTURE, StoneAdventure.path("trail_compass_targets"));

      protected static TagKey<Structure> createTag(String name) {
         return TagKey.create(Registries.STRUCTURE, StoneAdventure.path(name));
      }
   }
}
