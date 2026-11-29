package ctn.stoneadventure.datagen;

import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaCreativeModeTabs;
import ctn.stoneadventure.init.SaEnchantments;
import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaItems;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

public class SaI18EnUs extends LanguageProvider {
   public static final String[] GRADE = new String[]{" Tier 1", " Tier 2", " Tier 3", " Tier 4", " Tier 5"};

   public SaI18EnUs(PackOutput output) {
      super(output, "stoneadventure", "en_us");
   }

   protected void addTranslations() {
      this.getModName("stoneadventure", "Stone Adventure");
      this.addSubtitle("sacrificial_blood_infusion", "Blood sacrifice vial infused");
      this.addSubtitle("poured_into_the_bottle", "Blood poured into the bottle");
      this.add("stoneadventure.ersatz_blood_vial.chaos", "You feel the «Chaos»");
      this.add("stoneadventure.blood_bottle.bad_taste", "Tastes bad");
      this.add("effect.stoneadventure.petrification", "Petrification");
      this.add("container.stoneadventure.stone_crafting_table", "Crafting");
      this.add((Block)SaBlocks.OIL_BLOCK.get(), "Oil");
      this.add((Item)SaItems.OIL_BUCKET.get(), "Oil Bucket");
      this.add("fluid_type.stoneadventure.oil", "Oil");
      this.add("fluid.stoneadventure.oil", "Oil");
      this.add("stoneadventure.petrified_husk.level_too_low", "Your soul is not yet attuned");
      this.add("stoneadventure.petrified_husk.awaken", "The petrified husk awakens");
      this.add("stoneadventure.pale_martyr.phase2", "The Pale Martyr tears open its shell");
      this.add("stoneadventure.pale_martyr.binding_hud", "Husk Resonance · Pale Martyr");
      this.add("stoneadventure.pale_martyr.binding_hint", "Right-click the petrified husk again to summon");
      this.add("stoneadventure.pale_martyr.binding_hint_low", "Reach level 55, then right-click the petrified husk again");
      this.add("stoneadventure.pale_martyr.binding_started", "The husk resonates with you; right-click again to summon");
      this.add((Block)SaBlocks.MIMIC_STONE_FLOWER.get(), "Mimic Stone Flower");
      this.add((Block)SaBlocks.STONE_SMITHING_TABLE.get(), "Stone Smithing Table");
      this.add((Block)SaBlocks.STONE_ESSENCE_ORE.get(), "Stone Essence Ore");
      this.add((Block)SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(), "Deepslate Stone Essence Ore");
      this.add((Item)SaItems.STONE_SUMMONER.get(), "Blood Sacrifice Pillar");
      this.add((Item)SaItems.STONE_SUMMONER_ACTIVATED.get(), "Activated Blood Sacrifice Pillar");
      this.add((Block)SaBlocks.STONE_CRAFTING_TABLE.get(), "Stone Crafting Table");
      this.add((Block)SaBlocks.PETRIFIED_OAK_LOG.get(), "Petrified Oak Log");
      this.add((Block)SaBlocks.PETRIFIED_OAK_LEAVES.get(), "Petrified Oak Leaves");
      this.add((Block)SaBlocks.PETRIFIED_SPRUCE_LOG.get(), "Petrified Spruce Log");
      this.add((Block)SaBlocks.PETRIFIED_BIRCH_LOG.get(), "Petrified Birch Log");
      this.add((Block)SaBlocks.PETRIFIED_JUNGLE_LOG.get(), "Petrified Jungle Log");
      this.add((Block)SaBlocks.PETRIFIED_ACACIA_LOG.get(), "Petrified Acacia Log");
      this.add((Block)SaBlocks.PETRIFIED_DARK_OAK_LOG.get(), "Petrified Dark Oak Log");
      this.add((Block)SaBlocks.PETRIFIED_MANGROVE_LOG.get(), "Petrified Mangrove Log");
      this.add((Block)SaBlocks.PETRIFIED_CHERRY_LOG.get(), "Petrified Cherry Log");
      this.add((Block)SaBlocks.PETRIFIED_SPRUCE_LEAVES.get(), "Petrified Spruce Leaves");
      this.add((Block)SaBlocks.PETRIFIED_BIRCH_LEAVES.get(), "Petrified Birch Leaves");
      this.add((Block)SaBlocks.PETRIFIED_JUNGLE_LEAVES.get(), "Petrified Jungle Leaves");
      this.add((Block)SaBlocks.PETRIFIED_ACACIA_LEAVES.get(), "Petrified Acacia Leaves");
      this.add((Block)SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get(), "Petrified Dark Oak Leaves");
      this.add((Block)SaBlocks.PETRIFIED_MANGROVE_LEAVES.get(), "Petrified Mangrove Leaves");
      this.add((Block)SaBlocks.PETRIFIED_CHERRY_LEAVES.get(), "Petrified Cherry Leaves");
      this.add(SaCreativeModeTabs.STONE_ADVENTURE, "Stone Adventure");
      this.add(SaCreativeModeTabs.STONE_ADVENTURE_BLOCKS, "Stone Adventure-Blocks");
      this.add(SaCreativeModeTabs.STONE_ADVENTURE_SPAWN_EGGS, "Stone Adventure-Spawn Eggs");
      this.add(SaCreativeModeTabs.PETRIFIED_BLOCK, "Stone Adventure-Petrified Blocks");
      this.add((Item)SaItems.STONE_HEART.get(), "Stone Heart");
      this.add((Item)SaItems.ABYSS_STONE_STAR.get(), "Abyssal Stone Star");
      this.add((Item)SaItems.NETHER_STONE_STAR.get(), "Nether Stone Star");
      this.add((Item)SaItems.END_STONE_STAR.get(), "End Stone Star");
      this.add((Item)SaItems.BUDDING_STONE.get(), "Budding Stone");
      this.add((Item)SaItems.SACRIFICIAL_BLADE.get(), "Sacrificial Dagger");
      this.add((Item)SaItems.VEILED_STONE.get(), "Veiled Stone");
      this.add((Item)SaItems.WITHERED_STONE.get(), "Withered Stone");
      this.add((Item)SaItems.BURSTING_CORE.get(), "Bursting Core");
      this.add((Item)SaItems.HEAD_DEBRIS.get(), "Head Debris");
      this.add((Item)SaItems.LAVATIC_REMAINS.get(), "Lavatic Remains");
      this.add((Item)SaItems.OILY_WITHERED_REMAINS.get(), "Oily Withered Fossil");
      this.add((Item)SaItems.WITHERED_REMAINS.get(), "Withered Fossil");
      this.add((Item)SaItems.HEAD_SHARD.get(), "Head Shard");
      this.add((Item)SaItems.STONE_TEAR.get(), "Stone Tear");
      this.add((Item)SaItems.RAW_STONE_ESSENCE.get(), "Raw Stone Essence");
      this.add((Item)SaItems.BLOOD_OFFERING_VIAL.get(), "Blood Offering Vial");
      this.add((Item)SaItems.STONE_ESSENCE.get(), "Stone Essence");
      this.add((Item)SaItems.BLOOD_BOTTLE.get(), "Blood Bottle");
      this.add((Item)SaItems.ERSATZ_BLOOD_VIAL.get(), "Ersatz Blood Vial");
      this.add((Item)SaItems.STONE_ESSENCE_CRYSTAL.get(), "Stone Essence Crystal");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD.get(), "Essence-Inlaid Bead");
      this.add((Item)SaItems.EXPANSION_SLAB.get(), "Expansion Slab");
      this.add((Item)SaItems.SOLIDIFIED_SLAB.get(), "Solidified Slab");
      this.add((Item)SaItems.ADVANCED_EXPANSION_SLAB.get(), "Advanced Expansion Slab");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get(), "Essence-Inlaid Bead·§aRegeneration§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get(), "Essence-Inlaid Bead·§cBattle Fury§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get(), "Essence-Inlaid Bead·§9Night Vision§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST.get(), "Essence-Inlaid Bead·§aHealth Boost§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_STUN.get(), "Essence-Inlaid Bead·§8Stun§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_RESISTANCE.get(), "Essence-Inlaid Bead·§7Resistance§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get(), "Essence-Inlaid Bead·§bCleansing§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get(), "Essence-Inlaid Bead·§5Blindness§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_WITHER.get(), "Essence-Inlaid Bead·§0Wither§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_COMBO.get(), "Essence-Inlaid Bead·§6Combo§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BLEEDING.get(), "Essence-Inlaid Bead·§cBleeding§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE.get(), "Essence-Inlaid Bead·§eAccumulate§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BULWARK.get(), "Essence-Inlaid Bead·§7Bulwark§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE.get(), "Essence-Inlaid Bead·§cFire Resistance§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_SPEED.get(), "Essence-Inlaid Bead·§bSpeed§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_KEEN.get(), "Essence-Inlaid Bead·§dKeen§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_EXECUTE.get(), "Essence-Inlaid Bead·§4Execute§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_SUNDER.get(), "Essence-Inlaid Bead·§4Sunder§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_DAZE.get(), "Essence-Inlaid Bead·§8Daze§r");
      this.add((Block)SaBlocks.STONE_TOTEM_DOLL.get(), "Stone Totem Doll");
      this.add("item.minecraft.potion.effect.blindness", "Potion of Blindness");
      this.add("item.minecraft.potion.effect.longer_blindness", "Potion of Blindness");
      this.add("item.minecraft.splash_potion.effect.blindness", "Splash Potion of Blindness");
      this.add("item.minecraft.splash_potion.effect.longer_blindness", "Splash Potion of Blindness");
      this.add("item.minecraft.lingering_potion.effect.blindness", "Lingering Potion of Blindness");
      this.add("item.minecraft.lingering_potion.effect.longer_blindness", "Lingering Potion of Blindness");
      this.add("item.minecraft.tipped_arrow.effect.blindness", "Arrow of Blindness");
      this.add("item.minecraft.tipped_arrow.effect.longer_blindness", "Arrow of Blindness");
      this.add("item.minecraft.potion.effect.growth", "Potion of Growth");
      this.add("item.minecraft.splash_potion.effect.growth", "Splash Potion of Growth");
      this.add("item.minecraft.lingering_potion.effect.growth", "Lingering Potion of Growth");
      this.add("item.minecraft.tipped_arrow.effect.growth", "Arrow of Growth");
      this.add("item.stoneadventure.potion_of_growth", "Potion of Growth");
      this.add("item.stoneadventure.potion_of_growth.effect.growth", "Potion of Growth");
      this.add("item.minecraft.potion.effect.corruption", "Potion of Corruption");
      this.add("item.minecraft.splash_potion.effect.corruption", "Splash Potion of Corruption");
      this.add("item.minecraft.lingering_potion.effect.corruption", "Lingering Potion of Corruption");
      this.add("item.minecraft.tipped_arrow.effect.corruption", "Arrow of Corruption");
      this.add(SaEntityTypes.STONE_GUARD.get(), "Stone Guard");
      this.add(SaEntityTypes.MOSSY_STONE_GUARD.get(), "Mossy Stone Guard");
      this.add(SaEntityTypes.MOLTEN_STONE_GUARD.get(), "Molten Stone Guard");
      this.add(SaEntityTypes.SANDSTONE_GUARD.get(), "Sandstone Guard");
      this.add(SaEntityTypes.DEEPSLATE_STONE_GUARD.get(), "Deepslate Guard");
      this.add(SaEntityTypes.ELDER_STONE_GUARD.get(), "Elder Stone Guard");
      this.add(SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(), "Molten Elder Stone Guard");
      this.add(SaEntityTypes.STONE_SHOOTER.get(), "Stone Shooter");
      this.add(SaEntityTypes.MOSSY_STONE_SHOOTER.get(), "Mossy Stone Shooter");
      this.add(SaEntityTypes.SANDSTONE_SHOOTER.get(), "Sandstone Shooter");
      this.add(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(), "Deepslate Shooter");
      this.add(SaEntityTypes.MOLTEN_STONE_SHOOTER.get(), "Molten Stone Shooter");
      this.add(SaEntityTypes.STONE_PUPPET.get(), "Stone Puppet");
      this.add(SaEntityTypes.MOLTEN_STONE_PUPPET.get(), "Molten Stone Puppet");
      this.add(SaEntityTypes.ANCIENT_STONE_TOTEM.get(), "Stone Totem");
      this.add(SaEntityTypes.STONE_BLOCK.get(), "Stone Block");
      this.add(SaEntityTypes.SCULK_STATUE.get(), "Sculk Statue");
      this.add(SaEntityTypes.STONE_VAGABOND.get(), "Stone Vagabond");
      this.add(SaEntityTypes.WANDERING_COLLECTOR.get(), "Wandering Collector");
      this.add(SaEntityTypes.STONE_VENDOR.get(), "Stone Vendor");
      this.add(SaEntityTypes.SNATCHER.get(), "Snatcher");
      this.add(SaEntityTypes.SPIRE_REMNANT.get(), "Spire Remnant");
      this.add(SaEntityTypes.STONE_FISSURING_HUSK.get(), "Stone Fissuring Husk");
      this.add(SaEntityTypes.ABYSSAL_SENTINEL.get(), "Abyssal Sentinel");
      this.add(SaEntityTypes.ABYSS_WORM.get(), "Abyss Worm");
      this.add(SaEntityTypes.ABYSS_EYE.get(), "Abyss Eye");
      this.add((Item)SaItems.ABYSS_WORM_SPAWN_EGG.get(), "Abyss Worm Spawn Egg");
      this.add((Item)SaItems.ABYSS_EYE_SPAWN_EGG.get(), "Abyss Eye Spawn Egg");
      this.add((Item)SaItems.SPIRE_REMNANT_SPAWN_EGG.get(), "Spire Remnant Spawn Egg");
      this.add((Item)SaItems.ABYSSAL_SENTINEL_SPAWN_EGG.get(), "Abyssal Sentinel Spawn Egg");
      this.add((Item)SaItems.STONE_GUARD_SPAWN_EGG.get(), "Stone Guard Spawn Egg");
      this.add((Item)SaItems.SCULK_STATUE_SPAWN_EGG.get(), "Sculk Statue Spawn Egg");
      this.add((Item)SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get(), "Mossy Stone Guard Spawn Egg");
      this.add((Item)SaItems.STONE_VENDOR_SPAWN_EGG.get(), "Stone Vendor Spawn Egg");
      this.add((Item)SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get(), "Wandering Collector Spawn Egg");
      this.add((Item)SaItems.STONE_BLOCK_SPAWN_EGG.get(), "Stone Block Spawn Egg");
      this.add((Item)SaItems.SNATCHER_SPAWN_EGG.get(), "Snatcher Spawn Egg");
      this.add((Item)SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get(), "Molten Stone Guard Spawn Egg");
      this.add((Item)SaItems.SANDSTONE_GUARD_SPAWN_EGG.get(), "Sandstone Guard Spawn Egg");
      this.add((Item)SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get(), "Deepslate Guard Spawn Egg");
      this.add((Item)SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get(), "Elder Stone Guard Spawn Egg");
      this.add((Item)SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get(), "Molten Elder Stone Guard Spawn Egg");
      this.add((Item)SaItems.STONE_SHOOTER_SPAWN_EGG.get(), "Stone Shooter Spawn Egg");
      this.add((Item)SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get(), "Mossy Stone Shooter Spawn Egg");
      this.add((Item)SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get(), "Sandstone Shooter Spawn Egg");
      this.add((Item)SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get(), "Deepslate Shooter Spawn Egg");
      this.add((Item)SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get(), "Molten Stone Shooter Spawn Egg");
      this.add((Item)SaItems.STONE_PUPPET_SPAWN_EGG.get(), "Stone Puppet Spawn Egg");
      this.add((Item)SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get(), "Molten Stone Puppet Spawn Egg");
      this.add((Item)SaItems.STONE_VAGABOND_SPAWN_EGG.get(), "Stone Vagabond Spawn Egg");
      this.add((Item)SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get(), "Stone Totem Spawn Egg");
      this.add((Item)SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get(), "Stone Fissuring Husk Spawn Egg");
      this.add((Item)SaItems.PALE_MARTYR_SPAWN_EGG.get(), "Pale Martyr Spawn Egg");
      this.addEntitySubtitles("stone_guard", "Stone Guard");
      this.addEntitySubtitles("mossy_stone_guard", "Mossy Stone Guard");
      this.addSubtitle("stone_transform", "Stone Guard Transformation");
      this.addSubtitle("stone_transform2", "Stone Shooter Transformation");
      this.addEntitySubtitles("molten_stone_guard", "Molten Stone Guard");
      this.addEntitySubtitles("deepslate_stone_guard", "Deepslate Guard");
      this.addEntitySubtitles("molten_elder_stone_guard", "Molten Elder Stone Guard");
      this.addEntitySubtitles("stone_shooter", "Stone Shooter");
      this.addEntitySubtitles("mossy_stone_shooter", "Mossy Stone Shooter");
      this.addEntitySubtitles("deepslate_stone_shooter", "Deepslate Shooter");
      this.addEntitySubtitles("sandstone_shooter", "Sandstone Shooter");
      this.addEntitySubtitles("molten_stone_shooter", "Molten Stone Shooter");
      this.add("container.stoneadventure.stone_smithing_table", "Smithing");
   }

   public void addBlocks(List<DeferredBlock<Block>> blocks, String name) {
      int i = 0;

      for (int blocksSize = blocks.size(); i < blocksSize; i++) {
         this.add((Block)blocks.get(i).get(), name + GRADE[i]);
      }
   }

   public <R, T extends R> void add(DeferredHolder<R, T> itemGroup, String name) {
      this.add("itemGroup." + itemGroup.getId().toString().replace(":", "."), name);
   }

   private void getModName(String modid, String name) {
      this.add("pack." + modid + ".description", name);
   }

   public void addEnchantment(ResourceKey<Enchantment> enchantment, String name) {
      this.add(SaEnchantments.getEnchantmentTranslatable(enchantment), name);
   }

   private void addAdvancement(String key, String titleName, String descriptionName) {
      this.addAdvancementTitle(key, titleName);
      this.addAdvancementDescription(key, descriptionName);
   }

   private void addAdvancementTitle(String title, String name) {
      this.add("advancements.%s.%s.title".formatted("stoneadventure", title), name);
   }

   private void addAdvancementDescription(String description, String name) {
      this.add("advancements.%s.%s.description".formatted("stoneadventure", description), name);
   }

   private void add(Component key, String name) {
      this.add(key.getString(), name);
   }

   public void addItems(List<DeferredItem<Item>> item, String name) {
      int i = 0;

      for (int blocksSize = item.size(); i < blocksSize; i++) {
         this.add(item.get(i).asItem(), name + GRADE[i]);
      }
   }

   public void addConfig(String configKey, String translationDescribe, String commentDescribe) {
      this.add(translationKey(configKey), translationDescribe);
      this.add(commentKey(configKey), commentDescribe);
   }

   public static String translationKey(String string) {
      return "stoneadventure.configgui." + string;
   }

   public static String commentKey(String string) {
      return "stoneadventure.configgui." + string + ".tooltip";
   }

   public void addConfig(String configKey, String translationDescribe) {
      this.add(translationKey(configKey), translationDescribe);
   }

   public <T> void addAttribute(Supplier<DataComponentType<T>> dataComponentType, String name) {
      this.add(dataComponentType.get().toString(), name);
   }

   public void addAttribute(Holder<Attribute> attributeHolder, String name) {
      this.add(((Attribute)attributeHolder.value()).getDescriptionId(), name);
   }

   public void addDeathMessage(ResourceKey<DamageType> damageType, String name) {
      this.add("death.attack." + damageType.location().getPath(), name);
   }

   public void addSubtitle(String path, String name) {
      this.add("subtitles.stoneadventure." + path, name);
   }

   public void addEntitySubtitles(String entityId, String entityName) {
      this.addSubtitle(entityId + ".hurt", entityName + ": Hurt");
      this.addSubtitle(entityId + ".death", entityName + ": Death");
      this.addSubtitle(entityId + ".step", entityName + ": Wanders");
   }
}
