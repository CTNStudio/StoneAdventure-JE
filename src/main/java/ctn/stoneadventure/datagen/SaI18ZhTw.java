package ctn.stoneadventure.datagen;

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

/** 繁体中文（台湾）语言文件数据生成器。 */
public class SaI18ZhTw extends LanguageProvider {
	public static final String[] GRADE = new String[]{"一級壓縮", "二級壓縮", "三級壓縮", "四級壓縮", "五級壓縮"};

	public SaI18ZhTw(PackOutput output) {
		super(output, SA_ID, "zh_tw");
	}

	@Override
	protected void addTranslations() {
		//region 提示文本
		getModName(SA_ID, "磐石之旅");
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
		add(SaBlocks.MIMIC_STONE_FLOWER.get(), "擬態石華");
		add(SaBlocks.STONE_SMITHING_TABLE.get(), "石頭鍛造臺");
		add(SaBlocks.STONE_ESSENCE_ORE.get(), "石髓礦石");
		add(SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(), "深層石髓礦石");
		add(SaItems.STONE_SUMMONER.get(), "血祭石柱");
		add(SaItems.STONE_SUMMONER_ACTIVATED.get(), "激活的血祭石柱");
		add(SaBlocks.STONE_CRAFTING_TABLE.get(), "石頭工作台");
		add(SaBlocks.PETRIFIED_OAK_LOG.get(), "石化橡木原木");
		add(SaBlocks.PETRIFIED_OAK_LEAVES.get(), "石化橡木樹葉");
		add(SaBlocks.PETRIFIED_SPRUCE_LOG.get(), "石化雲杉原木");
		add(SaBlocks.PETRIFIED_BIRCH_LOG.get(), "石化白樺原木");
		add(SaBlocks.PETRIFIED_JUNGLE_LOG.get(), "石化叢林原木");
		add(SaBlocks.PETRIFIED_ACACIA_LOG.get(), "石化金合歡原木");
		add(SaBlocks.PETRIFIED_DARK_OAK_LOG.get(), "石化深色橡木原木");
		add(SaBlocks.PETRIFIED_MANGROVE_LOG.get(), "石化紅樹原木");
		add(SaBlocks.PETRIFIED_CHERRY_LOG.get(), "石化櫻花原木");
		add(SaBlocks.PETRIFIED_SPRUCE_LEAVES.get(), "石化雲杉樹葉");
		add(SaBlocks.PETRIFIED_BIRCH_LEAVES.get(), "石化白樺樹葉");
		add(SaBlocks.PETRIFIED_JUNGLE_LEAVES.get(), "石化叢林樹葉");
		add(SaBlocks.PETRIFIED_ACACIA_LEAVES.get(), "石化金合歡樹葉");
		add(SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get(), "石化深色橡木樹葉");
		add(SaBlocks.PETRIFIED_MANGROVE_LEAVES.get(), "石化紅樹樹葉");
		add(SaBlocks.PETRIFIED_CHERRY_LEAVES.get(), "石化櫻花樹葉");
		add(SaCreativeModeTabs.STONE_ADVENTURE, "磐石之旅");
		add(SaCreativeModeTabs.PETRIFIED_BLOCK, "磐石之旅-石化方塊");
		add(SaItems.STONE_HEART.get(), "石心");
		add(SaItems.ABYSS_STONE_STAR.get(), "深淵石之星");
		add(SaItems.NETHER_STONE_STAR.get(), "熔火石之星");
		add(SaItems.END_STONE_STAR.get(), "終末石之星");
		add(SaItems.BUDDING_STONE.get(), "新生之石");
		add(SaItems.SACRIFICIAL_BLADE.get(), "獻祭短刀");
		add(SaItems.VEILED_STONE.get(), "藏生之石");
		add(SaItems.WITHERED_STONE.get(), "葬生之石");
		add(SaItems.BURSTING_CORE.get(), "迸裂石核");
		add(SaItems.HEAD_DEBRIS.get(), "頭顱殘骸");
		add(SaItems.LAVATIC_REMAINS.get(), "熔岩餘骸");
		add(SaItems.OILY_WITHERED_REMAINS.get(), "富油的槁骸化石");
		add(SaItems.WITHERED_REMAINS.get(), "槁骸化石");
		add(SaItems.HEAD_SHARD.get(), "頭顱殘片");
		add(SaItems.STONE_TEAR.get(), "石化之淚");
		add(SaItems.RAW_STONE_ESSENCE.get(), "原石髓");
		add(SaItems.BLOOD_OFFERING_VIAL.get(), "血祭之瓶");
		add(SaItems.STONE_ESSENCE.get(), "石髓");
		add(SaItems.BLOOD_BOTTLE.get(), "血瓶");
		add(SaItems.ERSATZ_BLOOD_VIAL.get(), "贋血祭瓶");
		add(SaItems.STONE_ESSENCE_CRYSTAL.get(), "晶石髓");
		add(SaItems.INLAID_ESSENCE_BEAD.get(), "鑲髓石珠");
		add(SaItems.EXPANSION_SLAB.get(), "擴容石板");
		add(SaItems.SOLIDIFIED_SLAB.get(), "固化石板");
		add(SaItems.ADVANCED_EXPANSION_SLAB.get(), "高級擴容石板");
		add(SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get(), "鑲髓石珠·§a再生§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get(), "鑲髓石珠·§c戰意§r");
		add(SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get(), "鑲髓石珠·§9夜視§r");
		add(SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST.get(), "鑲髓石珠·§a生機§r");
		add(SaItems.INLAID_ESSENCE_BEAD_STUN.get(), "鑲髓石珠·§8震擊§r");
		add(SaItems.INLAID_ESSENCE_BEAD_RESISTANCE.get(), "鑲髓石珠·§7抗性§r");
		add(SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get(), "鑲髓石珠·§b淨化§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get(), "鑲髓石珠·§5失明§r");
		add(SaItems.INLAID_ESSENCE_BEAD_WITHER.get(), "鑲髓石珠·§0凋零§r");
		add(SaItems.INLAID_ESSENCE_BEAD_COMBO.get(), "鑲髓石珠·§6連峰§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BLEEDING.get(), "鑲髓石珠·§c失血§r");
		add(SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE.get(), "鑲髓石珠·§e積爆§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BULWARK.get(), "鑲髓石珠·§7堅壁§r");
		add(SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE.get(), "鑲髓石珠·§c抗火§r");
		add(SaItems.INLAID_ESSENCE_BEAD_SPEED.get(), "鑲髓石珠·§b迅捷§r");
		add(SaItems.INLAID_ESSENCE_BEAD_KEEN.get(), "鑲髓石珠·§d銳利§r");
		add(SaItems.INLAID_ESSENCE_BEAD_EXECUTE.get(), "鑲髓石珠·§4處決§r");
		add(SaItems.INLAID_ESSENCE_BEAD_SUNDER.get(), "鑲髓石珠·§4破甲§r");
		add(SaItems.INLAID_ESSENCE_BEAD_DAZE.get(), "鑲髓石珠·§8致盲§r");
		add(SaBlocks.STONE_TOTEM_DOLL.get(), "石之圖騰模型");
		//endregion

		//region 药水
		add("item.minecraft.potion.effect.blindness", "失明藥水");
		add("item.minecraft.potion.effect.longer_blindness", "失明藥水");
		add("item.minecraft.splash_potion.effect.blindness", "噴濺型失明藥水");
		add("item.minecraft.splash_potion.effect.longer_blindness", "噴濺型失明藥水");
		add("item.minecraft.lingering_potion.effect.blindness", "滯留型失明藥水");
		add("item.minecraft.lingering_potion.effect.longer_blindness", "滯留型失明藥水");
		add("item.minecraft.tipped_arrow.effect.blindness", "失明之箭");
		add("item.minecraft.tipped_arrow.effect.longer_blindness", "失明之箭");
		add("item.minecraft.potion.effect.growth", "萌芽藥水");
		add("item.minecraft.splash_potion.effect.growth", "噴濺型萌芽藥水");
		add("item.minecraft.lingering_potion.effect.growth", "滯留型萌芽藥水");
		add("item.minecraft.tipped_arrow.effect.growth", "萌芽之箭");
		add("item.minecraft.potion.effect.corruption", "腐蝕藥水");
		add("item.minecraft.splash_potion.effect.corruption", "噴濺型腐蝕藥水");
		add("item.minecraft.lingering_potion.effect.corruption", "滯留型腐蝕藥水");
		add("item.minecraft.tipped_arrow.effect.corruption", "腐蝕之箭");
		//endregion

		//region 实体
		add(SaEntityTypes.STONE_GUARD.get(), "石頭守衛");
		add(SaEntityTypes.MOSSY_STONE_GUARD.get(), "苔石守衛");
		add(SaEntityTypes.MOLTEN_STONE_GUARD.get(), "熔鑄石頭守衛");
		add(SaEntityTypes.SANDSTONE_GUARD.get(), "砂岩守衛");
		add(SaEntityTypes.DEEPSLATE_STONE_GUARD.get(), "深板岩守衛");
		add(SaEntityTypes.ELDER_STONE_GUARD.get(), "遠古石頭守衛");
		add(SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(), "熔鑄遠古石頭守衛");
		add(SaEntityTypes.STONE_SHOOTER.get(), "石頭射手");
		add(SaEntityTypes.MOSSY_STONE_SHOOTER.get(), "苔石射手");
		add(SaEntityTypes.SANDSTONE_SHOOTER.get(), "砂岩射手");
		add(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(), "深板岩射手");
		add(SaEntityTypes.MOLTEN_STONE_SHOOTER.get(), "熔鑄石頭射手");
		add(SaEntityTypes.STONE_PUPPET.get(), "石頭傀儡");
		add(SaEntityTypes.MOLTEN_STONE_PUPPET.get(), "熔鑄石頭傀儡");
		add(SaEntityTypes.ANCIENT_STONE_TOTEM.get(), "石之圖騰");
		add(SaEntityTypes.STONE_BLOCK.get(), "石塊");
		add(SaEntityTypes.SCULK_STATUE.get(), "幽匿石像");
		add(SaEntityTypes.STONE_VAGABOND.get(), "石頭浪人");
		add(SaEntityTypes.WANDERING_COLLECTOR.get(), "流浪收藏家");
		add(SaEntityTypes.STONE_VENDOR.get(), "石頭行商");
		add(SaEntityTypes.SNATCHER.get(), "掠寶者");
		add(SaEntityTypes.SPIRE_REMNANT.get(), "高塔餘裔");
		add(SaEntityTypes.STONE_FISSURING_HUSK.get(), "迸裂石殼");
		add(SaEntityTypes.ABYSSAL_SENTINEL.get(), "深淵守衛");
		add(SaEntityTypes.ABYSS_WORM.get(), "深淵蠕蟲");
		add(SaEntityTypes.ABYSS_EYE.get(), "深淵之眼");
		//endregion

		//region 刷怪蛋
		add(SaItems.ABYSS_WORM_SPAWN_EGG.get(), "深淵蠕蟲刷怪蛋");
		add(SaItems.ABYSS_EYE_SPAWN_EGG.get(), "深淵之眼刷怪蛋");
		add(SaItems.SPIRE_REMNANT_SPAWN_EGG.get(), "高塔餘裔刷怪蛋");
		add(SaItems.ABYSSAL_SENTINEL_SPAWN_EGG.get(), "深淵守衛刷怪蛋");
		add(SaItems.STONE_GUARD_SPAWN_EGG.get(), "石頭守衛刷怪蛋");
		add(SaItems.SCULK_STATUE_SPAWN_EGG.get(), "幽匿石像刷怪蛋");
		add(SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get(), "苔石守衛刷怪蛋");
		add(SaItems.STONE_VENDOR_SPAWN_EGG.get(), "石頭行商刷怪蛋");
		add(SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get(), "流浪收藏家刷怪蛋");
		add(SaItems.STONE_BLOCK_SPAWN_EGG.get(), "石塊刷怪蛋");
		add(SaItems.SNATCHER_SPAWN_EGG.get(), "掠寶者刷怪蛋");
		add(SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get(), "熔鑄石頭守衛刷怪蛋");
		add(SaItems.SANDSTONE_GUARD_SPAWN_EGG.get(), "砂岩守衛刷怪蛋");
		add(SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get(), "深板岩守衛刷怪蛋");
		add(SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get(), "遠古石頭守衛刷怪蛋");
		add(SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get(), "熔鑄遠古石頭守衛刷怪蛋");
		add(SaItems.STONE_SHOOTER_SPAWN_EGG.get(), "石頭射手刷怪蛋");
		add(SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get(), "苔石射手刷怪蛋");
		add(SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get(), "砂岩射手刷怪蛋");
		add(SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get(), "深板岩射手刷怪蛋");
		add(SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get(), "熔鑄石頭射手刷怪蛋");
		add(SaItems.STONE_PUPPET_SPAWN_EGG.get(), "石頭傀儡刷怪蛋");
		add(SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get(), "熔鑄石頭傀儡刷怪蛋");
		add(SaItems.STONE_VAGABOND_SPAWN_EGG.get(), "石頭浪人刷怪蛋");
		add(SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get(), "石之圖騰刷怪蛋");
		add(SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get(), "迸裂石殼刷怪蛋");
		add(SaItems.PALE_MARTYR_SPAWN_EGG.get(), "白衣的殉道者刷怪蛋");
		//endregion

		//region 音效字幕
		addEntitySubtitles("stone_guard", "石頭守衛");
		addEntitySubtitles("mossy_stone_guard", "苔石守衛");
		addSubtitle("stone_transform", "石頭守衛轉化");
		addSubtitle("stone_transform2", "石頭射手轉化");
		addEntitySubtitles("molten_stone_guard", "熔鑄石頭守衛");
		addEntitySubtitles("deepslate_stone_guard", "深板岩守衛");
		addEntitySubtitles("molten_elder_stone_guard", "熔鑄遠古石頭守衛");
		addEntitySubtitles("stone_shooter", "石頭射手");
		addEntitySubtitles("mossy_stone_shooter", "苔石射手");
		addEntitySubtitles("deepslate_stone_shooter", "深板岩射手");
		addEntitySubtitles("sandstone_shooter", "砂岩射手");
		addEntitySubtitles("molten_stone_shooter", "熔鑄石頭射手");
		add("container.stoneadventure.stone_smithing_table", "鍛造");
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
		addSubtitle(entityId + ".hurt", entityName + "：受傷");
		addSubtitle(entityId + ".death", entityName + "：死亡");
		addSubtitle(entityId + ".step", entityName + "：徘徊");
	}
	//endregion
}
