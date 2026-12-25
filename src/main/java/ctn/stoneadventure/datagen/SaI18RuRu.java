package ctn.stoneadventure.datagen;

import ctn.stoneadventure.datagen.worldgen.SaJukeboxSongs;
import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaCreativeModeTabs;
import ctn.stoneadventure.init.SaEnchantments;
import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaItems;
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

import java.util.List;
import java.util.function.Supplier;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class SaI18RuRu extends LanguageProvider {
	public static final String[] GRADE = new String[]{", уровень 1", ", уровень 2", ", уровень 3", ", уровень 4", ", уровень 5"};

	public SaI18RuRu(PackOutput output) {
		super(output, SA_ID, "ru_ru");
	}

	@Override
	protected void addTranslations() {
		//region 提示文本
		getModName(SA_ID, "Stone Adventure");
		addSubtitle("sacrificial_blood_infusion", "Наполнение кровавого сосуда");
		addSubtitle("poured_into_the_bottle", "Кровь налита в бутыль");
		add("stoneadventure.ersatz_blood_vial.chaos", "Вы чувствуете «Хаос»");
		add("stoneadventure.blood_bottle.bad_taste", "Невкусно");
		add("effect.stoneadventure.petrification", "Окаменение");
		add("container.stoneadventure.stone_crafting_table", "Крафт");
		//endregion

		//region 方块与物品
		add(SaBlocks.OIL_BLOCK.get(), "Нефть");
		add(SaItems.OIL_BUCKET.get(), "Бочка нефти");
		add("fluid_type.stoneadventure.oil", "Нефть");
		add(SaBlocks.MIMIC_STONE_FLOWER.get(), "Каменный цветок-обманка");
		add(SaBlocks.STONE_SMITHING_TABLE.get(), "Каменная кузница");
		add(SaBlocks.STONE_ESSENCE_ORE.get(), "Руда каменной эссенции");
		add(SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(), "Нижнеруд каменной эссенции");
		add(SaBlocks.ABYSS_ORE.get(), "Руда бездны");
		add(SaBlocks.DEEPSLATE_ABYSS_ORE.get(), "Глубинносланцевая руда бездны");
		add(SaBlocks.GLASSROCK_BLOCK.get(), "Стеклянная порода");
		add(SaItems.STONE_SUMMONER.get(), "Кровавый жертвенный столб");
		add(SaItems.STONE_SUMMONER_ACTIVATED.get(), "Активированный жертвенный столб");
		add(SaBlocks.STONE_CRAFTING_TABLE.get(), "Каменный верстак");
		add(SaBlocks.PETRIFIED_OAK_LOG.get(), "Окаменевший дубовый брус");
		add(SaBlocks.PETRIFIED_OAK_LEAVES.get(), "Окаменевшая дубовая листва");
		add(SaBlocks.PETRIFIED_SPRUCE_LOG.get(), "Окаменевший еловый брус");
		add(SaBlocks.PETRIFIED_BIRCH_LOG.get(), "Окаменевший берёзовый брус");
		add(SaBlocks.PETRIFIED_JUNGLE_LOG.get(), "Окаменевший тропический брус");
		add(SaBlocks.PETRIFIED_ACACIA_LOG.get(), "Окаменевший акациевый брус");
		add(SaBlocks.PETRIFIED_DARK_OAK_LOG.get(), "Окаменевший тёмно-дубовый брус");
		add(SaBlocks.PETRIFIED_MANGROVE_LOG.get(), "Окаменевший мангровый брус");
		add(SaBlocks.PETRIFIED_CHERRY_LOG.get(), "Окаменевший вишнёвый брус");
		add(SaBlocks.PETRIFIED_SPRUCE_LEAVES.get(), "Окаменевшая еловая листва");
		add(SaBlocks.PETRIFIED_BIRCH_LEAVES.get(), "Окаменевшая берёзовая листва");
		add(SaBlocks.PETRIFIED_JUNGLE_LEAVES.get(), "Окаменевшая тропическая листва");
		add(SaBlocks.PETRIFIED_ACACIA_LEAVES.get(), "Окаменевшая акациевая листва");
		add(SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get(), "Окаменевшая тёмно-дубовая листва");
		add(SaBlocks.PETRIFIED_MANGROVE_LEAVES.get(), "Окаменевшая мангровая листва");
		add(SaBlocks.PETRIFIED_CHERRY_LEAVES.get(), "Окаменевшая вишнёвая листва");
		add(SaCreativeModeTabs.STONE_ADVENTURE, "Stone Adventure");
		add(SaCreativeModeTabs.PETRIFIED_BLOCK, "Stone Adventure-Окаменевшие блоки");
		add(SaItems.STONE_HEART.get(), "Каменное сердце");
		add("lore.stoneadventure.stone_heart_level", "Уровень Каменного сердца: %s");
		add(SaJukeboxSongs.DESCRIPTION_KEY, "CTN Studios - Stone Adventure");
		add(SaItems.MUSIC_DISC_STONE_ADVENTURE.get(), "Пластинка");
		add(SaItems.STONE_STAR.get(), "Каменная звезда");
		add(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT1.get(), "Конечный прессованный каменный меч, акт 1");
		add(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT2.get(), "Конечный прессованный каменный меч, акт 2");
		add(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT3.get(), "Конечный прессованный каменный меч, акт 3");
		add(SaItems.ABYSS_STONE_STAR.get(), "Звезда бездны");
		add(SaItems.ABYSS_EYE.get(), "Око бездны");
		add(SaItems.NETHER_STONE_STAR.get(), "Звезда нижнего мира");
		add(SaItems.END_STONE_STAR.get(), "Звезда Энда");
		add(SaItems.GLASSROCK_SHARD.get(), "Осколок стеклянной породы");
		add(SaItems.ABYSS_GLASSROCK_SHARD.get(), "Осколок абиссального стекла");
		add(SaItems.BUDDING_STONE.get(), "Пробуждающийся камень");
		add(SaItems.SACRIFICIAL_BLADE.get(), "Жертвенный клинок");
		add(SaItems.VEILED_STONE.get(), "Сокрытый камень");
		add(SaItems.WITHERED_STONE.get(), "Мёртвый камень");
		add(SaItems.BURSTING_CORE.get(), "Расколотое ядро");
		add(SaItems.HEAD_DEBRIS.get(), "Обломок головы");
		add(SaItems.LAVATIC_REMAINS.get(), "Лавовый остаток");
		add(SaItems.OILY_WITHERED_REMAINS.get(), "Маслянистый окаменелый труп");
		add(SaItems.WITHERED_REMAINS.get(), "Окаменелый труп");
		add(SaItems.HEAD_SHARD.get(), "Черепный осколок");
		add(SaItems.STONE_TEAR.get(), "Слеза окаменения");
		add(SaItems.RAW_STONE_ESSENCE.get(), "Сырая каменная эссенция");
		add(SaItems.BLOOD_OFFERING_VIAL.get(), "Сосуд жертвенной крови");
		add(SaItems.STONE_ESSENCE.get(), "Каменная эссенция");
		add(SaItems.BLOOD_BOTTLE.get(), "Бутыль крови");
		add(SaItems.ERSATZ_BLOOD_VIAL.get(), "Поддельный кровавый сосуд");
		add(SaItems.STONE_ESSENCE_CRYSTAL.get(), "Кристаллическая эссенция");
		add(SaItems.INLAID_ESSENCE_BEAD.get(), "Бусина каменной эссенции");
		add(SaItems.EXPANSION_SLAB.get(), "Расширяющая плита");
		add(SaItems.SOLIDIFIED_SLAB.get(), "Затвердевшая плита");
		add(SaItems.ADVANCED_EXPANSION_SLAB.get(), "Улучшенная расширяющая плита");
		add(SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get(), "Бусина эссенции·§aРегенерация§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get(), "Бусина эссенции·§cБоевой дух§r");
		add(SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get(), "Бусина эссенции·§9Ночное зрение§r");
		add(SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST.get(), "Бусина эссенции·§aЗдоровье§r");
		add(SaItems.INLAID_ESSENCE_BEAD_STUN.get(), "Бусина эссенции·§8Оглушение§r");
		add(SaItems.INLAID_ESSENCE_BEAD_RESISTANCE.get(), "Бусина эссенции·§7Сопротивление§r");
		add(SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get(), "Бусина эссенции·§bОчищение§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get(), "Бусина эссенции·§5Слепота§r");
		add(SaItems.INLAID_ESSENCE_BEAD_WITHER.get(), "Бусина эссенции·§0Иссушение§r");
		add(SaItems.INLAID_ESSENCE_BEAD_COMBO.get(), "Бусина эссенции·§6Комбо§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BLEEDING.get(), "Бусина эссенции·§cКровотечение§r");
		add(SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE.get(), "Бусина эссенции·§eНакопление§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BULWARK.get(), "Бусина эссенции·§7Стена§r");
		add(SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE.get(), "Бусина эссенции·§cОгнестойкость§r");
		add(SaItems.INLAID_ESSENCE_BEAD_SPEED.get(), "Бусина эссенции·§bСкорость§r");
		add(SaItems.INLAID_ESSENCE_BEAD_KEEN.get(), "Бусина эссенции·§dОстрота§r");
		add(SaItems.INLAID_ESSENCE_BEAD_EXECUTE.get(), "Бусина эссенции·§4Исполнение§r");
		add(SaItems.INLAID_ESSENCE_BEAD_SUNDER.get(), "Бусина эссенции·§4Бронебой§r");
		add(SaItems.INLAID_ESSENCE_BEAD_DAZE.get(), "Бусина эссенции·§8Дурман§r");
		add(SaBlocks.STONE_TOTEM_DOLL.get(), "Каменная фигурка тотема");
		add(SaBlocks.VOLCANIC_ROCK.get(), "Вулканическая порода");
		add(SaBlocks.COOLED_VOLCANIC_ROCK.get(), "Остывшая вулканическая порода");
		add(SaBlocks.MOLTEN_VOLCANIC_ROCK.get(), "Расплавленная вулканическая порода");
		add(SaBlocks.PUMICE.get(), "Пемза");
		add(SaBlocks.RED_SCORIA.get(), "Красный вулканический шлак");
		add(SaBlocks.VOLCANIC_ASH_BLOCK.get(), "Блок вулканического пепла");
		add(SaBlocks.VOLCANIC_VENT.get(), "Вулканическое жерло");
		add(SaItems.VOLCANIC_ASH.get(), "Вулканический пепел");
		//endregion

		//region 药水
		add("item.minecraft.potion.effect.blindness", "Зелье слепоты");
		add("item.minecraft.potion.effect.longer_blindness", "Зелье слепоты");
		add("item.minecraft.splash_potion.effect.blindness", "Взрывное зелье слепоты");
		add("item.minecraft.splash_potion.effect.longer_blindness", "Взрывное зелье слепоты");
		add("item.minecraft.lingering_potion.effect.blindness", "Оседающее зелье слепоты");
		add("item.minecraft.lingering_potion.effect.longer_blindness", "Оседающее зелье слепоты");
		add("item.minecraft.tipped_arrow.effect.blindness", "Стрела слепоты");
		add("item.minecraft.tipped_arrow.effect.longer_blindness", "Стрела слепоты");
		add("item.minecraft.potion.effect.growth", "Зелье роста");
		add("item.minecraft.splash_potion.effect.growth", "Взрывное зелье роста");
		add("item.minecraft.lingering_potion.effect.growth", "Оседающее зелье роста");
		add("item.minecraft.tipped_arrow.effect.growth", "Стрела роста");
		add("item.minecraft.potion.effect.corruption", "Зелье порчи");
		add("item.minecraft.splash_potion.effect.corruption", "Взрывное зелье порчи");
		add("item.minecraft.lingering_potion.effect.corruption", "Оседающее зелье порчи");
		add("item.minecraft.tipped_arrow.effect.corruption", "Стрела порчи");
		//endregion

		//region 实体
		add(SaEntityTypes.STONE_GUARD.get(), "Каменный страж");
		add(SaEntityTypes.MOSSY_STONE_GUARD.get(), "Замшелый каменный страж");
		add(SaEntityTypes.MOLTEN_STONE_GUARD.get(), "Расплавленный каменный страж");
		add(SaEntityTypes.SANDSTONE_GUARD.get(), "Песчаный страж");
		add(SaEntityTypes.DEEPSLATE_STONE_GUARD.get(), "Сланцевый страж");
		add(SaEntityTypes.ELDER_STONE_GUARD.get(), "Древний каменный страж");
		add(SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(), "Расплавленный древний страж");
		add(SaEntityTypes.STONE_SHOOTER.get(), "Каменный стрелок");
		add(SaEntityTypes.MOSSY_STONE_SHOOTER.get(), "Замшелый каменный стрелок");
		add(SaEntityTypes.SANDSTONE_SHOOTER.get(), "Песчаный стрелок");
		add(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(), "Сланцевый стрелок");
		add(SaEntityTypes.MOLTEN_STONE_SHOOTER.get(), "Расплавленный каменный стрелок");
		add(SaEntityTypes.STONE_PUPPET.get(), "Каменная кукла");
		add(SaEntityTypes.MOLTEN_STONE_PUPPET.get(), "Расплавленная каменная кукла");
		add(SaEntityTypes.ANCIENT_STONE_TOTEM.get(), "Каменный тотем");
		add(SaEntityTypes.STONE_BLOCK.get(), "Каменный блок");
		add(SaEntityTypes.SCULK_STATUE.get(), "Скулковая статуя");
		add(SaEntityTypes.STONE_VAGABOND.get(), "Каменный бродяга");
		add(SaEntityTypes.WANDERING_COLLECTOR.get(), "Странствующий коллекционер");
		add(SaEntityTypes.STONE_VENDOR.get(), "Каменный торговец");
		add(SaEntityTypes.SNATCHER.get(), "Хищник");
		add(SaEntityTypes.SPIRE_REMNANT.get(), "Остаток шпиля");
		add(SaEntityTypes.STONE_FISSURING_HUSK.get(), "Расколотая каменная оболочка");
		add(SaEntityTypes.ABYSS_BEAST.get(), "Зверь бездны");
		add(SaEntityTypes.ABYSS_WORM.get(), "Червь бездны");
		add(SaEntityTypes.ABYSS_EYE.get(), "Око бездны");
		//endregion

		//region 刷怪蛋
		add(SaItems.ABYSS_WORM_SPAWN_EGG.get(), "Яйцо призыва: Червь бездны");
		add(SaItems.ABYSS_EYE_SPAWN_EGG.get(), "Яйцо призыва: Око бездны");
		add(SaItems.SPIRE_REMNANT_SPAWN_EGG.get(), "Яйцо призыва: Остаток шпиля");
		add(SaItems.ABYSS_BEAST_SPAWN_EGG.get(), "Яйцо призыва: Зверь бездны");
		add(SaItems.STONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Каменный страж");
		add(SaItems.SCULK_STATUE_SPAWN_EGG.get(), "Яйцо призыва: Скулковая статуя");
		add(SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Замшелый страж");
		add(SaItems.STONE_VENDOR_SPAWN_EGG.get(), "Яйцо призыва: Каменный торговец");
		add(SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get(), "Яйцо призыва: Странствующий коллекционер");
		add(SaItems.STONE_BLOCK_SPAWN_EGG.get(), "Яйцо призыва: Каменный блок");
		add(SaItems.SNATCHER_SPAWN_EGG.get(), "Яйцо призыва: Хищник");
		add(SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Расплавленный страж");
		add(SaItems.SANDSTONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Песчаный страж");
		add(SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Сланцевый страж");
		add(SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Древний страж");
		add(SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get(), "Яйцо призыва: Расплавленный древний страж");
		add(SaItems.STONE_SHOOTER_SPAWN_EGG.get(), "Яйцо призыва: Каменный стрелок");
		add(SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get(), "Яйцо призыва: Замшелый стрелок");
		add(SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get(), "Яйцо призыва: Песчаный стрелок");
		add(SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get(), "Яйцо призыва: Сланцевый стрелок");
		add(SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get(), "Яйцо призыва: Расплавленный стрелок");
		add(SaItems.STONE_PUPPET_SPAWN_EGG.get(), "Яйцо призыва: Каменная кукла");
		add(SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get(), "Яйцо призыва: Расплавленная кукла");
		add(SaItems.STONE_VAGABOND_SPAWN_EGG.get(), "Яйцо призыва: Каменный бродяга");
		add(SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get(), "Яйцо призыва: Каменный тотем");
		add(SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get(), "Яйцо призыва: Расколотая оболочка");
		add(SaItems.PALE_MARTYR_SPAWN_EGG.get(), "Яйцо призыва: Белый мученик");
		//endregion

		//region 群系
	add("biome.stoneadventure.volcanic_fields", "Вулканические поля");
	add("biome.stoneadventure.deep_erosion", "Глубокая эрозия");
	//endregion

	//region 音效字幕
		addEntitySubtitles("stone_guard", "Каменный страж");
		addEntitySubtitles("mossy_stone_guard", "Замшелый каменный страж");
		addSubtitle("stone_transform", "Превращение каменного стража");
		addSubtitle("stone_transform2", "Превращение каменного стрелка");
		addEntitySubtitles("molten_stone_guard", "Расплавленный каменный страж");
		addEntitySubtitles("deepslate_stone_guard", "Сланцевый страж");
		addEntitySubtitles("molten_elder_stone_guard", "Расплавленный древний страж");
		addEntitySubtitles("stone_shooter", "Каменный стрелок");
		addEntitySubtitles("mossy_stone_shooter", "Замшелый каменный стрелок");
		addEntitySubtitles("deepslate_stone_shooter", "Сланцевый стрелок");
		addEntitySubtitles("sandstone_shooter", "Песчаный стрелок");
		addEntitySubtitles("molten_stone_shooter", "Расплавленный каменный стрелок");
		add("container.stoneadventure.stone_smithing_table", "Кузница");
		//endregion

		//region 补全缺失条目
		add("block.stoneadventure.petrified_husk", "Окаменевшие останки");
		add("commands.stoneadventure.petrify.set", "Окаменение (%s цел.) установлено на %s%%");
		add("container.stoneadventure.trail_compass", "Компас-следопыт");
		add("effect.stoneadventure.totem_ward", "Защита от окаменения");
		add("entity.stoneadventure.pale_martyr", "Бледный мученик");
		add("entity.stoneadventure.pale_martyr_shard", "Осколок мученика");
		add("fluid.stoneadventure.oil", "Нефть");
		add("hud.stoneadventure.petrified", "Вы полностью окаменели");
		add("item.stoneadventure.inlaid_essence_bead_coagulate_armor", "Бусина с эссенцией·§7Сгущённая броня§r");
		add("item.stoneadventure.inlaid_essence_bead_concuss", "Бусина с эссенцией·§8Контузия§r");
		add("item.stoneadventure.inlaid_essence_bead_dash", "Бусина с эссенцией·§bРывок§r");
		add("item.stoneadventure.inlaid_essence_bead_petrification", "Бусина с эссенцией·§8Окаменение§r");
		add("item.stoneadventure.inlaid_essence_bead_return_blade", "Бусина с эссенцией·§bВозврат клинка§r");
		add("item.stoneadventure.inlaid_essence_bead_sonic", "Бусина с эссенцией·§3Звуковой крик§r");
		add("item.stoneadventure.inlaid_essence_bead_unpetrified", "Бусина с эссенцией·§7Антиокаменение§r");
		add("item.stoneadventure.inlaid_essence_bead_veil", "Бусина с эссенцией·§3Покров§r");
		add("item.stoneadventure.potion_of_growth", "Зелье прорастания");
		add("item.stoneadventure.potion_of_growth.effect.growth", "Зелье прорастания");
		add("item.stoneadventure.septem_seal_stone", "Камень семи печатей");
		add("item.stoneadventure.septem_seal_stone.desc", "В этом камне запечатаны семь проклятий и семь благословений.");
		add("item.stoneadventure.septem_seal_stone.desc2", "Истинная сила ещё не пробудилась.");
		add("item.stoneadventure.totem_of_petrification_ward", "Тотем защиты от окаменения");
		add("item.stoneadventure.totem_of_petrification_ward.activated", "Защита от окаменения активирована");
		add("item.stoneadventure.totem_of_petrification_ward.desc", "§r§7ПКМ: даёт защиту от окаменения на 10 минут и снимает окаменение§r");
		add("item.stoneadventure.totem_of_petrification_ward.desc2", "§r§8Защита полностью блокирует окаменение, тратя 100 прочности§r");
		add("item.stoneadventure.stone_encyclopedia", "Каменный кодекс");
		add("item.stoneadventure.stone_encyclopedia.missing_patchouli", "Для чтения «Каменного кодекса» требуется Patchouli.");
		add("item.stoneadventure.stone_encyclopedia.received", "Получен «Каменный кодекс».");
		add("item.stoneadventure.trail_compass", "Компас-следопыт");
		add("itemGroup.stoneadventure.stone_adventure_blocks", "Stone Adventure-блоки");
		add("itemGroup.stoneadventure.stone_adventure_spawn_eggs", "Stone Adventure-яйца призыва");
		add("stoneadventure.dash.not_ready", "Недостаточно заряда для рывка");
		add("stoneadventure.pale_martyr.binding_hint", "Снова нажмите ПКМ по окаменевшим останкам, чтобы призвать мученика");
		add("stoneadventure.pale_martyr.binding_hint_low", "Достигните 55 уровня и снова нажмите ПКМ по окаменевшим останкам");
		add("stoneadventure.pale_martyr.binding_hud", "Резонанс останков · Бледный мученик");
		add("stoneadventure.pale_martyr.binding_started", "Останки вступили с вами в резонанс; нажмите ПКМ ещё раз, чтобы призвать");
		add("stoneadventure.abyss_eye.sky_gaze", "Взор тысячи очей");
		add("stoneadventure.pale_martyr.phase2", "Бледный мученик разрывает собственную оболочку");
		add("stoneadventure.pale_martyr.seal_claimed", "Камень семи печатей признал вас своим хозяином");
		add("stoneadventure.petrified_husk.awaken", "Окаменевшие останки пробудились");
		add("stoneadventure.petrified_husk.level_too_low", "Ваша душа чиста — вас не слышат");
		add("stoneadventure.septem.already", "Печать семи уже на вас");
		add("stoneadventure.septem.bound_body", "Семь проклятий и семь благословений обрушиваются разом.");
		add("stoneadventure.septem.bound_title", "Печать семи снята");
		add("stoneadventure.septem.cmd.bless_done", "Снято благословение №%s");
		add("stoneadventure.septem.cmd.curse_done", "Снято проклятие №%s");
		add("stoneadventure.septem.curse1_blocked", "Вы больше не можете спать");
		add("stoneadventure.septem.curse2_blocked", "Жители и торговцы отказываются с вами торговать");
		add("stoneadventure.septem.unc_5_done", "Проклятие слепоты при слабом свете снято");
		add("stoneadventure.sonic.not_ready", "Недостаточно заряда для крика");
		add("stoneadventure.stone_tide.begin", "§c§lКаменный прилив! Полчища каменных существ надвигаются!");
		add("stoneadventure.stone_tide.end", "§aКаменный прилив стихает…");
		add("stoneadventure.stone_tide.sleep_blocked", "Во время каменного прилива уснуть нельзя");
		add("stoneadventure.stone_tide.unlocked", "§c§lРазлом во времени открылся; каменный прилив может начаться ночью");
		add("stoneadventure.trail_compass.cooldown", "Компас-следопыт ещё не остыл");
		add("stoneadventure.trail_compass.found", "Компас-следопыт указывает на: %s, %s, %s (%s блоков)");
		add("stoneadventure.trail_compass.found_target", "%s: %s, %s, %s (%s блоков)");
		add("stoneadventure.trail_compass.not_found", "Компас-следопыт не нашёл целей поблизости");
		add("stoneadventure.trail_compass.not_found_target", "Поблизости нет: %s");
		add("stoneadventure.trail_compass.target.ancient_stone_altar", "Древний каменный алтарь");
		add("stoneadventure.trail_compass.target.barren_stone_fields", "Каменистые пустоши");
		add("stoneadventure.trail_compass.target.snatcher_camp", "Лагерь расхитителей");
		add("stoneadventure.trail_compass.target.stone_battle_tower", "Каменная боевая башня");
		add("stoneadventure.trail_compass.target.stone_hoodoo_fields", "Поле каменных столбов");
		add("stoneadventure.trail_compass.target.stone_sacrifice_land", "Земля каменных жертв");
		add("stoneadventure.trail_compass.target.sunken_stone_altar", "Затонувший древний каменный алтарь");
		addEntitySubtitles("pale_martyr", "Бледный мученик");
		addEntitySubtitles("pale_martyr_shard", "Осколок мученика");
		addSubtitle("entity.abyss_eye.ambient", "Шёпот Ока бездны");
		addSubtitle("entity.abyss_eye.hurt", "Око бездны ранено");
		addSubtitle("entity.abyss_eye.death", "Око бездны погибает");
		addSubtitle("entity.abyss_eye.gaze_charge", "Два ока захватывают цель");
		addSubtitle("entity.abyss_eye.gaze_fire", "Два ока испускают лучи");
		addSubtitle("entity.abyss_eye.gaze_hit", "Лучи двух очей достигают земли");
		addSubtitle("entity.abyss_eye.gaze_pulse", "Лучи двух очей пульсируют");
		addSubtitle("entity.abyss_eye.gaze_burst", "Лучи двух очей сходятся и взрываются");
		addSubtitle("entity.abyss_eye.petrify_charge", "Окаменяющий взгляд заряжается");
		addSubtitle("entity.abyss_eye.petrify_scan", "Окаменяющий взгляд проходит");
		addSubtitle("entity.abyss_eye.volley_charge", "Осколки ока собираются");
		addSubtitle("entity.abyss_eye.volley", "Залп осколков ока");
		addSubtitle("entity.abyss_eye.orb_pop", "Глазной снаряд лопается");
		addSubtitle("entity.abyss_eye.tide_charge", "Тёмный прилив собирается");
		addSubtitle("entity.abyss_eye.tide", "Тёмный прилив обрушивается");
		addSubtitle("entity.abyss_eye.shift", "Глазная тень исчезает");
		addSubtitle("entity.abyss_eye.shift_arrive", "Око бездны появляется");
		addSubtitle("entity.abyss_eye.decoy", "Ложное око взрывается");
		addSubtitle("entity.abyss_eye.call", "Зов скалка");
		addSubtitle("entity.abyss_eye.call_spawn", "Прислужники бездны выходят");
		addSubtitle("entity.abyss_eye.roar", "Тысяча очей пробуждается");
		addSubtitle("entity.abyss_eye.finale_lock", "Тысяча очей наводится на вас");
		addSubtitle("entity.abyss_eye.finale_strike", "Небесный луч обрушивается");
		addSubtitle("entity.abyss_eye.phase_transition", "Око бездны переходит во вторую форму");
		addSubtitle("entity.abyss_eye.triple_charge", "Тройное око захватывает цель");
		addSubtitle("entity.abyss_eye.triple_fire", "Тройное око испускает лучи");
		addSubtitle("entity.abyss_eye.triple_hit", "Тройные лучи достигают земли");
		addSubtitle("entity.abyss_eye.triple_pulse", "Тройные лучи пульсируют");
		addSubtitle("entity.abyss_eye.triple_burst", "Тройные лучи сходятся");
		addSubtitle("entity.abyss_eye.rift_lock", "Крест разлома появляется");
		addSubtitle("entity.abyss_eye.rift_cut", "Крест разлома разрывается");
		addSubtitle("entity.abyss_eye.singularity_pull", "Сингулярность притягивает");
		addSubtitle("entity.abyss_eye.singularity_beat", "Сингулярность пульсирует");
		addSubtitle("entity.abyss_eye.singularity", "Сингулярность схлопывается");
		addSubtitle("entity.abyss_eye.beams_charge", "Вращающиеся лучи заряжаются");
		addSubtitle("entity.abyss_eye.beams_open", "Четыре луча вспыхивают");
		addSubtitle("entity.abyss_eye.beams_sweep", "Вращающиеся лучи сметают");
		addSubtitle("entity.abyss_eye.swarm", "Рёв бездной орды");
		addSubtitle("entity.abyss_eye.swarm_spawn", "Бездная орда выходит");
		addSubtitle("entity.abyss_eye.storm_charge", "Глазная буря поднимается");
		addSubtitle("entity.abyss_eye.storm_open", "Глазная буря раскрывается");
		addSubtitle("entity.abyss_eye.storm_wave", "Залп глазных снарядов бури");
		addSubtitle("entity.abyss_eye.storm_last", "Последний вал глазной бури");
		addAdvancement("stone_adventure/ach/ultimate_sword", "Абсолютный Экскалибур", "Получите абсолютный сжатый каменный меч");
		//endregion

	}

	//region 工具方法
	public void addBlocks(List<DeferredBlock<Block>> blocks, String name) {
		int index = 0;

		for (int size = blocks.size(); index < size; index++) {
			add((Block)blocks.get(index).get(), name + GRADE[index]);
		}
	}

	public <R, T extends R> void add(DeferredHolder<R, T> itemGroup, String name) {
		add("itemGroup." + itemGroup.getId().toString().replace(":", "."), name);
	}

	private void getModName(String modid, String name) {
		add("pack." + modid + ".description", name);
	}

	public void addEnchantment(ResourceKey<Enchantment> enchantment, String name) {
		add(SaEnchantments.getEnchantmentTranslatable(enchantment), name);
	}

	private void addAdvancement(String key, String titleName, String descriptionName) {
		addAdvancementTitle(key, titleName);
		addAdvancementDescription(key, descriptionName);
	}

	private void addAdvancementTitle(String title, String name) {
		add("advancements.%s.%s.title".formatted(SA_ID, title), name);
	}

	private void addAdvancementDescription(String description, String name) {
		add("advancements.%s.%s.description".formatted(SA_ID, description), name);
	}

	private void add(Component key, String name) {
		add(key.getString(), name);
	}

	public void addItems(List<DeferredItem<Item>> item, String name) {
		int index = 0;

		for (int size = item.size(); index < size; index++) {
			add(item.get(index).asItem(), name + GRADE[index]);
		}
	}

	public void addConfig(String configKey, String translationDescribe, String commentDescribe) {
		add(translationKey(configKey), translationDescribe);
		add(commentKey(configKey), commentDescribe);
	}

	public static String translationKey(String string) {
		return "stoneadventure.configgui." + string;
	}

	public static String commentKey(String string) {
		return "stoneadventure.configgui." + string + ".tooltip";
	}

	public void addConfig(String configKey, String translationDescribe) {
		add(translationKey(configKey), translationDescribe);
	}

	public <T> void addAttribute(Supplier<DataComponentType<T>> dataComponentType, String name) {
		add(dataComponentType.get().toString(), name);
	}

	public void addAttribute(Holder<Attribute> attributeHolder, String name) {
		add(((Attribute)attributeHolder.value()).getDescriptionId(), name);
	}

	public void addDeathMessage(ResourceKey<DamageType> damageType, String name) {
		add("death.attack." + damageType.location().getPath(), name);
	}

	public void addSubtitle(String path, String name) {
		add("subtitles.stoneadventure." + path, name);
	}

	public void addEntitySubtitles(String entityId, String entityName) {
		addSubtitle(entityId + ".hurt", entityName + ": Ранен");
		addSubtitle(entityId + ".death", entityName + ": Смерть");
		addSubtitle(entityId + ".step", entityName + ": Бродит");
	}
	//endregion
}
