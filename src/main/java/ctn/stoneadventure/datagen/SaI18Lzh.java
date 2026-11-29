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

/** 文言（繁体古汉语）语言文件数据生成器。 */
public class SaI18Lzh extends LanguageProvider {
	public static final String[] GRADE = new String[]{"壹等壓縮", "貳等壓縮", "叄等壓縮", "肆等壓縮", "伍等壓縮"};

	public SaI18Lzh(PackOutput output) {
		super(output, SA_ID, "lzh");
	}

	@Override
	protected void addTranslations() {
		//region 提示文本
		getModName(SA_ID, "磐石之旅");
		addSubtitle("sacrificial_blood_infusion", "血祭瓶注入");
		addSubtitle("poured_into_the_bottle", "血注於瓶");
		add("stoneadventure.ersatz_blood_vial.chaos", "汝感「混沌」");
		add("stoneadventure.blood_bottle.bad_taste", "味不佳");
		add("effect.stoneadventure.petrification", "石化");
		add("container.stoneadventure.stone_crafting_table", "製作");
		//endregion

		//region 方块与物品
		add(SaBlocks.OIL_BLOCK.get(), "石油");
		add(SaItems.OIL_BUCKET.get(), "石油桶");
		add("fluid_type.stoneadventure.oil", "石油");
		add(SaBlocks.MIMIC_STONE_FLOWER.get(), "擬態石華");
		add(SaBlocks.STONE_SMITHING_TABLE.get(), "石鍛冶臺");
		add(SaBlocks.STONE_ESSENCE_ORE.get(), "石髓礦");
		add(SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(), "深板岩石髓礦");
		add(SaItems.STONE_SUMMONER.get(), "血祭石柱");
		add(SaItems.STONE_SUMMONER_ACTIVATED.get(), "既激活之血祭石柱");
		add(SaBlocks.STONE_CRAFTING_TABLE.get(), "石作臺");
		add(SaBlocks.PETRIFIED_OAK_LOG.get(), "石化櫟木");
		add(SaBlocks.PETRIFIED_OAK_LEAVES.get(), "石化櫟葉");
		add(SaBlocks.PETRIFIED_SPRUCE_LOG.get(), "石化樅木");
		add(SaBlocks.PETRIFIED_BIRCH_LOG.get(), "石化樺木");
		add(SaBlocks.PETRIFIED_JUNGLE_LOG.get(), "石化叢林木");
		add(SaBlocks.PETRIFIED_ACACIA_LOG.get(), "石化金合歡木");
		add(SaBlocks.PETRIFIED_DARK_OAK_LOG.get(), "石化黑櫟木");
		add(SaBlocks.PETRIFIED_MANGROVE_LOG.get(), "石化紅樹木");
		add(SaBlocks.PETRIFIED_CHERRY_LOG.get(), "石化櫻木");
		add(SaBlocks.PETRIFIED_SPRUCE_LEAVES.get(), "石化樅葉");
		add(SaBlocks.PETRIFIED_BIRCH_LEAVES.get(), "石化樺葉");
		add(SaBlocks.PETRIFIED_JUNGLE_LEAVES.get(), "石化叢林葉");
		add(SaBlocks.PETRIFIED_ACACIA_LEAVES.get(), "石化金合歡葉");
		add(SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get(), "石化黑櫟葉");
		add(SaBlocks.PETRIFIED_MANGROVE_LEAVES.get(), "石化紅樹葉");
		add(SaBlocks.PETRIFIED_CHERRY_LEAVES.get(), "石化櫻葉");
		add(SaCreativeModeTabs.STONE_ADVENTURE, "磐石之旅");
		add(SaCreativeModeTabs.PETRIFIED_BLOCK, "磐石之旅-石化方塊");
		add(SaItems.STONE_HEART.get(), "石心");
		add(SaItems.ABYSS_STONE_STAR.get(), "淵石之星");
		add(SaItems.NETHER_STONE_STAR.get(), "炎界石之星");
		add(SaItems.END_STONE_STAR.get(), "終界石之星");
		add(SaItems.BUDDING_STONE.get(), "初萌之石");
		add(SaItems.SACRIFICIAL_BLADE.get(), "祭獻短刃");
		add(SaItems.VEILED_STONE.get(), "藏生石");
		add(SaItems.WITHERED_STONE.get(), "葬生石");
		add(SaItems.BURSTING_CORE.get(), "迸裂石核");
		add(SaItems.HEAD_DEBRIS.get(), "首骸");
		add(SaItems.LAVATIC_REMAINS.get(), "熔巖餘骸");
		add(SaItems.OILY_WITHERED_REMAINS.get(), "富油枯骸化石");
		add(SaItems.WITHERED_REMAINS.get(), "枯骸化石");
		add(SaItems.HEAD_SHARD.get(), "首骸片");
		add(SaItems.STONE_TEAR.get(), "石化之淚");
		add(SaItems.RAW_STONE_ESSENCE.get(), "原石髓");
		add(SaItems.BLOOD_OFFERING_VIAL.get(), "血祭瓶");
		add(SaItems.STONE_ESSENCE.get(), "石髓");
		add(SaItems.BLOOD_BOTTLE.get(), "血瓶");
		add(SaItems.ERSATZ_BLOOD_VIAL.get(), "贋血祭瓶");
		add(SaItems.STONE_ESSENCE_CRYSTAL.get(), "晶石髓");
		add(SaItems.INLAID_ESSENCE_BEAD.get(), "鑲髓石珠");
		add(SaItems.EXPANSION_SLAB.get(), "擴容石板");
		add(SaItems.SOLIDIFIED_SLAB.get(), "固化石板");
		add(SaItems.ADVANCED_EXPANSION_SLAB.get(), "精擴石板");
		add(SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get(), "鑲髓石珠·§a再生§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get(), "鑲髓石珠·§c戰意§r");
		add(SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get(), "鑲髓石珠·§9夜視§r");
		add(SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST.get(), "鑲髓石珠·§a生機§r");
		add(SaItems.INLAID_ESSENCE_BEAD_STUN.get(), "鑲髓石珠·§8震懾§r");
		add(SaItems.INLAID_ESSENCE_BEAD_RESISTANCE.get(), "鑲髓石珠·§7禦性§r");
		add(SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get(), "鑲髓石珠·§b滌淨§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get(), "鑲髓石珠·§5失明§r");
		add(SaItems.INLAID_ESSENCE_BEAD_WITHER.get(), "鑲髓石珠·§0凋零§r");
		add(SaItems.INLAID_ESSENCE_BEAD_COMBO.get(), "鑲髓石珠·§6連峰§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BLEEDING.get(), "鑲髓石珠·§c失血§r");
		add(SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE.get(), "鑲髓石珠·§e蓄爆§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BULWARK.get(), "鑲髓石珠·§7堅壁§r");
		add(SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE.get(), "鑲髓石珠·§c御火§r");
		add(SaItems.INLAID_ESSENCE_BEAD_SPEED.get(), "鑲髓石珠·§b輕捷§r");
		add(SaItems.INLAID_ESSENCE_BEAD_KEEN.get(), "鑲髓石珠·§d鋭利§r");
		add(SaItems.INLAID_ESSENCE_BEAD_EXECUTE.get(), "鑲髓石珠·§4誅殺§r");
		add(SaItems.INLAID_ESSENCE_BEAD_SUNDER.get(), "鑲髓石珠·§4破甲§r");
		add(SaItems.INLAID_ESSENCE_BEAD_DAZE.get(), "鑲髓石珠·§8眩瞀§r");
		add(SaBlocks.STONE_TOTEM_DOLL.get(), "石圖騰模型");
		//endregion

		//region 药水
		add("item.minecraft.potion.effect.blindness", "失明藥水");
		add("item.minecraft.potion.effect.longer_blindness", "失明藥水");
		add("item.minecraft.splash_potion.effect.blindness", "飛濺失明藥水");
		add("item.minecraft.splash_potion.effect.longer_blindness", "飛濺失明藥水");
		add("item.minecraft.lingering_potion.effect.blindness", "滯留失明藥水");
		add("item.minecraft.lingering_potion.effect.longer_blindness", "滯留失明藥水");
		add("item.minecraft.tipped_arrow.effect.blindness", "失明之矢");
		add("item.minecraft.tipped_arrow.effect.longer_blindness", "失明之矢");
		add("item.minecraft.potion.effect.growth", "萌芽藥水");
		add("item.minecraft.splash_potion.effect.growth", "飛濺萌芽藥水");
		add("item.minecraft.lingering_potion.effect.growth", "滯留萌芽藥水");
		add("item.minecraft.tipped_arrow.effect.growth", "萌芽之矢");
		add("item.minecraft.potion.effect.corruption", "腐蝕藥水");
		add("item.minecraft.splash_potion.effect.corruption", "飛濺腐蝕藥水");
		add("item.minecraft.lingering_potion.effect.corruption", "滯留腐蝕藥水");
		add("item.minecraft.tipped_arrow.effect.corruption", "腐蝕之矢");
		//endregion

		//region 实体
		add(SaEntityTypes.STONE_GUARD.get(), "石衛士");
		add(SaEntityTypes.MOSSY_STONE_GUARD.get(), "苔石衛士");
		add(SaEntityTypes.MOLTEN_STONE_GUARD.get(), "熔鑄石衛士");
		add(SaEntityTypes.SANDSTONE_GUARD.get(), "砂岩衛士");
		add(SaEntityTypes.DEEPSLATE_STONE_GUARD.get(), "深板岩衛士");
		add(SaEntityTypes.ELDER_STONE_GUARD.get(), "遠古石衛士");
		add(SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(), "熔鑄遠古石衛士");
		add(SaEntityTypes.STONE_SHOOTER.get(), "石射手");
		add(SaEntityTypes.MOSSY_STONE_SHOOTER.get(), "苔石射手");
		add(SaEntityTypes.SANDSTONE_SHOOTER.get(), "砂岩射手");
		add(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(), "深板岩射手");
		add(SaEntityTypes.MOLTEN_STONE_SHOOTER.get(), "熔鑄石射手");
		add(SaEntityTypes.STONE_PUPPET.get(), "石傀儡");
		add(SaEntityTypes.MOLTEN_STONE_PUPPET.get(), "熔鑄石傀儡");
		add(SaEntityTypes.ANCIENT_STONE_TOTEM.get(), "石圖騰");
		add(SaEntityTypes.STONE_BLOCK.get(), "石塊");
		add(SaEntityTypes.SCULK_STATUE.get(), "幽匿石像");
		add(SaEntityTypes.STONE_VAGABOND.get(), "石浪人");
		add(SaEntityTypes.WANDERING_COLLECTOR.get(), "遊方藏家");
		add(SaEntityTypes.STONE_VENDOR.get(), "石賈");
		add(SaEntityTypes.SNATCHER.get(), "掠寶者");
		add(SaEntityTypes.SPIRE_REMNANT.get(), "高塔遺裔");
		add(SaEntityTypes.STONE_FISSURING_HUSK.get(), "迸裂石殼");
		add(SaEntityTypes.ABYSSAL_SENTINEL.get(), "淵衛士");
		add(SaEntityTypes.ABYSS_WORM.get(), "淵蠕");
		add(SaEntityTypes.ABYSS_EYE.get(), "淵眼");
		//endregion

		//region 刷怪蛋
		add(SaItems.ABYSS_WORM_SPAWN_EGG.get(), "淵蠕之卵");
		add(SaItems.ABYSS_EYE_SPAWN_EGG.get(), "淵眼之卵");
		add(SaItems.SPIRE_REMNANT_SPAWN_EGG.get(), "高塔遺裔之卵");
		add(SaItems.ABYSSAL_SENTINEL_SPAWN_EGG.get(), "淵衛士之卵");
		add(SaItems.STONE_GUARD_SPAWN_EGG.get(), "石衛士之卵");
		add(SaItems.SCULK_STATUE_SPAWN_EGG.get(), "幽匿石像之卵");
		add(SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get(), "苔石衛士之卵");
		add(SaItems.STONE_VENDOR_SPAWN_EGG.get(), "石賈之卵");
		add(SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get(), "遊方藏家之卵");
		add(SaItems.STONE_BLOCK_SPAWN_EGG.get(), "石塊之卵");
		add(SaItems.SNATCHER_SPAWN_EGG.get(), "掠寶者之卵");
		add(SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get(), "熔鑄石衛士之卵");
		add(SaItems.SANDSTONE_GUARD_SPAWN_EGG.get(), "砂岩衛士之卵");
		add(SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get(), "深板岩衛士之卵");
		add(SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get(), "遠古石衛士之卵");
		add(SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get(), "熔鑄遠古石衛士之卵");
		add(SaItems.STONE_SHOOTER_SPAWN_EGG.get(), "石射手之卵");
		add(SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get(), "苔石射手之卵");
		add(SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get(), "砂岩射手之卵");
		add(SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get(), "深板岩射手之卵");
		add(SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get(), "熔鑄石射手之卵");
		add(SaItems.STONE_PUPPET_SPAWN_EGG.get(), "石傀儡之卵");
		add(SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get(), "熔鑄石傀儡之卵");
		add(SaItems.STONE_VAGABOND_SPAWN_EGG.get(), "石浪人之卵");
		add(SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get(), "石圖騰之卵");
		add(SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get(), "迸裂石殼之卵");
		add(SaItems.PALE_MARTYR_SPAWN_EGG.get(), "白衣殉道者之卵");
		//endregion

		//region 音效字幕
		addEntitySubtitles("stone_guard", "石衛士");
		addEntitySubtitles("mossy_stone_guard", "苔石衛士");
		addSubtitle("stone_transform", "石衛士轉化");
		addSubtitle("stone_transform2", "石射手轉化");
		addEntitySubtitles("molten_stone_guard", "熔鑄石衛士");
		addEntitySubtitles("deepslate_stone_guard", "深板岩衛士");
		addEntitySubtitles("molten_elder_stone_guard", "熔鑄遠古石衛士");
		addEntitySubtitles("stone_shooter", "石射手");
		addEntitySubtitles("mossy_stone_shooter", "苔石射手");
		addEntitySubtitles("deepslate_stone_shooter", "深板岩射手");
		addEntitySubtitles("sandstone_shooter", "砂岩射手");
		addEntitySubtitles("molten_stone_shooter", "熔鑄石射手");
		add("container.stoneadventure.stone_smithing_table", "鍛冶");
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
		addSubtitle(entityId + ".hurt", entityName + "：受創");
		addSubtitle(entityId + ".death", entityName + "：殞命");
		addSubtitle(entityId + ".step", entityName + "：躑躅");
	}
	//endregion
}
