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

public class SaI18ZhCn extends LanguageProvider {
	public static final String[] GRADE = new String[]{"一级压缩", "二级压缩", "三级压缩", "四级压缩", "五级压缩"};

	public SaI18ZhCn(PackOutput output) {
		super(output, SA_ID, "zh_cn");
	}

	@Override
	protected void addTranslations() {
		//region 提示文本
		getModName(SA_ID, "磐石之旅");
		add("stoneadventure.stone_tide.begin", "§c§l石潮爆发！大量石头生物正在涌来！");
		add("stoneadventure.stone_tide.end", "§a石潮平息了...");
		add("stoneadventure.stone_tide.unlocked", "§c§l时空的裂隙已然形成，石潮将有概率在晚上出现");
		add("stoneadventure.stone_tide.sleep_blocked", "石潮期间无法入睡");
		add("stoneadventure.petrified_husk.level_too_low", "尔灵澄净，未蒙垂听");
		add("stoneadventure.petrified_husk.awaken", "石化遗骸苏醒了");
		add("stoneadventure.abyss_eye.sky_gaze", "千目悬空");
		add("stoneadventure.pale_martyr.phase2", "白衣的殉道者撕开了自己的躯壳");
		add("stoneadventure.pale_martyr.binding_hud", "遗骸共鸣 · 白衣的殉道者");
		add("stoneadventure.pale_martyr.binding_hint", "再次右键石化遗骸，召唤殉道者");
		add("stoneadventure.pale_martyr.binding_hint_low", "达到 55 级后再次右键石化遗骸");
		add("stoneadventure.pale_martyr.binding_started", "石化遗骸已与你共鸣，再次右键即可召唤");
		add("stoneadventure.pale_martyr.seal_claimed", "七兆印石已认你为主");
		add("stoneadventure.trail_compass.cooldown", "寻迹罗盘尚未冷却");
		add("stoneadventure.trail_compass.not_found", "寻迹罗盘没有发现附近的目标");
		add("stoneadventure.trail_compass.found", "寻迹罗盘指向：%s, %s, %s（距离 %s 格）");
		add("stoneadventure.trail_compass.not_found_target", "附近没有发现%s");
		add("stoneadventure.trail_compass.found_target", "%s：%s, %s, %s（距离 %s 格）");
		add("container.stoneadventure.trail_compass", "寻迹罗盘");
		add("stoneadventure.trail_compass.target.barren_stone_fields", "磐石荒地");
		add("stoneadventure.trail_compass.target.stone_hoodoo_fields", "石柱荒原");
		add("stoneadventure.trail_compass.target.ancient_stone_altar", "古石祭坛");
		add("stoneadventure.trail_compass.target.snatcher_camp", "掠宝者营地");
		add("stoneadventure.trail_compass.target.stone_battle_tower", "石之战塔");
		add("stoneadventure.trail_compass.target.stone_sacrifice_land", "石祭之地");
		add("stoneadventure.trail_compass.target.sunken_stone_altar", "沉没古石祭坛");
		add("stoneadventure.septem.already", "七兆封印已经在你身上");
		add("stoneadventure.septem.bound_title", "七兆封印已解开");
		add("stoneadventure.septem.bound_body", "七道诅咒与七道祝福同时降临。");
		add("stoneadventure.septem.curse1_blocked", "你再也无法入睡");
		add("stoneadventure.septem.curse2_blocked", "村民与行商拒绝与你交易");
		add("stoneadventure.septem.unc_5_done", "低光失明之咒已解除");
		add("stoneadventure.septem.cmd.curse_done", "已解除第 %s 条七咒");
		add("stoneadventure.septem.cmd.bless_done", "已解除第 %s 条七福");
		addSubtitle("sacrificial_blood_infusion", "血祭瓶注入");
		addSubtitle("poured_into_the_bottle", "血注入瓶中");
		add("stoneadventure.ersatz_blood_vial.chaos", "你感到了「混沌」");
		add("stoneadventure.blood_bottle.bad_taste", "不好喝");
		add("effect.stoneadventure.petrification", "石化");
		add("container.stoneadventure.stone_crafting_table", "合成");
		//endregion

		//region 方块与物品
		add(SaBlocks.OIL_BLOCK.get(), "石油");
		add(SaItems.OIL_BUCKET.get(), "石油桶");
		add("fluid_type.stoneadventure.oil", "石油");
		add("fluid.stoneadventure.oil", "石油");
		add(SaBlocks.MIMIC_STONE_FLOWER.get(), "拟态石华");
		add(SaBlocks.STONE_SMITHING_TABLE.get(), "石头锻造台");
		add(SaBlocks.STONE_ESSENCE_ORE.get(), "石髓矿石");
		add(SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(), "深层石髓矿石");
		add(SaBlocks.ABYSS_ORE.get(), "深渊矿石");
		add(SaBlocks.DEEPSLATE_ABYSS_ORE.get(), "深层深渊矿石");
		add(SaBlocks.GLASSROCK_BLOCK.get(), "琉璃岩");
		add(SaItems.STONE_SUMMONER.get(), "血祭石柱");
		add(SaItems.STONE_SUMMONER_ACTIVATED.get(), "激活的血祭石柱");
		add(SaBlocks.STONE_CRAFTING_TABLE.get(), "石头工作台");
		add(SaBlocks.PETRIFIED_HUSK.get(), "石化遗骸");
		add(SaBlocks.PETRIFIED_OAK_LOG.get(), "石化橡木原木");
		add(SaBlocks.PETRIFIED_OAK_LEAVES.get(), "石化橡木树叶");
		add(SaBlocks.PETRIFIED_SPRUCE_LOG.get(), "石化云杉原木");
		add(SaBlocks.PETRIFIED_BIRCH_LOG.get(), "石化白桦原木");
		add(SaBlocks.PETRIFIED_JUNGLE_LOG.get(), "石化丛林原木");
		add(SaBlocks.PETRIFIED_ACACIA_LOG.get(), "石化金合欢原木");
		add(SaBlocks.PETRIFIED_DARK_OAK_LOG.get(), "石化深色橡木原木");
		add(SaBlocks.PETRIFIED_MANGROVE_LOG.get(), "石化红树原木");
		add(SaBlocks.PETRIFIED_CHERRY_LOG.get(), "石化樱花原木");
		add(SaBlocks.PETRIFIED_SPRUCE_LEAVES.get(), "石化云杉树叶");
		add(SaBlocks.PETRIFIED_BIRCH_LEAVES.get(), "石化白桦树叶");
		add(SaBlocks.PETRIFIED_JUNGLE_LEAVES.get(), "石化丛林树叶");
		add(SaBlocks.PETRIFIED_ACACIA_LEAVES.get(), "石化金合欢树叶");
		add(SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get(), "石化深色橡木树叶");
		add(SaBlocks.PETRIFIED_MANGROVE_LEAVES.get(), "石化红树树叶");
		add(SaBlocks.PETRIFIED_CHERRY_LEAVES.get(), "石化樱花树叶");
		add(SaCreativeModeTabs.STONE_ADVENTURE, "磐石之旅");
		add(SaCreativeModeTabs.STONE_ADVENTURE_BLOCKS, "磐石之旅-方块");
		add(SaCreativeModeTabs.STONE_ADVENTURE_SPAWN_EGGS, "磐石之旅-刷怪蛋");
		add(SaCreativeModeTabs.PETRIFIED_BLOCK, "磐石之旅-石化方块");
		add(SaItems.STONE_HEART.get(), "石心");
		add(SaJukeboxSongs.DESCRIPTION_KEY, "CTN Studios - 磐石之旅");
		add(SaItems.MUSIC_DISC_STONE_ADVENTURE.get(), "音乐唱片");
		add(SaItems.STONE_STAR.get(), "石之星");
		add(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT1.get(), "终极压缩石剑 ACT1");
		add(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT2.get(), "终极压缩石剑 ACT2");
		add(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT3.get(), "终极压缩石剑 ACT3");
		add(SaItems.ABYSS_STONE_STAR.get(), "深渊石之星");
		add(SaItems.ABYSS_EYE.get(), "深渊之眼");
		add(SaItems.NETHER_STONE_STAR.get(), "熔火石之星");
		add(SaItems.END_STONE_STAR.get(), "终末石之星");
		add(SaItems.GLASSROCK_SHARD.get(), "琉璃碎片");
		add(SaItems.ABYSS_GLASSROCK_SHARD.get(), "深渊琉璃残片");
		add(SaItems.BUDDING_STONE.get(), "新生之石");
		add(SaItems.SACRIFICIAL_BLADE.get(), "献祭短刀");
		add(SaItems.VEILED_STONE.get(), "藏生之石");
		add(SaItems.WITHERED_STONE.get(), "葬生之石");
		add(SaItems.BURSTING_CORE.get(), "迸裂石核");
		add(SaItems.HEAD_DEBRIS.get(), "头颅残骸");
		add(SaItems.LAVATIC_REMAINS.get(), "熔岩余骸");
		add(SaItems.OILY_WITHERED_REMAINS.get(), "富油的槁骸化石");
		add(SaItems.WITHERED_REMAINS.get(), "槁骸化石");
		add(SaItems.HEAD_SHARD.get(), "头颅残片");
		add(SaItems.STONE_TEAR.get(), "石化之泪");
		add(SaItems.RAW_STONE_ESSENCE.get(), "原石髓");
		add(SaItems.BLOOD_OFFERING_VIAL.get(), "血祭之瓶");
		add(SaItems.STONE_ESSENCE.get(), "石髓");
		add(SaItems.BLOOD_BOTTLE.get(), "血瓶");
		add(SaItems.ERSATZ_BLOOD_VIAL.get(), "赝血祭瓶");
		add(SaItems.STONE_ESSENCE_CRYSTAL.get(), "晶石髓");
		add("item.stoneadventure.stone_encyclopedia", "磐石大典");
		add("item.stoneadventure.stone_encyclopedia.missing_patchouli", "需要安装 Patchouli（帕秋莉手册）才能阅读。");
		add("item.stoneadventure.stone_encyclopedia.received", "已获得《磐石大典》。");
		add(SaItems.TRAIL_COMPASS.get(), "寻迹罗盘");
		add(SaItems.SEPTEM_SEAL_STONE.get(), "七兆印石");
		add("item.stoneadventure.septem_seal_stone.desc", "七道诅咒与七道祝福被封印在这块石中。");
		add("item.stoneadventure.septem_seal_stone.desc2", "真正的力量尚未苏醒。");
		add(SaItems.INLAID_ESSENCE_BEAD.get(), "镶髓石珠");
		add(SaItems.EXPANSION_SLAB.get(), "扩容石板");
		add(SaItems.SOLIDIFIED_SLAB.get(), "固化石板");
		add(SaItems.ADVANCED_EXPANSION_SLAB.get(), "高级扩容石板");
		add(SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get(), "镶髓石珠·§a再生§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get(), "镶髓石珠·§c战意§r");
		add(SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get(), "镶髓石珠·§9夜视§r");
		add(SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST.get(), "镶髓石珠·§a生机§r");
		add(SaItems.INLAID_ESSENCE_BEAD_STUN.get(), "镶髓石珠·§8震击§r");
		add(SaItems.INLAID_ESSENCE_BEAD_RESISTANCE.get(), "镶髓石珠·§7抗性§r");
		add(SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get(), "镶髓石珠·§b净化§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get(), "镶髓石珠·§5失明§r");
		add(SaItems.INLAID_ESSENCE_BEAD_WITHER.get(), "镶髓石珠·§0凋零§r");
		add(SaItems.INLAID_ESSENCE_BEAD_COMBO.get(), "镶髓石珠·§6连峰§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BLEEDING.get(), "镶髓石珠·§c失血§r");
		add(SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE.get(), "镶髓石珠·§e积爆§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BULWARK.get(), "镶髓石珠·§7坚壁§r");
		add(SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE.get(), "镶髓石珠·§c抗火§r");
		add(SaItems.INLAID_ESSENCE_BEAD_SPEED.get(), "镶髓石珠·§b迅捷§r");
		add(SaItems.INLAID_ESSENCE_BEAD_KEEN.get(), "镶髓石珠·§d锐利§r");
		add(SaItems.INLAID_ESSENCE_BEAD_EXECUTE.get(), "镶髓石珠·§4处决§r");
		add(SaItems.INLAID_ESSENCE_BEAD_SUNDER.get(), "镶髓石珠·§4破甲§r");
		add(SaItems.INLAID_ESSENCE_BEAD_DAZE.get(), "镶髓石珠·§8致盲§r");
		add(SaItems.INLAID_ESSENCE_BEAD_COAGULATE_ARMOR.get(), "镶髓石珠·§7凝甲§r");
		add(SaItems.INLAID_ESSENCE_BEAD_CONCUSS.get(), "镶髓石珠·§8昏眩§r");
		add(SaItems.INLAID_ESSENCE_BEAD_DASH.get(), "镶髓石珠·§b迅突§r");
		add(SaItems.INLAID_ESSENCE_BEAD_RETURN_BLADE.get(), "镶髓石珠·§b回锋§r");
		add(SaItems.INLAID_ESSENCE_BEAD_SONIC.get(), "镶髓石珠·§3尖啸§r");
		add(SaItems.INLAID_ESSENCE_BEAD_VEIL.get(), "镶髓石珠·§3幽暗§r");
		add(SaItems.INLAID_ESSENCE_BEAD_UNPETRIFIED.get(), "镶髓石珠·§7不石§r");
		add(SaItems.INLAID_ESSENCE_BEAD_PETRIFICATION.get(), "镶髓石珠·§8石化§r");
		add(SaItems.TOTEM_OF_PETRIFICATION_WARD.get(), "不石图腾");
		add("item.stoneadventure.totem_of_petrification_ward.desc", "§r§7右键使用：获得 10 分钟不石护盾并清除石化§r");
		add("item.stoneadventure.totem_of_petrification_ward.desc2", "§r§8不石护盾可完全免疫石化，消耗 100 点耐久§r");
		add("item.stoneadventure.totem_of_petrification_ward.activated", "不石护盾已生效");
		add("effect.stoneadventure.totem_ward", "不石护盾");
		add("hud.stoneadventure.petrified", "你已完全石化");
		add("commands.stoneadventure.petrify.set", "已将 %s 个目标的石化值设为 %s%%");
		add("stoneadventure.sonic.not_ready", "尖啸蓄能不足");
		add("stoneadventure.dash.not_ready", "迅突蓄能不足");
		add(SaBlocks.STONE_TOTEM_DOLL.get(), "石之图腾模型");
		add(SaBlocks.VOLCANIC_ROCK.get(), "火山岩");
		add(SaBlocks.COOLED_VOLCANIC_ROCK.get(), "冷却火山岩");
		add(SaBlocks.MOLTEN_VOLCANIC_ROCK.get(), "熔融火山岩");
		add(SaBlocks.PUMICE.get(), "浮石");
		add(SaBlocks.RED_SCORIA.get(), "红火山渣");
		add(SaBlocks.VOLCANIC_ASH_BLOCK.get(), "火山灰块");
		add(SaBlocks.VOLCANIC_VENT.get(), "火山口");
		add(SaItems.VOLCANIC_ASH.get(), "火山灰");
		//endregion

		//region 药水
		add("item.minecraft.potion.effect.blindness", "失明药水");
		add("item.minecraft.potion.effect.longer_blindness", "失明药水");
		add("item.minecraft.splash_potion.effect.blindness", "喷溅型失明药水");
		add("item.minecraft.splash_potion.effect.longer_blindness", "喷溅型失明药水");
		add("item.minecraft.lingering_potion.effect.blindness", "滞留型失明药水");
		add("item.minecraft.lingering_potion.effect.longer_blindness", "滞留型失明药水");
		add("item.minecraft.tipped_arrow.effect.blindness", "失明之箭");
		add("item.minecraft.tipped_arrow.effect.longer_blindness", "失明之箭");
		add("item.minecraft.potion.effect.growth", "萌芽药水");
		add("item.minecraft.splash_potion.effect.growth", "喷溅型萌芽药水");
		add("item.minecraft.lingering_potion.effect.growth", "滞留型萌芽药水");
		add("item.minecraft.tipped_arrow.effect.growth", "萌芽之箭");
		add("item.stoneadventure.potion_of_growth", "萌芽药水");
		add("item.minecraft.potion.effect.petrifying", "石化药水");
		add("item.minecraft.splash_potion.effect.petrifying", "喷溅型石化药水");
		add("item.minecraft.lingering_potion.effect.petrifying", "滞留型石化药水");
		add("item.minecraft.tipped_arrow.effect.petrifying", "石化之箭");
		add("item.minecraft.potion.effect.unpetrified", "不石药水");
		add("item.minecraft.splash_potion.effect.unpetrified", "喷溅型不石药水");
		add("item.minecraft.lingering_potion.effect.unpetrified", "滞留型不石药水");
		add("item.minecraft.tipped_arrow.effect.unpetrified", "不石之箭");
		add("item.minecraft.potion.effect.unpetrification", "去石药水");
		add("item.minecraft.splash_potion.effect.unpetrification", "喷溅型去石药水");
		add("item.minecraft.lingering_potion.effect.unpetrification", "滞留型去石药水");
		add("item.minecraft.tipped_arrow.effect.unpetrification", "去石之箭");
		add("effect.stoneadventure.petrifying", "石化侵蚀");
		add("effect.stoneadventure.unpetrified", "不石");
		add("effect.stoneadventure.unpetrification", "去石");
		add("message.stoneadventure.struggle_progress", "正在挣脱石壳… %s%%");
		add("message.stoneadventure.struggle_break", "石壳彻底崩碎，你完全脱困了！");
		add("message.stoneadventure.struggle_half", "石壳被撑开，当前石化值 %s%%；下次挣脱可直接击碎石壳");
		add("message.stoneadventure.struggle_cooldown", "石壳还未松动，%s 秒后再试");
		add("key.categories.stoneadventure", "磐石之旅");
		add("key.stoneadventure.stone_heart_rescue", "石心共鸣");
		add("key.stoneadventure.stone_heart_hud", "石心显示切换");
		add("key.stoneadventure.struggle", "挣扎（长按）");
		add("message.stoneadventure.stone_heart_rescue", "石心共鸣，石壳崩碎！");
		add("message.stoneadventure.stone_heart_missing", "身上没有石心，无法共鸣");
		add("message.stoneadventure.stone_heart_upgrade", "石心等级：%s");
		add("message.stoneadventure.stone_heart_max", "石心已达到最高等级");
		add("message.stoneadventure.stone_heart_low_level", "这颗石心的等级不高于你当前的石心");
		add("lore.stoneadventure.stone_heart_level", "石心等级：%s");
		add("message.stoneadventure.stone_heart_hud_heart", "石心显示：心形");
		add("message.stoneadventure.stone_heart_hud_bar", "石心显示：血条");
		add("item.stoneadventure.potion_of_growth.effect.growth", "萌芽药水");
		add("item.minecraft.potion.effect.corruption", "腐蚀药水");
		add("item.minecraft.splash_potion.effect.corruption", "喷溅型腐蚀药水");
		add("item.minecraft.lingering_potion.effect.corruption", "滞留型腐蚀药水");
		add("item.minecraft.tipped_arrow.effect.corruption", "腐蚀之箭");
		//endregion

		//region 实体
		add(SaEntityTypes.STONE_GUARD.get(), "石头守卫");
		add(SaEntityTypes.MOSSY_STONE_GUARD.get(), "苔石守卫");
		add(SaEntityTypes.MOLTEN_STONE_GUARD.get(), "熔铸石头守卫");
		add(SaEntityTypes.SANDSTONE_GUARD.get(), "砂岩守卫");
		add(SaEntityTypes.DEEPSLATE_STONE_GUARD.get(), "深板岩守卫");
		add(SaEntityTypes.ELDER_STONE_GUARD.get(), "远古石头守卫");
		add(SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(), "熔铸远古石头守卫");
		add(SaEntityTypes.STONE_SHOOTER.get(), "石头射手");
		add(SaEntityTypes.MOSSY_STONE_SHOOTER.get(), "苔石射手");
		add(SaEntityTypes.SANDSTONE_SHOOTER.get(), "砂岩射手");
		add(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(), "深板岩射手");
		add(SaEntityTypes.MOLTEN_STONE_SHOOTER.get(), "熔铸石头射手");
		add(SaEntityTypes.STONE_PUPPET.get(), "石头傀儡");
		add(SaEntityTypes.MOLTEN_STONE_PUPPET.get(), "熔铸石头傀儡");
		add(SaEntityTypes.ANCIENT_STONE_TOTEM.get(), "石之图腾");
		add(SaEntityTypes.STONE_BLOCK.get(), "石块");
		add(SaEntityTypes.SCULK_STATUE.get(), "幽匿石像");
		add(SaEntityTypes.STONE_VAGABOND.get(), "石头浪人");
		add(SaEntityTypes.WANDERING_COLLECTOR.get(), "流浪收藏家");
		add(SaEntityTypes.STONE_VENDOR.get(), "石头行商");
		add(SaEntityTypes.SNATCHER.get(), "掠宝者");
		add(SaEntityTypes.SPIRE_REMNANT.get(), "高塔余裔");
		add(SaEntityTypes.STONE_FISSURING_HUSK.get(), "迸裂石壳");
		add(SaEntityTypes.PALE_MARTYR.get(), "白衣的殉道者");
		add(SaEntityTypes.PALE_MARTYR_SHARD.get(), "殉道者碎片");
		add(SaEntityTypes.ABYSS_BEAST.get(), "深渊兽");
		add(SaEntityTypes.ABYSS_WORM.get(), "深渊蠕虫");
		add(SaEntityTypes.ABYSS_EYE.get(), "深渊之眼");
		//endregion

		//region 刷怪蛋
		add(SaItems.ABYSS_WORM_SPAWN_EGG.get(), "深渊蠕虫刷怪蛋");
		add(SaItems.ABYSS_EYE_SPAWN_EGG.get(), "深渊之眼刷怪蛋");
		add(SaItems.SPIRE_REMNANT_SPAWN_EGG.get(), "高塔余裔刷怪蛋");
		add(SaItems.ABYSS_BEAST_SPAWN_EGG.get(), "深渊兽刷怪蛋");
		add(SaItems.STONE_GUARD_SPAWN_EGG.get(), "石头守卫刷怪蛋");
		add(SaItems.SCULK_STATUE_SPAWN_EGG.get(), "幽匿石像刷怪蛋");
		add(SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get(), "苔石守卫刷怪蛋");
		add(SaItems.STONE_VENDOR_SPAWN_EGG.get(), "石头行商刷怪蛋");
		add(SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get(), "流浪收藏家刷怪蛋");
		add(SaItems.STONE_BLOCK_SPAWN_EGG.get(), "石块刷怪蛋");
		add(SaItems.SNATCHER_SPAWN_EGG.get(), "掠宝者刷怪蛋");
		add(SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get(), "熔铸石头守卫刷怪蛋");
		add(SaItems.SANDSTONE_GUARD_SPAWN_EGG.get(), "砂岩守卫刷怪蛋");
		add(SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get(), "深板岩守卫刷怪蛋");
		add(SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get(), "远古石头守卫刷怪蛋");
		add(SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get(), "熔铸远古石头守卫刷怪蛋");
		add(SaItems.STONE_SHOOTER_SPAWN_EGG.get(), "石头射手刷怪蛋");
		add(SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get(), "苔石射手刷怪蛋");
		add(SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get(), "砂岩射手刷怪蛋");
		add(SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get(), "深板岩射手刷怪蛋");
		add(SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get(), "熔铸石头射手刷怪蛋");
		add(SaItems.STONE_PUPPET_SPAWN_EGG.get(), "石头傀儡刷怪蛋");
		add(SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get(), "熔铸石头傀儡刷怪蛋");
		add(SaItems.STONE_VAGABOND_SPAWN_EGG.get(), "石头浪人刷怪蛋");
		add(SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get(), "石之图腾刷怪蛋");
		add(SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get(), "迸裂石壳刷怪蛋");
		add(SaItems.PALE_MARTYR_SPAWN_EGG.get(), "白衣的殉道者刷怪蛋");
		//endregion

		//region 群系
	add("biome.stoneadventure.volcanic_fields", "火山原野");
	add("biome.stoneadventure.deep_erosion", "深度侵蚀");
	//endregion

	//region 音效字幕
		addEntitySubtitles("stone_guard", "石头守卫");
		addEntitySubtitles("mossy_stone_guard", "苔石守卫");
		addSubtitle("stone_transform", "石头守卫转化");
		addSubtitle("stone_transform2", "石头射手转化");
		addEntitySubtitles("molten_stone_guard", "熔铸石头守卫");
		addEntitySubtitles("deepslate_stone_guard", "深板岩守卫");
		addEntitySubtitles("molten_elder_stone_guard", "熔铸远古石头守卫");
		addEntitySubtitles("stone_shooter", "石头射手");
		addEntitySubtitles("mossy_stone_shooter", "苔石射手");
		addEntitySubtitles("deepslate_stone_shooter", "深板岩射手");
		addEntitySubtitles("sandstone_shooter", "砂岩射手");
		addEntitySubtitles("molten_stone_shooter", "熔铸石头射手");
		addEntitySubtitles("pale_martyr", "白衣的殉道者");
		addEntitySubtitles("pale_martyr_shard", "殉道者碎片");
		addSubtitle("entity.abyss_eye.ambient", "深渊之眼低语");
		addSubtitle("entity.abyss_eye.hurt", "深渊之眼受伤");
		addSubtitle("entity.abyss_eye.death", "深渊之眼消亡");
		addSubtitle("entity.abyss_eye.gaze_charge", "双瞳锁定目标");
		addSubtitle("entity.abyss_eye.gaze_fire", "双瞳发射射线");
		addSubtitle("entity.abyss_eye.gaze_hit", "双瞳射线落地");
		addSubtitle("entity.abyss_eye.gaze_pulse", "双瞳射线脉冲");
		addSubtitle("entity.abyss_eye.gaze_burst", "双瞳收束爆裂");
		addSubtitle("entity.abyss_eye.petrify_charge", "石化凝视蓄力");
		addSubtitle("entity.abyss_eye.petrify_scan", "石化凝视扫过");
		addSubtitle("entity.abyss_eye.volley_charge", "碎瞳聚集");
		addSubtitle("entity.abyss_eye.volley", "碎瞳弹幕齐射");
		addSubtitle("entity.abyss_eye.orb_pop", "瞳弹破裂");
		addSubtitle("entity.abyss_eye.tide_charge", "暗潮聚集");
		addSubtitle("entity.abyss_eye.tide", "暗潮向外冲击");
		addSubtitle("entity.abyss_eye.shift", "瞳影隐去");
		addSubtitle("entity.abyss_eye.shift_arrive", "深渊之眼现身");
		addSubtitle("entity.abyss_eye.decoy", "残瞳引爆");
		addSubtitle("entity.abyss_eye.call", "幽匿呼唤");
		addSubtitle("entity.abyss_eye.call_spawn", "深渊眷属出土");
		addSubtitle("entity.abyss_eye.roar", "千目合璧开启");
		addSubtitle("entity.abyss_eye.finale_lock", "千目合璧锁定你");
		addSubtitle("entity.abyss_eye.finale_strike", "千目合璧降下光柱");
		addSubtitle("entity.abyss_eye.phase_transition", "深渊之眼进入第二形态");
		addSubtitle("entity.abyss_eye.triple_charge", "三叠巨眼锁定目标");
		addSubtitle("entity.abyss_eye.triple_fire", "三叠巨眼发射");
		addSubtitle("entity.abyss_eye.triple_hit", "三叠射线落地");
		addSubtitle("entity.abyss_eye.triple_pulse", "三叠射线脉冲");
		addSubtitle("entity.abyss_eye.triple_burst", "三叠射线收束");
		addSubtitle("entity.abyss_eye.rift_lock", "裂界十字浮现");
		addSubtitle("entity.abyss_eye.rift_cut", "裂界十字撕裂");
		addSubtitle("entity.abyss_eye.singularity_pull", "归墟奇点牵引");
		addSubtitle("entity.abyss_eye.singularity_beat", "奇点搏动");
		addSubtitle("entity.abyss_eye.singularity", "归墟奇点坍缩");
		addSubtitle("entity.abyss_eye.beams_charge", "瞳光轮转蓄力");
		addSubtitle("entity.abyss_eye.beams_open", "四束瞳光展开");
		addSubtitle("entity.abyss_eye.beams_sweep", "瞳光旋转扫过");
		addSubtitle("entity.abyss_eye.swarm", "深渊兽潮呼啸");
		addSubtitle("entity.abyss_eye.swarm_spawn", "深渊兽潮涌出");
		addSubtitle("entity.abyss_eye.storm_charge", "千目风暴升空");
		addSubtitle("entity.abyss_eye.storm_open", "千目风暴张开");
		addSubtitle("entity.abyss_eye.storm_wave", "风暴瞳弹齐射");
		addSubtitle("entity.abyss_eye.storm_last", "千目风暴最后一波");

		//region 进度
		addAdvancement("stone_adventure", "磐石之旅", "从一颗石头之星开始。");
		addAdvancement("stone_adventure/quest/stone_crafting_table", "石头工作台", "用三级压缩圆石与石头之星合成。");
		addAdvancement("stone_adventure/quest/stone_smithing_table", "石头锻造台", "给武器与护甲镶入石珠。");
		addAdvancement("stone_adventure/quest/head_debris", "头颅残骸", "击败远古石头守卫掉落。");
		addAdvancement("stone_adventure/quest/head_shard", "头颅残片", "用头颅残骸合成。");
		addAdvancement("stone_adventure/quest/raw_stone_essence", "原石髓", "开采石髓矿石获得。");
		addAdvancement("stone_adventure/quest/stone_essence", "石髓", "烧炼原石髓获得。");
		addAdvancement("stone_adventure/quest/stone_essence_crystal", "晶石髓", "在工作台合成。");
		addAdvancement("stone_adventure/quest/inlaid_essence_bead", "镶髓石珠", "五级压缩石与晶石髓合成。");
		addAdvancement("stone_adventure/quest/expansion_slab", "扩容石板", "让工具多一次锻造机会。");
		addAdvancement("stone_adventure/quest/solidified_slab", "固化石板", "由压缩圆石、晶石髓与石板合成。");
		addAdvancement("stone_adventure/quest/stone_heart", "石心", "击败高塔余裔掉落。");
		addAdvancement("stone_adventure/quest/stone_tear", "石化之泪", "殉道者与潜伏者掉落。");
		addAdvancement("stone_adventure/quest/abyss_ore", "深渊矿石", "在深处开采深渊矿石。");
		addAdvancement("stone_adventure/quest/abyss_eye", "深渊之眼", "击败深渊之眼。");
		addAdvancement("stone_adventure/quest/sacrificial_blade", "献祭短刀", "在古石祭坛中找到。");
		addAdvancement("stone_adventure/quest/blood_bottle", "血瓶", "手持玻璃瓶使用献祭短刀。");
		addAdvancement("stone_adventure/quest/ersatz_blood_vial", "赝血祭瓶", "血瓶与石化材料合成。");
		addAdvancement("stone_adventure/quest/blood_offering_vial", "血祭之瓶", "在酿造台用石头之星提纯。");
		addAdvancement("stone_adventure/quest/stone_summoner_activated", "激活的血祭石柱", "灌入血祭之瓶后挖下。");
		addAdvancement("stone_adventure/quest/septem_seal_stone", "七兆印石", "击败白衣的殉道者掉落。");
		addAdvancement("stone_adventure/quest/seven_curses_seal", "七兆", "使用七兆印石。");
		addAdvancement("stone_adventure/quest/kill_warden", "监守者", "身负七兆击败监守者。");
		addAdvancement("stone_adventure/quest/seven_curses_unc_5", "低光失明", "解除第五道诅咒。");
		addAdvancement("stone_adventure/ach/stone_guard_ach", "刷石机", "击杀 50 只石头守卫。");
		addAdvancement("stone_adventure/ach/stone_shooter_ach", "刷石机2.0", "击杀 50 只石头射手。");
		addAdvancement("stone_adventure/ach/spire_remnant_ach", "真是黑心", "击杀 10 只高塔余裔。");
		addAdvancement("stone_adventure/ach/hit_with_arrow_ach", "神射手", "石箭命中 640 次。");
		addAdvancement("stone_adventure/ach/stone_totem_ach", "揭却四兆", "击败一次石之图腾。");
		addAdvancement("stone_adventure/ach/pale_martyr_ach", "揭却五兆", "击败一次白衣的殉道者。");
		addAdvancement("stone_adventure/ach/seven_curses_seal_ach", "七兆之影", "使用七兆印石。");
		addAdvancement("stone_adventure/quest/trail_compass", "寻迹罗盘", "用它找回旧日的路");
		addAdvancement("stone_adventure/quest/ominous_bottle", "不祥之瓶", "不祥的气息在瓶中翻涌");
		addAdvancement("stone_adventure/ach/baguette_ach", "法棍爱好者", "吃下100个石头面包");
		addAdvancement("stone_adventure/ach/ultimate_sword", "究极石中剑", "获得终极压缩石剑");
		//endregion
		add("container.stoneadventure.stone_smithing_table", "锻造");
		//endregion
	}

	//region 工具方法
	public void addBlocks(List<DeferredBlock<Block>> blocks, String name) {
		int index = 0;

		for (int size = blocks.size(); index < size; index++) {
			add((Block)blocks.get(index).get(), GRADE[index] + name);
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
			add(item.get(index).asItem(), GRADE[index] + name);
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
		addSubtitle(entityId + ".hurt", entityName + "：受伤");
		addSubtitle(entityId + ".death", entityName + "：死亡");
		addSubtitle(entityId + ".step", entityName + "：徘徊");
	}
	//endregion
}
