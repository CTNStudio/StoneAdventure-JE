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

public class SaI18JaJp extends LanguageProvider {
   public static final String[] GRADE = new String[]{" T1", " T2", " T3", " T4", " T5"};

   public SaI18JaJp(PackOutput output) {
      super(output, "stoneadventure", "ja_jp");
   }

   protected void addTranslations() {
      this.getModName("stoneadventure", "Stone Adventure");
      this.addSubtitle("sacrificial_blood_infusion", "血祭の瓶に注入");
      this.addSubtitle("poured_into_the_bottle", "血を瓶に注ぐ");
      this.add("stoneadventure.ersatz_blood_vial.chaos", "あなたは「混沌」を感じる");
      this.add("stoneadventure.blood_bottle.bad_taste", "まずい");
      this.add("effect.stoneadventure.petrification", "石化");
      this.add("container.stoneadventure.stone_crafting_table", "クラフト");
      this.add((Block)SaBlocks.OIL_BLOCK.get(), "石油");
      this.add((Item)SaItems.OIL_BUCKET.get(), "石油バケツ");
      this.add("fluid_type.stoneadventure.oil", "石油");
      this.add((Block)SaBlocks.MIMIC_STONE_FLOWER.get(), "擬態石華");
      this.add((Block)SaBlocks.STONE_SMITHING_TABLE.get(), "石の鍛冶台");
      this.add((Block)SaBlocks.STONE_ESSENCE_ORE.get(), "石髄鉱石");
      this.add((Block)SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(), "深層石髄鉱石");
      this.add((Item)SaItems.STONE_SUMMONER.get(), "血祭の石柱");
      this.add((Item)SaItems.STONE_SUMMONER_ACTIVATED.get(), "活性化した血祭の石柱");
      this.add((Block)SaBlocks.STONE_CRAFTING_TABLE.get(), "石の作業台");
      this.add((Block)SaBlocks.PETRIFIED_OAK_LOG.get(), "石化したオークの原木");
      this.add((Block)SaBlocks.PETRIFIED_OAK_LEAVES.get(), "石化したオークの葉");
      this.add((Block)SaBlocks.PETRIFIED_SPRUCE_LOG.get(), "石化したトウヒの原木");
      this.add((Block)SaBlocks.PETRIFIED_BIRCH_LOG.get(), "石化したシラカバの原木");
      this.add((Block)SaBlocks.PETRIFIED_JUNGLE_LOG.get(), "石化したジャングルの原木");
      this.add((Block)SaBlocks.PETRIFIED_ACACIA_LOG.get(), "石化したアカシアの原木");
      this.add((Block)SaBlocks.PETRIFIED_DARK_OAK_LOG.get(), "石化したダークオークの原木");
      this.add((Block)SaBlocks.PETRIFIED_MANGROVE_LOG.get(), "石化したマングローブの原木");
      this.add((Block)SaBlocks.PETRIFIED_CHERRY_LOG.get(), "石化したサクラの原木");
      this.add((Block)SaBlocks.PETRIFIED_SPRUCE_LEAVES.get(), "石化したトウヒの葉");
      this.add((Block)SaBlocks.PETRIFIED_BIRCH_LEAVES.get(), "石化したシラカバの葉");
      this.add((Block)SaBlocks.PETRIFIED_JUNGLE_LEAVES.get(), "石化したジャングルの葉");
      this.add((Block)SaBlocks.PETRIFIED_ACACIA_LEAVES.get(), "石化したアカシアの葉");
      this.add((Block)SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get(), "石化したダークオークの葉");
      this.add((Block)SaBlocks.PETRIFIED_MANGROVE_LEAVES.get(), "石化したマングローブの葉");
      this.add((Block)SaBlocks.PETRIFIED_CHERRY_LEAVES.get(), "石化したサクラの葉");
      this.add(SaCreativeModeTabs.STONE_ADVENTURE, "Stone Adventure");
      this.add(SaCreativeModeTabs.PETRIFIED_BLOCK, "Stone Adventure-石化ブロック");
      this.add((Item)SaItems.STONE_HEART.get(), "石の心");
      this.add((Item)SaItems.ABYSS_STONE_STAR.get(), "深淵の石の星");
      this.add((Item)SaItems.NETHER_STONE_STAR.get(), "ネザー石の星");
      this.add((Item)SaItems.END_STONE_STAR.get(), "エンド石の星");
      this.add((Item)SaItems.BUDDING_STONE.get(), "芽吹きの石");
      this.add((Item)SaItems.SACRIFICIAL_BLADE.get(), "生贄の短刀");
      this.add((Item)SaItems.VEILED_STONE.get(), "隠生の石");
      this.add((Item)SaItems.WITHERED_STONE.get(), "葬生の石");
      this.add((Item)SaItems.BURSTING_CORE.get(), "裂ける石核");
      this.add((Item)SaItems.HEAD_DEBRIS.get(), "頭蓋の残骸");
      this.add((Item)SaItems.LAVATIC_REMAINS.get(), "溶岩の遺骸");
      this.add((Item)SaItems.OILY_WITHERED_REMAINS.get(), "油分を含む枯化石");
      this.add((Item)SaItems.WITHERED_REMAINS.get(), "枯化石");
      this.add((Item)SaItems.HEAD_SHARD.get(), "頭蓋の欠片");
      this.add((Item)SaItems.STONE_TEAR.get(), "石化の涙");
      this.add((Item)SaItems.RAW_STONE_ESSENCE.get(), "原石髄");
      this.add((Item)SaItems.BLOOD_OFFERING_VIAL.get(), "血祭の瓶");
      this.add((Item)SaItems.STONE_ESSENCE.get(), "石髄");
      this.add((Item)SaItems.BLOOD_BOTTLE.get(), "血の瓶");
      this.add((Item)SaItems.ERSATZ_BLOOD_VIAL.get(), "贋血祭瓶");
      this.add((Item)SaItems.STONE_ESSENCE_CRYSTAL.get(), "晶石髄");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD.get(), "石髄はめ込み玉");
      this.add((Item)SaItems.EXPANSION_SLAB.get(), "拡張石板");
      this.add((Item)SaItems.SOLIDIFIED_SLAB.get(), "固化石板");
      this.add((Item)SaItems.ADVANCED_EXPANSION_SLAB.get(), "上級拡張石板");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get(), "石髄はめ込み玉·§a再生§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get(), "石髄はめ込み玉·§c戦意§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get(), "石髄はめ込み玉·§9暗視§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST.get(), "石髄はめ込み玉·§a生命力§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_STUN.get(), "石髄はめ込み玉·§8気絶§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_RESISTANCE.get(), "石髄はめ込み玉·§7耐性§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get(), "石髄はめ込み玉·§b浄化§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get(), "石髄はめ込み玉·§5盲目§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_WITHER.get(), "石髄はめ込み玉·§0凋零§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_COMBO.get(), "石髄はめ込み玉·§6連峰§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BLEEDING.get(), "石髄はめ込み玉·§c出血§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE.get(), "石髄はめ込み玉·§e蓄爆§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BULWARK.get(), "石髄はめ込み玉·§7堅壁§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE.get(), "石髄はめ込み玉·§c耐火§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_SPEED.get(), "石髄はめ込み玉·§b素早さ§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_KEEN.get(), "石髄はめ込み玉·§d鋭利§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_EXECUTE.get(), "石髄はめ込み玉·§4処刑§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_SUNDER.get(), "石髄はめ込み玉·§4破甲§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_DAZE.get(), "石髄はめ込み玉·§8眩暈§r");
      this.add((Block)SaBlocks.STONE_TOTEM_DOLL.get(), "石のトーテム人形");
      this.add("item.minecraft.potion.effect.blindness", "盲目のポーション");
      this.add("item.minecraft.potion.effect.longer_blindness", "盲目のポーション");
      this.add("item.minecraft.splash_potion.effect.blindness", "スプラッシュ盲目のポーション");
      this.add("item.minecraft.splash_potion.effect.longer_blindness", "スプラッシュ盲目のポーション");
      this.add("item.minecraft.lingering_potion.effect.blindness", "残留盲目のポーション");
      this.add("item.minecraft.lingering_potion.effect.longer_blindness", "残留盲目のポーション");
      this.add("item.minecraft.tipped_arrow.effect.blindness", "盲目の矢");
      this.add("item.minecraft.tipped_arrow.effect.longer_blindness", "盲目の矢");
      this.add("item.minecraft.potion.effect.growth", "萌芽のポーション");
      this.add("item.minecraft.splash_potion.effect.growth", "スプラッシュ萌芽のポーション");
      this.add("item.minecraft.lingering_potion.effect.growth", "残留萌芽のポーション");
      this.add("item.minecraft.tipped_arrow.effect.growth", "萌芽の矢");
      this.add("item.minecraft.potion.effect.corruption", "腐食のポーション");
      this.add("item.minecraft.splash_potion.effect.corruption", "スプラッシュ腐食のポーション");
      this.add("item.minecraft.lingering_potion.effect.corruption", "残留腐食のポーション");
      this.add("item.minecraft.tipped_arrow.effect.corruption", "腐食の矢");
      this.add(SaEntityTypes.STONE_GUARD.get(), "石のガード");
      this.add(SaEntityTypes.MOSSY_STONE_GUARD.get(), "苔石ガード");
      this.add(SaEntityTypes.MOLTEN_STONE_GUARD.get(), "溶石ガード");
      this.add(SaEntityTypes.SANDSTONE_GUARD.get(), "砂岩ガード");
      this.add(SaEntityTypes.DEEPSLATE_STONE_GUARD.get(), "深層岩ガード");
      this.add(SaEntityTypes.ELDER_STONE_GUARD.get(), "古石ガード");
      this.add(SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(), "溶石古ガード");
      this.add(SaEntityTypes.STONE_SHOOTER.get(), "石のシューター");
      this.add(SaEntityTypes.MOSSY_STONE_SHOOTER.get(), "苔石シューター");
      this.add(SaEntityTypes.SANDSTONE_SHOOTER.get(), "砂岩シューター");
      this.add(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(), "深層岩シューター");
      this.add(SaEntityTypes.MOLTEN_STONE_SHOOTER.get(), "溶石シューター");
      this.add(SaEntityTypes.STONE_PUPPET.get(), "石の傀儡");
      this.add(SaEntityTypes.MOLTEN_STONE_PUPPET.get(), "溶石傀儡");
      this.add(SaEntityTypes.ANCIENT_STONE_TOTEM.get(), "石のトーテム");
      this.add(SaEntityTypes.STONE_BLOCK.get(), "石ブロック");
      this.add(SaEntityTypes.SCULK_STATUE.get(), "スカルク石像");
      this.add(SaEntityTypes.STONE_VAGABOND.get(), "石の放浪者");
      this.add(SaEntityTypes.WANDERING_COLLECTOR.get(), "流浪の収集家");
      this.add(SaEntityTypes.STONE_VENDOR.get(), "石の行商人");
      this.add(SaEntityTypes.SNATCHER.get(), "略奪者");
      this.add(SaEntityTypes.SPIRE_REMNANT.get(), "高塔の残裔");
      this.add(SaEntityTypes.STONE_FISSURING_HUSK.get(), "裂け石殻");
      this.add(SaEntityTypes.ABYSSAL_SENTINEL.get(), "深淵の衛士");
      this.add(SaEntityTypes.ABYSS_WORM.get(), "深淵の蠕虫");
      this.add(SaEntityTypes.ABYSS_EYE.get(), "深淵の眼");
      this.add((Item)SaItems.ABYSS_WORM_SPAWN_EGG.get(), "深淵の蠕虫のスポーンエッグ");
      this.add((Item)SaItems.ABYSS_EYE_SPAWN_EGG.get(), "深淵の眼のスポーンエッグ");
      this.add((Item)SaItems.SPIRE_REMNANT_SPAWN_EGG.get(), "高塔の残裔のスポーンエッグ");
      this.add((Item)SaItems.ABYSSAL_SENTINEL_SPAWN_EGG.get(), "深淵の衛士のスポーンエッグ");
      this.add((Item)SaItems.STONE_GUARD_SPAWN_EGG.get(), "石のガードのスポーンエッグ");
      this.add((Item)SaItems.SCULK_STATUE_SPAWN_EGG.get(), "スカルク石像のスポーンエッグ");
      this.add((Item)SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get(), "苔石ガードのスポーンエッグ");
      this.add((Item)SaItems.STONE_VENDOR_SPAWN_EGG.get(), "石の行商人のスポーンエッグ");
      this.add((Item)SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get(), "流浪の収集家のスポーンエッグ");
      this.add((Item)SaItems.STONE_BLOCK_SPAWN_EGG.get(), "石ブロックのスポーンエッグ");
      this.add((Item)SaItems.SNATCHER_SPAWN_EGG.get(), "略奪者のスポーンエッグ");
      this.add((Item)SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get(), "溶石ガードのスポーンエッグ");
      this.add((Item)SaItems.SANDSTONE_GUARD_SPAWN_EGG.get(), "砂岩ガードのスポーンエッグ");
      this.add((Item)SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get(), "深層岩ガードのスポーンエッグ");
      this.add((Item)SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get(), "古石ガードのスポーンエッグ");
      this.add((Item)SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get(), "溶石古ガードのスポーンエッグ");
      this.add((Item)SaItems.STONE_SHOOTER_SPAWN_EGG.get(), "石のシューターのスポーンエッグ");
      this.add((Item)SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get(), "苔石シューターのスポーンエッグ");
      this.add((Item)SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get(), "砂岩シューターのスポーンエッグ");
      this.add((Item)SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get(), "深層岩シューターのスポーンエッグ");
      this.add((Item)SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get(), "溶石シューターのスポーンエッグ");
      this.add((Item)SaItems.STONE_PUPPET_SPAWN_EGG.get(), "石の傀儡のスポーンエッグ");
      this.add((Item)SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get(), "溶石傀儡のスポーンエッグ");
      this.add((Item)SaItems.STONE_VAGABOND_SPAWN_EGG.get(), "石の放浪者のスポーンエッグ");
      this.add((Item)SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get(), "石のトーテムのスポーンエッグ");
      this.add((Item)SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get(), "裂け石殻のスポーンエッグ");
      this.add((Item)SaItems.PALE_MARTYR_SPAWN_EGG.get(), "白衣の殉教者のスポーンエッグ");
      this.addEntitySubtitles("stone_guard", "石のガード");
      this.addEntitySubtitles("mossy_stone_guard", "苔石ガード");
      this.addSubtitle("stone_transform", "石ガードの変貌");
      this.addSubtitle("stone_transform2", "石シューターの変貌");
      this.addEntitySubtitles("molten_stone_guard", "溶石ガード");
      this.addEntitySubtitles("deepslate_stone_guard", "深層岩ガード");
      this.addEntitySubtitles("molten_elder_stone_guard", "溶石古ガード");
      this.addEntitySubtitles("stone_shooter", "石のシューター");
      this.addEntitySubtitles("mossy_stone_shooter", "苔石シューター");
      this.addEntitySubtitles("deepslate_stone_shooter", "深層岩シューター");
      this.addEntitySubtitles("sandstone_shooter", "砂岩シューター");
      this.addEntitySubtitles("molten_stone_shooter", "溶石シューター");
      this.add("container.stoneadventure.stone_smithing_table", "鍛造");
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
      this.addSubtitle(entityId + ".hurt", entityName + "：負傷");
      this.addSubtitle(entityId + ".death", entityName + "：死亡");
      this.addSubtitle(entityId + ".step", entityName + "：徘徊");
   }
}
