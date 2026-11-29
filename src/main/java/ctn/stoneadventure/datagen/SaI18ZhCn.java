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

public class SaI18ZhCn extends LanguageProvider {
   public static final String[] GRADE = new String[]{"一级压缩", "二级压缩", "三级压缩", "四级压缩", "五级压缩"};

   public SaI18ZhCn(PackOutput output) {
      super(output, "stoneadventure", "zh_cn");
   }

   protected void addTranslations() {
      this.getModName("stoneadventure", "磐石之旅");
      this.add("stoneadventure.stone_tide.begin", "§c§l石潮爆发！大量石头生物正在涌来！");
      this.add("stoneadventure.stone_tide.end", "§a石潮平息了...");
      this.add("stoneadventure.stone_tide.unlocked", "§c§l时空的裂隙已然形成，石潮将有概率在晚上出现");
      this.add("stoneadventure.stone_tide.sleep_blocked", "石潮期间无法入睡");
      this.add("stoneadventure.petrified_husk.level_too_low", "尔灵澄净，未蒙垂听");
      this.add("stoneadventure.petrified_husk.awaken", "石化遗骸苏醒了");
      this.add("stoneadventure.pale_martyr.phase2", "白衣的殉道者撕开了自己的躯壳");
      this.add("stoneadventure.pale_martyr.binding_hud", "遗骸共鸣 · 白衣的殉道者");
      this.add("stoneadventure.pale_martyr.binding_hint", "再次右键石化遗骸，召唤殉道者");
      this.add("stoneadventure.pale_martyr.binding_hint_low", "达到 55 级后再次右键石化遗骸");
      this.add("stoneadventure.pale_martyr.binding_started", "石化遗骸已与你共鸣，再次右键即可召唤");
      this.add("stoneadventure.pale_martyr.seal_claimed", "七兆印石已认你为主");
      this.add("stoneadventure.trail_compass.cooldown", "寻迹罗盘尚未冷却");
      this.add("stoneadventure.trail_compass.not_found", "寻迹罗盘没有发现附近的目标");
      this.add("stoneadventure.trail_compass.found", "寻迹罗盘指向：%s, %s, %s（距离 %s 格）");
      this.add("stoneadventure.trail_compass.not_found_target", "附近没有发现%s");
      this.add("stoneadventure.trail_compass.found_target", "%s：%s, %s, %s（距离 %s 格）");
      this.add("container.stoneadventure.trail_compass", "寻迹罗盘");
      this.add("stoneadventure.trail_compass.target.barren_stone_fields", "磐石荒地");
      this.add("stoneadventure.trail_compass.target.stone_hoodoo_fields", "石柱荒原");
      this.add("stoneadventure.trail_compass.target.ancient_stone_altar", "古石祭坛");
      this.add("stoneadventure.trail_compass.target.snatcher_camp", "掠宝者营地");
      this.add("stoneadventure.trail_compass.target.stone_battle_tower", "石之战塔");
      this.add("stoneadventure.trail_compass.target.stone_sacrifice_land", "石祭之地");
      this.add("stoneadventure.trail_compass.target.sunken_stone_altar", "沉没古石祭坛");
      this.add("stoneadventure.septem.already", "七兆封印已经在你身上");
      this.add("stoneadventure.septem.bound_title", "七兆封印已解开");
      this.add("stoneadventure.septem.bound_body", "七道诅咒与七道祝福同时降临。");
      this.add("stoneadventure.septem.curse1_blocked", "你再也无法入睡");
      this.add("stoneadventure.septem.curse2_blocked", "村民与行商拒绝与你交易");
      this.add("stoneadventure.septem.unc_5_done", "低光失明之咒已解除");
      this.add("stoneadventure.septem.cmd.curse_done", "已解除第 %s 条七咒");
      this.add("stoneadventure.septem.cmd.bless_done", "已解除第 %s 条七福");
      this.addSubtitle("sacrificial_blood_infusion", "血祭瓶注入");
      this.addSubtitle("poured_into_the_bottle", "血注入瓶中");
      this.add("stoneadventure.ersatz_blood_vial.chaos", "你感到了「混沌」");
      this.add("stoneadventure.blood_bottle.bad_taste", "不好喝");
      this.add("effect.stoneadventure.petrification", "石化");
      this.add("container.stoneadventure.stone_crafting_table", "合成");
      this.add((Block)SaBlocks.OIL_BLOCK.get(), "石油");
      this.add((Item)SaItems.OIL_BUCKET.get(), "石油桶");
      this.add("fluid_type.stoneadventure.oil", "石油");
      this.add("fluid.stoneadventure.oil", "石油");
      this.add((Block)SaBlocks.MIMIC_STONE_FLOWER.get(), "拟态石华");
      this.add((Block)SaBlocks.STONE_SMITHING_TABLE.get(), "石头锻造台");
      this.add((Block)SaBlocks.STONE_ESSENCE_ORE.get(), "石髓矿石");
      this.add((Block)SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(), "深层石髓矿石");
      this.add((Item)SaItems.STONE_SUMMONER.get(), "血祭石柱");
      this.add((Item)SaItems.STONE_SUMMONER_ACTIVATED.get(), "激活的血祭石柱");
      this.add((Block)SaBlocks.STONE_CRAFTING_TABLE.get(), "石头工作台");
      this.add((Block)SaBlocks.PETRIFIED_HUSK.get(), "石化遗骸");
      this.add((Block)SaBlocks.PETRIFIED_OAK_LOG.get(), "石化橡木原木");
      this.add((Block)SaBlocks.PETRIFIED_OAK_LEAVES.get(), "石化橡木树叶");
      this.add((Block)SaBlocks.PETRIFIED_SPRUCE_LOG.get(), "石化云杉原木");
      this.add((Block)SaBlocks.PETRIFIED_BIRCH_LOG.get(), "石化白桦原木");
      this.add((Block)SaBlocks.PETRIFIED_JUNGLE_LOG.get(), "石化丛林原木");
      this.add((Block)SaBlocks.PETRIFIED_ACACIA_LOG.get(), "石化金合欢原木");
      this.add((Block)SaBlocks.PETRIFIED_DARK_OAK_LOG.get(), "石化深色橡木原木");
      this.add((Block)SaBlocks.PETRIFIED_MANGROVE_LOG.get(), "石化红树原木");
      this.add((Block)SaBlocks.PETRIFIED_CHERRY_LOG.get(), "石化樱花原木");
      this.add((Block)SaBlocks.PETRIFIED_SPRUCE_LEAVES.get(), "石化云杉树叶");
      this.add((Block)SaBlocks.PETRIFIED_BIRCH_LEAVES.get(), "石化白桦树叶");
      this.add((Block)SaBlocks.PETRIFIED_JUNGLE_LEAVES.get(), "石化丛林树叶");
      this.add((Block)SaBlocks.PETRIFIED_ACACIA_LEAVES.get(), "石化金合欢树叶");
      this.add((Block)SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get(), "石化深色橡木树叶");
      this.add((Block)SaBlocks.PETRIFIED_MANGROVE_LEAVES.get(), "石化红树树叶");
      this.add((Block)SaBlocks.PETRIFIED_CHERRY_LEAVES.get(), "石化樱花树叶");
      this.add(SaCreativeModeTabs.STONE_ADVENTURE, "磐石之旅");
      this.add(SaCreativeModeTabs.STONE_ADVENTURE_BLOCKS, "磐石之旅-方块");
      this.add(SaCreativeModeTabs.STONE_ADVENTURE_SPAWN_EGGS, "磐石之旅-刷怪蛋");
      this.add(SaCreativeModeTabs.PETRIFIED_BLOCK, "磐石之旅-石化方块");
      this.add((Item)SaItems.STONE_HEART.get(), "石心");
      this.add((Item)SaItems.ABYSS_STONE_STAR.get(), "深渊石之星");
      this.add((Item)SaItems.NETHER_STONE_STAR.get(), "熔火石之星");
      this.add((Item)SaItems.END_STONE_STAR.get(), "终末石之星");
      this.add((Item)SaItems.BUDDING_STONE.get(), "新生之石");
      this.add((Item)SaItems.SACRIFICIAL_BLADE.get(), "献祭短刀");
      this.add((Item)SaItems.VEILED_STONE.get(), "藏生之石");
      this.add((Item)SaItems.WITHERED_STONE.get(), "葬生之石");
      this.add((Item)SaItems.BURSTING_CORE.get(), "迸裂石核");
      this.add((Item)SaItems.HEAD_DEBRIS.get(), "头颅残骸");
      this.add((Item)SaItems.LAVATIC_REMAINS.get(), "熔岩余骸");
      this.add((Item)SaItems.OILY_WITHERED_REMAINS.get(), "富油的槁骸化石");
      this.add((Item)SaItems.WITHERED_REMAINS.get(), "槁骸化石");
      this.add((Item)SaItems.HEAD_SHARD.get(), "头颅残片");
      this.add((Item)SaItems.STONE_TEAR.get(), "石化之泪");
      this.add((Item)SaItems.RAW_STONE_ESSENCE.get(), "原石髓");
      this.add((Item)SaItems.BLOOD_OFFERING_VIAL.get(), "血祭之瓶");
      this.add((Item)SaItems.STONE_ESSENCE.get(), "石髓");
      this.add((Item)SaItems.BLOOD_BOTTLE.get(), "血瓶");
      this.add((Item)SaItems.ERSATZ_BLOOD_VIAL.get(), "赝血祭瓶");
      this.add((Item)SaItems.STONE_ESSENCE_CRYSTAL.get(), "晶石髓");
      this.add((Item)SaItems.TRAIL_COMPASS.get(), "寻迹罗盘");
      this.add((Item)SaItems.SEPTEM_SEAL_STONE.get(), "七兆印石");
      this.add("item.stoneadventure.septem_seal_stone.desc", "七道诅咒与七道祝福被封印在这块石中。");
      this.add("item.stoneadventure.septem_seal_stone.desc2", "真正的力量尚未苏醒。");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD.get(), "镶髓石珠");
      this.add((Item)SaItems.EXPANSION_SLAB.get(), "扩容石板");
      this.add((Item)SaItems.SOLIDIFIED_SLAB.get(), "固化石板");
      this.add((Item)SaItems.ADVANCED_EXPANSION_SLAB.get(), "高级扩容石板");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get(), "镶髓石珠·§a再生§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get(), "镶髓石珠·§c战意§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get(), "镶髓石珠·§9夜视§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST.get(), "镶髓石珠·§a生机§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_STUN.get(), "镶髓石珠·§8震击§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_RESISTANCE.get(), "镶髓石珠·§7抗性§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get(), "镶髓石珠·§b净化§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get(), "镶髓石珠·§5失明§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_WITHER.get(), "镶髓石珠·§0凋零§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_COMBO.get(), "镶髓石珠·§6连峰§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BLEEDING.get(), "镶髓石珠·§c失血§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE.get(), "镶髓石珠·§e积爆§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_BULWARK.get(), "镶髓石珠·§7坚壁§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE.get(), "镶髓石珠·§c抗火§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_SPEED.get(), "镶髓石珠·§b迅捷§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_KEEN.get(), "镶髓石珠·§d锐利§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_EXECUTE.get(), "镶髓石珠·§4处决§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_SUNDER.get(), "镶髓石珠·§4破甲§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_DAZE.get(), "镶髓石珠·§8致盲§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_COAGULATE_ARMOR.get(), "镶髓石珠·§7凝甲§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_CONCUSS.get(), "镶髓石珠·§8昏眩§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_DASH.get(), "镶髓石珠·§b迅突§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_RETURN_BLADE.get(), "镶髓石珠·§b回锋§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_SONIC.get(), "镶髓石珠·§3尖啸§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_VEIL.get(), "镶髓石珠·§3幽暗§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_UNPETRIFIED.get(), "镶髓石珠·§7不石§r");
      this.add((Item)SaItems.INLAID_ESSENCE_BEAD_PETRIFICATION.get(), "镶髓石珠·§8石化§r");
      this.add((Item)SaItems.TOTEM_OF_PETRIFICATION_WARD.get(), "不石图腾");
      this.add("item.stoneadventure.totem_of_petrification_ward.desc", "§r§7右键使用：获得 10 分钟不石护盾并清除石化§r");
      this.add("item.stoneadventure.totem_of_petrification_ward.desc2", "§r§8不石护盾可完全免疫石化，消耗 100 点耐久§r");
      this.add("item.stoneadventure.totem_of_petrification_ward.activated", "不石护盾已生效");
      this.add("effect.stoneadventure.totem_ward", "不石护盾");
      this.add("hud.stoneadventure.petrified", "你已完全石化");
      this.add("commands.stoneadventure.petrify.set", "已将 %s 个目标的石化值设为 %s%%");
      this.add("stoneadventure.sonic.not_ready", "尖啸蓄能不足");
      this.add("stoneadventure.dash.not_ready", "迅突蓄能不足");
      this.add((Block)SaBlocks.STONE_TOTEM_DOLL.get(), "石之图腾模型");
      this.add("item.minecraft.potion.effect.blindness", "失明药水");
      this.add("item.minecraft.potion.effect.longer_blindness", "失明药水");
      this.add("item.minecraft.splash_potion.effect.blindness", "喷溅型失明药水");
      this.add("item.minecraft.splash_potion.effect.longer_blindness", "喷溅型失明药水");
      this.add("item.minecraft.lingering_potion.effect.blindness", "滞留型失明药水");
      this.add("item.minecraft.lingering_potion.effect.longer_blindness", "滞留型失明药水");
      this.add("item.minecraft.tipped_arrow.effect.blindness", "失明之箭");
      this.add("item.minecraft.tipped_arrow.effect.longer_blindness", "失明之箭");
      this.add("item.minecraft.potion.effect.growth", "萌芽药水");
      this.add("item.minecraft.splash_potion.effect.growth", "喷溅型萌芽药水");
      this.add("item.minecraft.lingering_potion.effect.growth", "滞留型萌芽药水");
      this.add("item.minecraft.tipped_arrow.effect.growth", "萌芽之箭");
      this.add("item.stoneadventure.potion_of_growth", "萌芽药水");
      this.add("item.stoneadventure.potion_of_growth.effect.growth", "萌芽药水");
      this.add("item.minecraft.potion.effect.corruption", "腐蚀药水");
      this.add("item.minecraft.splash_potion.effect.corruption", "喷溅型腐蚀药水");
      this.add("item.minecraft.lingering_potion.effect.corruption", "滞留型腐蚀药水");
      this.add("item.minecraft.tipped_arrow.effect.corruption", "腐蚀之箭");
      this.add(SaEntityTypes.STONE_GUARD.get(), "石头守卫");
      this.add(SaEntityTypes.MOSSY_STONE_GUARD.get(), "苔石守卫");
      this.add(SaEntityTypes.MOLTEN_STONE_GUARD.get(), "熔铸石头守卫");
      this.add(SaEntityTypes.SANDSTONE_GUARD.get(), "砂岩守卫");
      this.add(SaEntityTypes.DEEPSLATE_STONE_GUARD.get(), "深板岩守卫");
      this.add(SaEntityTypes.ELDER_STONE_GUARD.get(), "远古石头守卫");
      this.add(SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(), "熔铸远古石头守卫");
      this.add(SaEntityTypes.STONE_SHOOTER.get(), "石头射手");
      this.add(SaEntityTypes.MOSSY_STONE_SHOOTER.get(), "苔石射手");
      this.add(SaEntityTypes.SANDSTONE_SHOOTER.get(), "砂岩射手");
      this.add(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(), "深板岩射手");
      this.add(SaEntityTypes.MOLTEN_STONE_SHOOTER.get(), "熔铸石头射手");
      this.add(SaEntityTypes.STONE_PUPPET.get(), "石头傀儡");
      this.add(SaEntityTypes.MOLTEN_STONE_PUPPET.get(), "熔铸石头傀儡");
      this.add(SaEntityTypes.ANCIENT_STONE_TOTEM.get(), "石之图腾");
      this.add(SaEntityTypes.STONE_BLOCK.get(), "石块");
      this.add(SaEntityTypes.SCULK_STATUE.get(), "幽匿石像");
      this.add(SaEntityTypes.STONE_VAGABOND.get(), "石头浪人");
      this.add(SaEntityTypes.WANDERING_COLLECTOR.get(), "流浪收藏家");
      this.add(SaEntityTypes.STONE_VENDOR.get(), "石头行商");
      this.add(SaEntityTypes.SNATCHER.get(), "掠宝者");
      this.add(SaEntityTypes.SPIRE_REMNANT.get(), "高塔余裔");
      this.add(SaEntityTypes.STONE_FISSURING_HUSK.get(), "迸裂石壳");
      this.add(SaEntityTypes.PALE_MARTYR.get(), "白衣的殉道者");
      this.add(SaEntityTypes.PALE_MARTYR_SHARD.get(), "殉道者碎片");
      this.add(SaEntityTypes.ABYSSAL_SENTINEL.get(), "深渊守卫");
      this.add(SaEntityTypes.ABYSS_WORM.get(), "深渊蠕虫");
      this.add(SaEntityTypes.ABYSS_EYE.get(), "深渊之眼");
      this.add((Item)SaItems.ABYSS_WORM_SPAWN_EGG.get(), "深渊蠕虫刷怪蛋");
      this.add((Item)SaItems.ABYSS_EYE_SPAWN_EGG.get(), "深渊之眼刷怪蛋");
      this.add((Item)SaItems.SPIRE_REMNANT_SPAWN_EGG.get(), "高塔余裔刷怪蛋");
      this.add((Item)SaItems.ABYSSAL_SENTINEL_SPAWN_EGG.get(), "深渊守卫刷怪蛋");
      this.add((Item)SaItems.STONE_GUARD_SPAWN_EGG.get(), "石头守卫刷怪蛋");
      this.add((Item)SaItems.SCULK_STATUE_SPAWN_EGG.get(), "幽匿石像刷怪蛋");
      this.add((Item)SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get(), "苔石守卫刷怪蛋");
      this.add((Item)SaItems.STONE_VENDOR_SPAWN_EGG.get(), "石头行商刷怪蛋");
      this.add((Item)SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get(), "流浪收藏家刷怪蛋");
      this.add((Item)SaItems.STONE_BLOCK_SPAWN_EGG.get(), "石块刷怪蛋");
      this.add((Item)SaItems.SNATCHER_SPAWN_EGG.get(), "掠宝者刷怪蛋");
      this.add((Item)SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get(), "熔铸石头守卫刷怪蛋");
      this.add((Item)SaItems.SANDSTONE_GUARD_SPAWN_EGG.get(), "砂岩守卫刷怪蛋");
      this.add((Item)SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get(), "深板岩守卫刷怪蛋");
      this.add((Item)SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get(), "远古石头守卫刷怪蛋");
      this.add((Item)SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get(), "熔铸远古石头守卫刷怪蛋");
      this.add((Item)SaItems.STONE_SHOOTER_SPAWN_EGG.get(), "石头射手刷怪蛋");
      this.add((Item)SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get(), "苔石射手刷怪蛋");
      this.add((Item)SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get(), "砂岩射手刷怪蛋");
      this.add((Item)SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get(), "深板岩射手刷怪蛋");
      this.add((Item)SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get(), "熔铸石头射手刷怪蛋");
      this.add((Item)SaItems.STONE_PUPPET_SPAWN_EGG.get(), "石头傀儡刷怪蛋");
      this.add((Item)SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get(), "熔铸石头傀儡刷怪蛋");
      this.add((Item)SaItems.STONE_VAGABOND_SPAWN_EGG.get(), "石头浪人刷怪蛋");
      this.add((Item)SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get(), "石之图腾刷怪蛋");
      this.add((Item)SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get(), "迸裂石壳刷怪蛋");
      this.add((Item)SaItems.PALE_MARTYR_SPAWN_EGG.get(), "白衣的殉道者刷怪蛋");
      this.addEntitySubtitles("stone_guard", "石头守卫");
      this.addEntitySubtitles("mossy_stone_guard", "苔石守卫");
      this.addSubtitle("stone_transform", "石头守卫转化");
      this.addSubtitle("stone_transform2", "石头射手转化");
      this.addEntitySubtitles("molten_stone_guard", "熔铸石头守卫");
      this.addEntitySubtitles("deepslate_stone_guard", "深板岩守卫");
      this.addEntitySubtitles("molten_elder_stone_guard", "熔铸远古石头守卫");
      this.addEntitySubtitles("stone_shooter", "石头射手");
      this.addEntitySubtitles("mossy_stone_shooter", "苔石射手");
      this.addEntitySubtitles("deepslate_stone_shooter", "深板岩射手");
      this.addEntitySubtitles("sandstone_shooter", "砂岩射手");
      this.addEntitySubtitles("molten_stone_shooter", "熔铸石头射手");
      this.addEntitySubtitles("pale_martyr", "白衣的殉道者");
      this.addEntitySubtitles("pale_martyr_shard", "殉道者碎片");
      this.add("container.stoneadventure.stone_smithing_table", "锻造");
   }

   public void addBlocks(List<DeferredBlock<Block>> blocks, String name) {
      int i = 0;

      for (int blocksSize = blocks.size(); i < blocksSize; i++) {
         this.add((Block)blocks.get(i).get(), GRADE[i] + name);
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
         this.add(item.get(i).asItem(), GRADE[i] + name);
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
      this.addSubtitle(entityId + ".hurt", entityName + "：受伤");
      this.addSubtitle(entityId + ".death", entityName + "：死亡");
      this.addSubtitle(entityId + ".step", entityName + "：徘徊");
   }
}
