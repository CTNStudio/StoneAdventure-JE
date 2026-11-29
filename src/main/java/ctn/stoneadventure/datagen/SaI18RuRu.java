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

public class SaI18RuRu extends LanguageProvider {
   public static final String[] GRADE = new String[]{", уровень 1", ", уровень 2", ", уровень 3", ", уровень 4", ", уровень 5"};

   public SaI18RuRu(PackOutput output) {
      super(output, "stoneadventure", "ru_ru");
   }

   protected void addTranslations() {
      this.getModName("stoneadventure", "Stone Adventure");
      this.addSubtitle("sacrificial_blood_infusion", "Наполнение кровавого сосуда");
      this.addSubtitle("poured_into_the_bottle", "Кровь налита в бутыль");
      this.add("stoneadventure.ersatz_blood_vial.chaos", "Вы чувствуете «Хаос»");
      this.add("stoneadventure.blood_bottle.bad_taste", "Невкусно");
      this.add("effect.stoneadventure.petrification", "Окаменение");
      this.add("container.stoneadventure.stone_crafting_table", "Крафт");
      this.add((Block)SaBlocks.OIL_BLOCK.get(), "Нефть");
      this.add((Item)SaItems.OIL_BUCKET.get(), "Бочка нефти");
      this.add("fluid_type.stoneadventure.oil", "Нефть");
      this.add((Block)SaBlocks.MIMIC_STONE_FLOWER.get(), "Каменный цветок-обманка");
      this.add((Block)SaBlocks.STONE_SMITHING_TABLE.get(), "Каменная кузница");
      this.add((Block)SaBlocks.STONE_ESSENCE_ORE.get(), "Руда каменной эссенции");
      this.add((Block)SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(), "Нижнеруд каменной эссенции");
      this.add((Item)SaItems.STONE_SUMMONER.get(), "Кровавый жертвенный столб");
      this.add((Item)SaItems.STONE_SUMMONER_ACTIVATED.get(), "Активированный жертвенный столб");
      this.add((Block)SaBlocks.STONE_CRAFTING_TABLE.get(), "Каменный верстак");
      this.add((Block)SaBlocks.PETRIFIED_OAK_LOG.get(), "Окаменевший дубовый брус");
      this.add((Block)SaBlocks.PETRIFIED_OAK_LEAVES.get(), "Окаменевшая дубовая листва");
      this.add((Block)SaBlocks.PETRIFIED_SPRUCE_LOG.get(), "Окаменевший еловый брус");
      this.add((Block)SaBlocks.PETRIFIED_BIRCH_LOG.get(), "Окаменевший берёзовый брус");
      this.add((Block)SaBlocks.PETRIFIED_JUNGLE_LOG.get(), "Окаменевший тропический брус");
      this.add((Block)SaBlocks.PETRIFIED_ACACIA_LOG.get(), "Окаменевший акациевый брус");
      this.add((Block)SaBlocks.PETRIFIED_DARK_OAK_LOG.get(), "Окаменевший тёмно-дубовый брус");
      this.add((Block)SaBlocks.PETRIFIED_MANGROVE_LOG.get(), "Окаменевший мангровый брус");
      this.add((Block)SaBlocks.PETRIFIED_CHERRY_LOG.get(), "Окаменевший вишнёвый брус");
      this.add((Block)SaBlocks.PETRIFIED_SPRUCE_LEAVES.get(), "Окаменевшая еловая листва");
      this.add((Block)SaBlocks.PETRIFIED_BIRCH_LEAVES.get(), "Окаменевшая берёзовая листва");
      this.add((Block)SaBlocks.PETRIFIED_JUNGLE_LEAVES.get(), "Окаменевшая тропическая листва");
      this.add((Block)SaBlocks.PETRIFIED_ACACIA_LEAVES.get(), "Окаменевшая акациевая листва");
      this.add((Block)SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get(), "Окаменевшая тёмно-дубовая листва");
      this.add((Block)SaBlocks.PETRIFIED_MANGROVE_LEAVES.get(), "Окаменевшая мангровая листва");
      this.add((Block)SaBlocks.PETRIFIED_CHERRY_LEAVES.get(), "Окаменевшая вишнёвая листва");
      this.add(SaCreativeModeTabs.STONE_ADVENTURE, "Stone Adventure");
      this.add(SaCreativeModeTabs.PETRIFIED_BLOCK, "Stone Adventure-Окаменевшие блоки");
      this.add((Item)SaItems.STONE_HEART.get(), "Каменное сердце");
      this.add((Item)SaItems.ABYSS_STONE_STAR.get(), "Звезда бездны");
      this.add((Item)SaItems.NETHER_STONE_STAR.get(), "Звезда нижнего мира");
      this.add((Item)SaItems.END_STONE_STAR.get(), "Звезда Энда");
      this.add((Item)SaItems.BUDDING_STONE.get(), "Пробуждающийся камень");
      this.add((Item)SaItems.SACRIFICIAL_BLADE.get(), "Жертвенный клинок");
      this.add((Item)SaItems.VEILED_STONE.get(), "Сокрытый камень");
      this.add((Item)SaItems.WITHERED_STONE.get(), "Мёртвый камень");
      this.add((Item)SaItems.BURSTING_CORE.get(), "Расколотое ядро");
      this.add((Item)SaItems.HEAD_DEBRIS.get(), "Обломок головы");
      this.add((Item)SaItems.LAVATIC_REMAINS.get(), "Лавовый остаток");
      this.add((Item)SaItems.OILY_WITHERED_REMAINS.get(), "Маслянистый окаменелый труп");
      this.add((Item)SaItems.WITHERED_REMAINS.get(), "Окаменелый труп");
      this.add((Item)SaItems.HEAD_SHARD.get(), "Черепный осколок");
      this.add((Item)SaItems.STONE_TEAR.get(), "Слеза окаменения");
      this.add((Item)SaItems.RAW_STONE_ESSENCE.get(), "Сырая каменная эссенция");
      this.add((Item)SaItems.BLOOD_OFFERING_VIAL.get(), "Сосуд жертвенной крови");
      this.add((Item)SaItems.STONE_ESSENCE.get(), "Каменная эссенция");
      this.add((Item)SaItems.BLOOD_BOTTLE.get(), "Бутыль крови");
      this.add((Item)SaItems.ERSATZ_BLOOD_VIAL.get(), "Поддельный кровавый сосуд");
      this.add((Item)SaItems.STONE_ESSENCE_CRYSTAL.get(), "Кристаллическая эссенция");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD.get(), "Бусина каменной эссенции");
      this.add((Item)SaItems.EXPANSION_SLAB.get(), "Расширяющая плита");
      this.add((Item)SaItems.SOLIDIFIED_SLAB.get(), "Затвердевшая плита");
      this.add((Item)SaItems.ADVANCED_EXPANSION_SLAB.get(), "Улучшенная расширяющая плита");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get(), "Бусина эссенции·§aРегенерация§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get(), "Бусина эссенции·§cБоевой дух§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get(), "Бусина эссенции·§9Ночное зрение§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST.get(), "Бусина эссенции·§aЗдоровье§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_STUN.get(), "Бусина эссенции·§8Оглушение§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_RESISTANCE.get(), "Бусина эссенции·§7Сопротивление§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get(), "Бусина эссенции·§bОчищение§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get(), "Бусина эссенции·§5Слепота§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_WITHER.get(), "Бусина эссенции·§0Иссушение§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_COMBO.get(), "Бусина эссенции·§6Комбо§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BLEEDING.get(), "Бусина эссенции·§cКровотечение§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE.get(), "Бусина эссенции·§eНакопление§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BULWARK.get(), "Бусина эссенции·§7Стена§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE.get(), "Бусина эссенции·§cОгнестойкость§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_SPEED.get(), "Бусина эссенции·§bСкорость§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_KEEN.get(), "Бусина эссенции·§dОстрота§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_EXECUTE.get(), "Бусина эссенции·§4Исполнение§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_SUNDER.get(), "Бусина эссенции·§4Бронебой§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_DAZE.get(), "Бусина эссенции·§8Дурман§r");
      this.add((Block)SaBlocks.STONE_TOTEM_DOLL.get(), "Каменная фигурка тотема");
      this.add("item.minecraft.potion.effect.blindness", "Зелье слепоты");
      this.add("item.minecraft.potion.effect.longer_blindness", "Зелье слепоты");
      this.add("item.minecraft.splash_potion.effect.blindness", "Взрывное зелье слепоты");
      this.add("item.minecraft.splash_potion.effect.longer_blindness", "Взрывное зелье слепоты");
      this.add("item.minecraft.lingering_potion.effect.blindness", "Оседающее зелье слепоты");
      this.add("item.minecraft.lingering_potion.effect.longer_blindness", "Оседающее зелье слепоты");
      this.add("item.minecraft.tipped_arrow.effect.blindness", "Стрела слепоты");
      this.add("item.minecraft.tipped_arrow.effect.longer_blindness", "Стрела слепоты");
      this.add("item.minecraft.potion.effect.growth", "Зелье роста");
      this.add("item.minecraft.splash_potion.effect.growth", "Взрывное зелье роста");
      this.add("item.minecraft.lingering_potion.effect.growth", "Оседающее зелье роста");
      this.add("item.minecraft.tipped_arrow.effect.growth", "Стрела роста");
      this.add("item.minecraft.potion.effect.corruption", "Зелье порчи");
      this.add("item.minecraft.splash_potion.effect.corruption", "Взрывное зелье порчи");
      this.add("item.minecraft.lingering_potion.effect.corruption", "Оседающее зелье порчи");
      this.add("item.minecraft.tipped_arrow.effect.corruption", "Стрела порчи");
      this.add(SaEntityTypes.STONE_GUARD.get(), "Каменный страж");
      this.add(SaEntityTypes.MOSSY_STONE_GUARD.get(), "Замшелый каменный страж");
      this.add(SaEntityTypes.MOLTEN_STONE_GUARD.get(), "Расплавленный каменный страж");
      this.add(SaEntityTypes.SANDSTONE_GUARD.get(), "Песчаный страж");
      this.add(SaEntityTypes.DEEPSLATE_STONE_GUARD.get(), "Сланцевый страж");
      this.add(SaEntityTypes.ELDER_STONE_GUARD.get(), "Древний каменный страж");
      this.add(SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(), "Расплавленный древний страж");
      this.add(SaEntityTypes.STONE_SHOOTER.get(), "Каменный стрелок");
      this.add(SaEntityTypes.MOSSY_STONE_SHOOTER.get(), "Замшелый каменный стрелок");
      this.add(SaEntityTypes.SANDSTONE_SHOOTER.get(), "Песчаный стрелок");
      this.add(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(), "Сланцевый стрелок");
      this.add(SaEntityTypes.MOLTEN_STONE_SHOOTER.get(), "Расплавленный каменный стрелок");
      this.add(SaEntityTypes.STONE_PUPPET.get(), "Каменная кукла");
      this.add(SaEntityTypes.MOLTEN_STONE_PUPPET.get(), "Расплавленная каменная кукла");
      this.add(SaEntityTypes.ANCIENT_STONE_TOTEM.get(), "Каменный тотем");
      this.add(SaEntityTypes.STONE_BLOCK.get(), "Каменный блок");
      this.add(SaEntityTypes.SCULK_STATUE.get(), "Скулковая статуя");
      this.add(SaEntityTypes.STONE_VAGABOND.get(), "Каменный бродяга");
      this.add(SaEntityTypes.WANDERING_COLLECTOR.get(), "Странствующий коллекционер");
      this.add(SaEntityTypes.STONE_VENDOR.get(), "Каменный торговец");
      this.add(SaEntityTypes.SNATCHER.get(), "Хищник");
      this.add(SaEntityTypes.SPIRE_REMNANT.get(), "Остаток шпиля");
      this.add(SaEntityTypes.STONE_FISSURING_HUSK.get(), "Расколотая каменная оболочка");
      this.add(SaEntityTypes.ABYSSAL_SENTINEL.get(), "Страж бездны");
      this.add(SaEntityTypes.ABYSS_WORM.get(), "Червь бездны");
      this.add(SaEntityTypes.ABYSS_EYE.get(), "Око бездны");
      this.add((Item)SaItems.ABYSS_WORM_SPAWN_EGG.get(), "Яйцо призыва: Червь бездны");
      this.add((Item)SaItems.ABYSS_EYE_SPAWN_EGG.get(), "Яйцо призыва: Око бездны");
      this.add((Item)SaItems.SPIRE_REMNANT_SPAWN_EGG.get(), "Яйцо призыва: Остаток шпиля");
      this.add((Item)SaItems.ABYSSAL_SENTINEL_SPAWN_EGG.get(), "Яйцо призыва: Страж бездны");
      this.add((Item)SaItems.STONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Каменный страж");
      this.add((Item)SaItems.SCULK_STATUE_SPAWN_EGG.get(), "Яйцо призыва: Скулковая статуя");
      this.add((Item)SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Замшелый страж");
      this.add((Item)SaItems.STONE_VENDOR_SPAWN_EGG.get(), "Яйцо призыва: Каменный торговец");
      this.add((Item)SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get(), "Яйцо призыва: Странствующий коллекционер");
      this.add((Item)SaItems.STONE_BLOCK_SPAWN_EGG.get(), "Яйцо призыва: Каменный блок");
      this.add((Item)SaItems.SNATCHER_SPAWN_EGG.get(), "Яйцо призыва: Хищник");
      this.add((Item)SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Расплавленный страж");
      this.add((Item)SaItems.SANDSTONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Песчаный страж");
      this.add((Item)SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Сланцевый страж");
      this.add((Item)SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Древний страж");
      this.add((Item)SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Расплавленный древний страж");
      this.add((Item)SaItems.STONE_SHOOTER_SPAWN_EGG.get(), "Яйцо призыва: Каменный стрелок");
      this.add((Item)SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get(), "Яйцо призыва: Замшелый стрелок");
      this.add((Item)SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get(), "Яйцо призыва: Песчаный стрелок");
      this.add((Item)SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get(), "Яйцо призыва: Сланцевый стрелок");
      this.add((Item)SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get(), "Яйцо призыва: Расплавленный стрелок");
      this.add((Item)SaItems.STONE_PUPPET_SPAWN_EGG.get(), "Яйцо призыва: Каменная кукла");
      this.add((Item)SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get(), "Яйцо призыва: Расплавленная кукла");
      this.add((Item)SaItems.STONE_VAGABOND_SPAWN_EGG.get(), "Яйцо призыва: Каменный бродяга");
      this.add((Item)SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get(), "Яйцо призыва: Каменный тотем");
      this.add((Item)SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get(), "Яйцо призыва: Расколотая оболочка");
      this.add((Item)SaItems.PALE_MARTYR_SPAWN_EGG.get(), "Яйцо призыва: Белый мученик");
      this.addEntitySubtitles("stone_guard", "Каменный страж");
      this.addEntitySubtitles("mossy_stone_guard", "Замшелый каменный страж");
      this.addSubtitle("stone_transform", "Превращение каменного стража");
      this.addSubtitle("stone_transform2", "Превращение каменного стрелка");
      this.addEntitySubtitles("molten_stone_guard", "Расплавленный каменный страж");
      this.addEntitySubtitles("deepslate_stone_guard", "Сланцевый страж");
      this.addEntitySubtitles("molten_elder_stone_guard", "Расплавленный древний страж");
      this.addEntitySubtitles("stone_shooter", "Каменный стрелок");
      this.addEntitySubtitles("mossy_stone_shooter", "Замшелый каменный стрелок");
      this.addEntitySubtitles("deepslate_stone_shooter", "Сланцевый стрелок");
      this.addEntitySubtitles("sandstone_shooter", "Песчаный стрелок");
      this.addEntitySubtitles("molten_stone_shooter", "Расплавленный каменный стрелок");
      this.add("container.stoneadventure.stone_smithing_table", "Кузница");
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
      this.addSubtitle(entityId + ".hurt", entityName + ": Ранен");
      this.addSubtitle(entityId + ".death", entityName + ": Смерть");
      this.addSubtitle(entityId + ".step", entityName + ": Бродит");
   }
}
