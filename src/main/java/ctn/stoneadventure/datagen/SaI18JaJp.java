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

public class SaI18JaJp extends LanguageProvider {
	public static final String[] GRADE = new String[]{" T1", " T2", " T3", " T4", " T5"};

	public SaI18JaJp(PackOutput output) {
		super(output, SA_ID, "ja_jp");
	}

	@Override
	protected void addTranslations() {
		//region 提示文本
		getModName(SA_ID, "Stone Adventure");
		addSubtitle("sacrificial_blood_infusion", "血祭の瓶に注入");
		addSubtitle("poured_into_the_bottle", "血を瓶に注ぐ");
		add("stoneadventure.ersatz_blood_vial.chaos", "あなたは「混沌」を感じる");
		add("stoneadventure.blood_bottle.bad_taste", "まずい");
		add("effect.stoneadventure.petrification", "石化");
		add("container.stoneadventure.stone_crafting_table", "クラフト");
		//endregion

		//region 方块与物品
		add(SaBlocks.OIL_BLOCK.get(), "石油");
		add(SaItems.OIL_BUCKET.get(), "石油バケツ");
		add("fluid_type.stoneadventure.oil", "石油");
		add(SaBlocks.MIMIC_STONE_FLOWER.get(), "擬態石華");
		add(SaBlocks.STONE_SMITHING_TABLE.get(), "石の鍛冶台");
		add(SaBlocks.STONE_ESSENCE_ORE.get(), "石髄鉱石");
		add(SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(), "深層石髄鉱石");
		add(SaBlocks.ABYSS_ORE.get(), "深淵鉱石");
		add(SaBlocks.DEEPSLATE_ABYSS_ORE.get(), "深層深淵鉱石");
		add(SaBlocks.GLASSROCK_BLOCK.get(), "瑠璃岩");
		add(SaItems.STONE_SUMMONER.get(), "血祭の石柱");
		add(SaItems.STONE_SUMMONER_ACTIVATED.get(), "活性化した血祭の石柱");
		add(SaBlocks.STONE_CRAFTING_TABLE.get(), "石の作業台");
		add(SaBlocks.PETRIFIED_OAK_LOG.get(), "石化したオークの原木");
		add(SaBlocks.PETRIFIED_OAK_LEAVES.get(), "石化したオークの葉");
		add(SaBlocks.PETRIFIED_SPRUCE_LOG.get(), "石化したトウヒの原木");
		add(SaBlocks.PETRIFIED_BIRCH_LOG.get(), "石化したシラカバの原木");
		add(SaBlocks.PETRIFIED_JUNGLE_LOG.get(), "石化したジャングルの原木");
		add(SaBlocks.PETRIFIED_ACACIA_LOG.get(), "石化したアカシアの原木");
		add(SaBlocks.PETRIFIED_DARK_OAK_LOG.get(), "石化したダークオークの原木");
		add(SaBlocks.PETRIFIED_MANGROVE_LOG.get(), "石化したマングローブの原木");
		add(SaBlocks.PETRIFIED_CHERRY_LOG.get(), "石化したサクラの原木");
		add(SaBlocks.PETRIFIED_SPRUCE_LEAVES.get(), "石化したトウヒの葉");
		add(SaBlocks.PETRIFIED_BIRCH_LEAVES.get(), "石化したシラカバの葉");
		add(SaBlocks.PETRIFIED_JUNGLE_LEAVES.get(), "石化したジャングルの葉");
		add(SaBlocks.PETRIFIED_ACACIA_LEAVES.get(), "石化したアカシアの葉");
		add(SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get(), "石化したダークオークの葉");
		add(SaBlocks.PETRIFIED_MANGROVE_LEAVES.get(), "石化したマングローブの葉");
		add(SaBlocks.PETRIFIED_CHERRY_LEAVES.get(), "石化したサクラの葉");
		add(SaCreativeModeTabs.STONE_ADVENTURE, "Stone Adventure");
		add(SaCreativeModeTabs.PETRIFIED_BLOCK, "Stone Adventure-石化ブロック");
		add(SaItems.STONE_HEART.get(), "石の心");
		add("lore.stoneadventure.stone_heart_level", "石の心の等級：%s");
		add(SaJukeboxSongs.DESCRIPTION_KEY, "CTN Studios - Stone Adventure");
		add(SaItems.MUSIC_DISC_STONE_ADVENTURE.get(), "レコード");
		add(SaItems.STONE_STAR.get(), "石の星");
		add(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT1.get(), "究極圧縮石の剣 ACT1");
		add(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT2.get(), "究極圧縮石の剣 ACT2");
		add(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT3.get(), "究極圧縮石の剣 ACT3");
		add(SaItems.ABYSS_STONE_STAR.get(), "深淵の石の星");
		add(SaItems.ABYSS_EYE.get(), "深淵の眼");
		add(SaItems.NETHER_STONE_STAR.get(), "ネザー石の星");
		add(SaItems.END_STONE_STAR.get(), "エンド石の星");
		add(SaItems.GLASSROCK_SHARD.get(), "瑠璃岩の欠片");
		add(SaItems.ABYSS_GLASSROCK_SHARD.get(), "深淵の瑠璃の欠片");
		add(SaItems.BUDDING_STONE.get(), "芽吹きの石");
		add(SaItems.SACRIFICIAL_BLADE.get(), "生贄の短刀");
		add(SaItems.VEILED_STONE.get(), "隠生の石");
		add(SaItems.WITHERED_STONE.get(), "葬生の石");
		add(SaItems.BURSTING_CORE.get(), "裂ける石核");
		add(SaItems.HEAD_DEBRIS.get(), "頭蓋の残骸");
		add(SaItems.LAVATIC_REMAINS.get(), "溶岩の遺骸");
		add(SaItems.OILY_WITHERED_REMAINS.get(), "油分を含む枯化石");
		add(SaItems.WITHERED_REMAINS.get(), "枯化石");
		add(SaItems.HEAD_SHARD.get(), "頭蓋の欠片");
		add(SaItems.STONE_TEAR.get(), "石化の涙");
		add(SaItems.RAW_STONE_ESSENCE.get(), "原石髄");
		add(SaItems.BLOOD_OFFERING_VIAL.get(), "血祭の瓶");
		add(SaItems.STONE_ESSENCE.get(), "石髄");
		add(SaItems.BLOOD_BOTTLE.get(), "血の瓶");
		add(SaItems.ERSATZ_BLOOD_VIAL.get(), "贋血祭瓶");
		add(SaItems.STONE_ESSENCE_CRYSTAL.get(), "晶石髄");
		add(SaItems.INLAID_ESSENCE_BEAD.get(), "石髄はめ込み玉");
		add(SaItems.EXPANSION_SLAB.get(), "拡張石板");
		add(SaItems.SOLIDIFIED_SLAB.get(), "固化石板");
		add(SaItems.ADVANCED_EXPANSION_SLAB.get(), "上級拡張石板");
		add(SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get(), "石髄はめ込み玉·§a再生§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get(), "石髄はめ込み玉·§c戦意§r");
		add(SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get(), "石髄はめ込み玉·§9暗視§r");
		add(SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST.get(), "石髄はめ込み玉·§a生命力§r");
		add(SaItems.INLAID_ESSENCE_BEAD_STUN.get(), "石髄はめ込み玉·§8気絶§r");
		add(SaItems.INLAID_ESSENCE_BEAD_RESISTANCE.get(), "石髄はめ込み玉·§7耐性§r");
		add(SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get(), "石髄はめ込み玉·§b浄化§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get(), "石髄はめ込み玉·§5盲目§r");
		add(SaItems.INLAID_ESSENCE_BEAD_WITHER.get(), "石髄はめ込み玉·§0凋零§r");
		add(SaItems.INLAID_ESSENCE_BEAD_COMBO.get(), "石髄はめ込み玉·§6連峰§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BLEEDING.get(), "石髄はめ込み玉·§c出血§r");
		add(SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE.get(), "石髄はめ込み玉·§e蓄爆§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BULWARK.get(), "石髄はめ込み玉·§7堅壁§r");
		add(SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE.get(), "石髄はめ込み玉·§c耐火§r");
		add(SaItems.INLAID_ESSENCE_BEAD_SPEED.get(), "石髄はめ込み玉·§b素早さ§r");
		add(SaItems.INLAID_ESSENCE_BEAD_KEEN.get(), "石髄はめ込み玉·§d鋭利§r");
		add(SaItems.INLAID_ESSENCE_BEAD_EXECUTE.get(), "石髄はめ込み玉·§4処刑§r");
		add(SaItems.INLAID_ESSENCE_BEAD_SUNDER.get(), "石髄はめ込み玉·§4破甲§r");
		add(SaItems.INLAID_ESSENCE_BEAD_DAZE.get(), "石髄はめ込み玉·§8眩暈§r");
		add(SaBlocks.STONE_TOTEM_DOLL.get(), "石のトーテム人形");
		add(SaBlocks.VOLCANIC_ROCK.get(), "火山岩");
		add(SaBlocks.COOLED_VOLCANIC_ROCK.get(), "冷却火山岩");
		add(SaBlocks.MOLTEN_VOLCANIC_ROCK.get(), "溶融火山岩");
		add(SaBlocks.PUMICE.get(), "軽石");
		add(SaBlocks.RED_SCORIA.get(), "赤スコリア");
		add(SaBlocks.VOLCANIC_ASH_BLOCK.get(), "火山灰ブロック");
		add(SaBlocks.VOLCANIC_VENT.get(), "火口");
		add(SaItems.VOLCANIC_ASH.get(), "火山灰");
		//endregion

		//region 药水
		add("item.minecraft.potion.effect.blindness", "盲目のポーション");
		add("item.minecraft.potion.effect.longer_blindness", "盲目のポーション");
		add("item.minecraft.splash_potion.effect.blindness", "スプラッシュ盲目のポーション");
		add("item.minecraft.splash_potion.effect.longer_blindness", "スプラッシュ盲目のポーション");
		add("item.minecraft.lingering_potion.effect.blindness", "残留盲目のポーション");
		add("item.minecraft.lingering_potion.effect.longer_blindness", "残留盲目のポーション");
		add("item.minecraft.tipped_arrow.effect.blindness", "盲目の矢");
		add("item.minecraft.tipped_arrow.effect.longer_blindness", "盲目の矢");
		add("item.minecraft.potion.effect.growth", "萌芽のポーション");
		add("item.minecraft.splash_potion.effect.growth", "スプラッシュ萌芽のポーション");
		add("item.minecraft.lingering_potion.effect.growth", "残留萌芽のポーション");
		add("item.minecraft.tipped_arrow.effect.growth", "萌芽の矢");
		add("item.minecraft.potion.effect.corruption", "腐食のポーション");
		add("item.minecraft.splash_potion.effect.corruption", "スプラッシュ腐食のポーション");
		add("item.minecraft.lingering_potion.effect.corruption", "残留腐食のポーション");
		add("item.minecraft.tipped_arrow.effect.corruption", "腐食の矢");
		//endregion

		//region 实体
		add(SaEntityTypes.STONE_GUARD.get(), "石のガード");
		add(SaEntityTypes.MOSSY_STONE_GUARD.get(), "苔石ガード");
		add(SaEntityTypes.MOLTEN_STONE_GUARD.get(), "溶石ガード");
		add(SaEntityTypes.SANDSTONE_GUARD.get(), "砂岩ガード");
		add(SaEntityTypes.DEEPSLATE_STONE_GUARD.get(), "深層岩ガード");
		add(SaEntityTypes.ELDER_STONE_GUARD.get(), "古石ガード");
		add(SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(), "溶石古ガード");
		add(SaEntityTypes.STONE_SHOOTER.get(), "石のシューター");
		add(SaEntityTypes.MOSSY_STONE_SHOOTER.get(), "苔石シューター");
		add(SaEntityTypes.SANDSTONE_SHOOTER.get(), "砂岩シューター");
		add(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(), "深層岩シューター");
		add(SaEntityTypes.MOLTEN_STONE_SHOOTER.get(), "溶石シューター");
		add(SaEntityTypes.STONE_PUPPET.get(), "石の傀儡");
		add(SaEntityTypes.MOLTEN_STONE_PUPPET.get(), "溶石傀儡");
		add(SaEntityTypes.ANCIENT_STONE_TOTEM.get(), "石のトーテム");
		add(SaEntityTypes.STONE_BLOCK.get(), "石ブロック");
		add(SaEntityTypes.SCULK_STATUE.get(), "スカルク石像");
		add(SaEntityTypes.STONE_VAGABOND.get(), "石の放浪者");
		add(SaEntityTypes.WANDERING_COLLECTOR.get(), "流浪の収集家");
		add(SaEntityTypes.STONE_VENDOR.get(), "石の行商人");
		add(SaEntityTypes.SNATCHER.get(), "略奪者");
		add(SaEntityTypes.SPIRE_REMNANT.get(), "高塔の残裔");
		add(SaEntityTypes.STONE_FISSURING_HUSK.get(), "裂け石殻");
		add(SaEntityTypes.ABYSS_BEAST.get(), "深淵の獣");
		add(SaEntityTypes.ABYSS_WORM.get(), "深淵の蠕虫");
		add(SaEntityTypes.ABYSS_EYE.get(), "深淵の眼");
		//endregion

		//region 刷怪蛋
		add(SaItems.ABYSS_WORM_SPAWN_EGG.get(), "深淵の蠕虫のスポーンエッグ");
		add(SaItems.ABYSS_EYE_SPAWN_EGG.get(), "深淵の眼のスポーンエッグ");
		add(SaItems.SPIRE_REMNANT_SPAWN_EGG.get(), "高塔の残裔のスポーンエッグ");
		add(SaItems.ABYSS_BEAST_SPAWN_EGG.get(), "深淵の獣のスポーンエッグ");
		add(SaItems.STONE_GUARD_SPAWN_EGG.get(), "石のガードのスポーンエッグ");
		add(SaItems.SCULK_STATUE_SPAWN_EGG.get(), "スカルク石像のスポーンエッグ");
		add(SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get(), "苔石ガードのスポーンエッグ");
		add(SaItems.STONE_VENDOR_SPAWN_EGG.get(), "石の行商人のスポーンエッグ");
		add(SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get(), "流浪の収集家のスポーンエッグ");
		add(SaItems.STONE_BLOCK_SPAWN_EGG.get(), "石ブロックのスポーンエッグ");
		add(SaItems.SNATCHER_SPAWN_EGG.get(), "略奪者のスポーンエッグ");
		add(SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get(), "溶石ガードのスポーンエッグ");
		add(SaItems.SANDSTONE_GUARD_SPAWN_EGG.get(), "砂岩ガードのスポーンエッグ");
		add(SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get(), "深層岩ガードのスポーンエッグ");
		add(SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get(), "古石ガードのスポーンエッグ");
		add(SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get(), "溶石古ガードのスポーンエッグ");
		add(SaItems.STONE_SHOOTER_SPAWN_EGG.get(), "石のシューターのスポーンエッグ");
		add(SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get(), "苔石シューターのスポーンエッグ");
		add(SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get(), "砂岩シューターのスポーンエッグ");
		add(SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get(), "深層岩シューターのスポーンエッグ");
		add(SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get(), "溶石シューターのスポーンエッグ");
		add(SaItems.STONE_PUPPET_SPAWN_EGG.get(), "石の傀儡のスポーンエッグ");
		add(SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get(), "溶石傀儡のスポーンエッグ");
		add(SaItems.STONE_VAGABOND_SPAWN_EGG.get(), "石の放浪者のスポーンエッグ");
		add(SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get(), "石のトーテムのスポーンエッグ");
		add(SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get(), "裂け石殻のスポーンエッグ");
		add(SaItems.PALE_MARTYR_SPAWN_EGG.get(), "白衣の殉教者のスポーンエッグ");
		//endregion

		//region 群系
	add("biome.stoneadventure.volcanic_fields", "火山原野");
	add("biome.stoneadventure.deep_erosion", "深部侵食");
	//endregion

	//region 音效字幕
		addEntitySubtitles("stone_guard", "石のガード");
		addEntitySubtitles("mossy_stone_guard", "苔石ガード");
		addSubtitle("stone_transform", "石ガードの変貌");
		addSubtitle("stone_transform2", "石シューターの変貌");
		addEntitySubtitles("molten_stone_guard", "溶石ガード");
		addEntitySubtitles("deepslate_stone_guard", "深層岩ガード");
		addEntitySubtitles("molten_elder_stone_guard", "溶石古ガード");
		addEntitySubtitles("stone_shooter", "石のシューター");
		addEntitySubtitles("mossy_stone_shooter", "苔石シューター");
		addEntitySubtitles("deepslate_stone_shooter", "深層岩シューター");
		addEntitySubtitles("sandstone_shooter", "砂岩シューター");
		addEntitySubtitles("molten_stone_shooter", "溶石シューター");
		add("container.stoneadventure.stone_smithing_table", "鍛造");
		//endregion

		//region 补全缺失条目
		add("block.stoneadventure.petrified_husk", "石化した遺骸");
		add("commands.stoneadventure.petrify.set", "%s 体の石化値を %s%% に設定しました");
		add("container.stoneadventure.trail_compass", "軌跡の羅針盤");
		add("effect.stoneadventure.totem_ward", "不石化の護り");
		add("entity.stoneadventure.pale_martyr", "白衣の殉教者");
		add("entity.stoneadventure.pale_martyr_shard", "殉教者の欠片");
		add("fluid.stoneadventure.oil", "石油");
		add("hud.stoneadventure.petrified", "完全に石化している");
		add("item.stoneadventure.inlaid_essence_bead_coagulate_armor", "髄嵌めの石珠·§7凝甲§r");
		add("item.stoneadventure.inlaid_essence_bead_concuss", "髄嵌めの石珠·§8眩暈§r");
		add("item.stoneadventure.inlaid_essence_bead_dash", "髄嵌めの石珠·§b突進§r");
		add("item.stoneadventure.inlaid_essence_bead_petrification", "髄嵌めの石珠·§8石化§r");
		add("item.stoneadventure.inlaid_essence_bead_return_blade", "髄嵌めの石珠·§b返刃§r");
		add("item.stoneadventure.inlaid_essence_bead_sonic", "髄嵌めの石珠·§3尖嘯§r");
		add("item.stoneadventure.inlaid_essence_bead_unpetrified", "髄嵌めの石珠·§7不石化§r");
		add("item.stoneadventure.inlaid_essence_bead_veil", "髄嵌めの石珠·§3幽暗§r");
		add("item.stoneadventure.potion_of_growth", "発芽のポーション");
		add("item.stoneadventure.potion_of_growth.effect.growth", "発芽のポーション");
		add("item.stoneadventure.septem_seal_stone", "七兆の印石");
		add("item.stoneadventure.septem_seal_stone.desc", "七つの呪いと七つの祝福がこの石に封じられている。");
		add("item.stoneadventure.septem_seal_stone.desc2", "真の力はまだ目覚めていない。");
		add("item.stoneadventure.totem_of_petrification_ward", "不石化のトーテム");
		add("item.stoneadventure.totem_of_petrification_ward.activated", "不石化の護りが発動した");
		add("item.stoneadventure.totem_of_petrification_ward.desc", "§r§7右クリック：10 分間の不石化の護りを得て、石化を解除する§r");
		add("item.stoneadventure.totem_of_petrification_ward.desc2", "§r§8不石化の護りは石化を完全に防ぐが、耐久を 100 消費する§r");
		add("item.stoneadventure.stone_encyclopedia", "磐石大典");
		add("item.stoneadventure.stone_encyclopedia.missing_patchouli", "『磐石大典』を読むには Patchouli が必要です。");
		add("item.stoneadventure.stone_encyclopedia.received", "『磐石大典』を手に入れた。");
		add("item.stoneadventure.trail_compass", "軌跡の羅針盤");
		add("itemGroup.stoneadventure.stone_adventure_blocks", "Stone Adventure-ブロック");
		add("itemGroup.stoneadventure.stone_adventure_spawn_eggs", "Stone Adventure-スポーンエッグ");
		add("stoneadventure.dash.not_ready", "突進のチャージが足りない");
		add("stoneadventure.pale_martyr.binding_hint", "もう一度石化した遺骸を右クリックすると殉教者を召喚する");
		add("stoneadventure.pale_martyr.binding_hint_low", "レベル 55 に達してから、もう一度石化した遺骸を右クリックする");
		add("stoneadventure.pale_martyr.binding_hud", "遺骸の共鳴 · 白衣の殉教者");
		add("stoneadventure.pale_martyr.binding_started", "石化した遺骸があなたと共鳴した。もう一度右クリックで召喚できる");
		add("stoneadventure.abyss_eye.sky_gaze", "千眼の凝視");
		add("stoneadventure.pale_martyr.phase2", "白衣の殉教者が自らの殻を引き裂いた");
		add("stoneadventure.pale_martyr.seal_claimed", "七兆の印石があなたを主と認めた");
		add("stoneadventure.petrified_husk.awaken", "石化した遺骸が目覚めた");
		add("stoneadventure.petrified_husk.level_too_low", "汝の魂は澄んでおり、まだ聴かれない");
		add("stoneadventure.septem.already", "七兆の封印はすでにあなたにある");
		add("stoneadventure.septem.bound_body", "七つの呪いと七つの祝福が同時に降りかかる。");
		add("stoneadventure.septem.bound_title", "七兆の封印が解かれた");
		add("stoneadventure.septem.cmd.bless_done", "%s 番目の七つの祝福を解除した");
		add("stoneadventure.septem.cmd.curse_done", "%s 番目の七つの呪いを解除した");
		add("stoneadventure.septem.curse1_blocked", "もう眠れない");
		add("stoneadventure.septem.curse2_blocked", "村人と行商人はあなたとの取引を拒む");
		add("stoneadventure.septem.unc_5_done", "低光での失明の呪いが解かれた");
		add("stoneadventure.sonic.not_ready", "尖嘯のチャージが足りない");
		add("stoneadventure.stone_tide.begin", "§c§l石の潮流が発生！大量の石の生物が押し寄せる！");
		add("stoneadventure.stone_tide.end", "§a石の潮流は収まった…");
		add("stoneadventure.stone_tide.sleep_blocked", "石の潮流の間は眠れない");
		add("stoneadventure.stone_tide.unlocked", "§c§l時空の裂け目が生じた。夜に石の潮流が起こりうる");
		add("stoneadventure.trail_compass.cooldown", "軌跡の羅針盤はまだ冷却中");
		add("stoneadventure.trail_compass.found", "軌跡の羅針盤は %s, %s, %s を指す（%s ブロック）");
		add("stoneadventure.trail_compass.found_target", "%s：%s, %s, %s（%s ブロック）");
		add("stoneadventure.trail_compass.not_found", "軌跡の羅針盤は近くに目標を見つけられなかった");
		add("stoneadventure.trail_compass.not_found_target", "近くに%sは見つからない");
		add("stoneadventure.trail_compass.target.ancient_stone_altar", "古の石の祭壇");
		add("stoneadventure.trail_compass.target.barren_stone_fields", "磐石の荒地");
		add("stoneadventure.trail_compass.target.snatcher_camp", "略奪者の野営地");
		add("stoneadventure.trail_compass.target.stone_battle_tower", "石の戦塔");
		add("stoneadventure.trail_compass.target.stone_hoodoo_fields", "石柱の荒野");
		add("stoneadventure.trail_compass.target.stone_sacrifice_land", "石の生贄の地");
		add("stoneadventure.trail_compass.target.sunken_stone_altar", "沈んだ古の石の祭壇");
		addEntitySubtitles("pale_martyr", "白衣の殉教者");
		addEntitySubtitles("pale_martyr_shard", "殉教者の欠片");
		addSubtitle("entity.abyss_eye.ambient", "深淵の眼の囁き");
		addSubtitle("entity.abyss_eye.hurt", "深淵の眼が負傷");
		addSubtitle("entity.abyss_eye.death", "深淵の眼が消滅");
		addSubtitle("entity.abyss_eye.gaze_charge", "双眸が標的を捕捉");
		addSubtitle("entity.abyss_eye.gaze_fire", "双眸が光線を放つ");
		addSubtitle("entity.abyss_eye.gaze_hit", "双眸の光線が着弾");
		addSubtitle("entity.abyss_eye.gaze_pulse", "双眸の光線が脈動");
		addSubtitle("entity.abyss_eye.gaze_burst", "双眸の光線が収束爆発");
		addSubtitle("entity.abyss_eye.petrify_charge", "石化の凝視を溜める");
		addSubtitle("entity.abyss_eye.petrify_scan", "石化の凝視がなぎ払う");
		addSubtitle("entity.abyss_eye.volley_charge", "瞳の欠片が集まる");
		addSubtitle("entity.abyss_eye.volley", "瞳の欠片が一斉射撃");
		addSubtitle("entity.abyss_eye.orb_pop", "瞳弾が破裂");
		addSubtitle("entity.abyss_eye.tide_charge", "暗潮が集まる");
		addSubtitle("entity.abyss_eye.tide", "暗潮が外へ押し寄せる");
		addSubtitle("entity.abyss_eye.shift", "瞳影が消える");
		addSubtitle("entity.abyss_eye.shift_arrive", "深淵の眼が現れる");
		addSubtitle("entity.abyss_eye.decoy", "残像の瞳が爆発");
		addSubtitle("entity.abyss_eye.call", "スカルクの呼び声");
		addSubtitle("entity.abyss_eye.call_spawn", "深淵の眷属が出現");
		addSubtitle("entity.abyss_eye.roar", "千目の合璧が始まる");
		addSubtitle("entity.abyss_eye.finale_lock", "千目の合璧があなたを捕捉");
		addSubtitle("entity.abyss_eye.finale_strike", "千目の合璧が光柱を落とす");
		addSubtitle("entity.abyss_eye.phase_transition", "深淵の眼が第二形態へ");
		addSubtitle("entity.abyss_eye.triple_charge", "三重の巨眼が標的を捕捉");
		addSubtitle("entity.abyss_eye.triple_fire", "三重の巨眼が放つ");
		addSubtitle("entity.abyss_eye.triple_hit", "三重の光線が着弾");
		addSubtitle("entity.abyss_eye.triple_pulse", "三重の光線が脈動");
		addSubtitle("entity.abyss_eye.triple_burst", "三重の光線が収束");
		addSubtitle("entity.abyss_eye.rift_lock", "裂界の十字が浮かぶ");
		addSubtitle("entity.abyss_eye.rift_cut", "裂界の十字が裂ける");
		addSubtitle("entity.abyss_eye.singularity_pull", "帰墟の特異点が引き寄せる");
		addSubtitle("entity.abyss_eye.singularity_beat", "特異点が拍動");
		addSubtitle("entity.abyss_eye.singularity", "帰墟の特異点が崩壊");
		addSubtitle("entity.abyss_eye.beams_charge", "瞳光の回転を溜める");
		addSubtitle("entity.abyss_eye.beams_open", "四本の瞳光が展開");
		addSubtitle("entity.abyss_eye.beams_sweep", "瞳光が回転しながら薙ぎ払う");
		addSubtitle("entity.abyss_eye.swarm", "深淵の獣潮が咆哮");
		addSubtitle("entity.abyss_eye.swarm_spawn", "深淵の獣潮が湧き出す");
		addSubtitle("entity.abyss_eye.storm_charge", "千目の嵐が昇る");
		addSubtitle("entity.abyss_eye.storm_open", "千目の嵐が開く");
		addSubtitle("entity.abyss_eye.storm_wave", "嵐の瞳弾が一斉射撃");
		addSubtitle("entity.abyss_eye.storm_last", "千目の嵐の最終波");
		addAdvancement("stone_adventure/ach/ultimate_sword", "究極のエクスカリバー", "究極の圧縮石の剣を入手する");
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
		addSubtitle(entityId + ".hurt", entityName + "：負傷");
		addSubtitle(entityId + ".death", entityName + "：死亡");
		addSubtitle(entityId + ".step", entityName + "：徘徊");
	}
	//endregion
}
