package ctn.stoneadventure.init;

import ctn.stoneadventure.builder.FoodPropertiesBuilder;
import ctn.stoneadventure.common.item.BloodBottleItem;
import ctn.stoneadventure.common.item.BuddingStoneItem;
import ctn.stoneadventure.common.item.BurstingCoreItem;
import ctn.stoneadventure.common.item.ErsatzBloodVialItem;
import ctn.stoneadventure.common.item.PotionOfCorruptionItem;
import ctn.stoneadventure.common.item.SacrificialBladeItem;
import ctn.stoneadventure.common.item.SeptemSealStoneItem;
import ctn.stoneadventure.common.item.StoneEncyclopediaItem;
import ctn.stoneadventure.common.item.StoneHeartItem;
import ctn.stoneadventure.common.item.SpawnEgg.AbyssBeastSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.AbyssEyeSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.AbyssWormSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.AncientStoneTotemSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.DeepslateStoneGuardSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.DeepslateStoneShooterSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.ElderStoneGuardSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.MoltenElderStoneGuardSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.MoltenStoneGuardSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.MoltenStonePuppetSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.MoltenStoneShooterSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.MossyStoneGuardSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.MossyStoneShooterSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.PaleMartyrSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.SandstoneGuardSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.SandstoneShooterSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.SculkStatueSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.SnatcherSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.SpireRemnantSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.StoneBlockSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.StoneFissuringHuskSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.StoneGuardSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.StonePuppetSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.StoneShooterSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.StoneVagabondSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.StoneVendorSpawnEggItem;
import ctn.stoneadventure.common.item.SpawnEgg.WanderingCollectorSpawnEggItem;
import ctn.stoneadventure.common.item.TrailCompassItem;
import ctn.stoneadventure.datagen.worldgen.SaJukeboxSongs;
import ctn.stonecraft.init.ScTiers;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class SaItems {
	//region 方块物品

	public static final DeferredRegister.Items ITEM_REGISTER = DeferredRegister.createItems(SA_ID);
	public static final DeferredItem<BucketItem> OIL_BUCKET = ITEM_REGISTER.register(
		"oil_bucket", () -> new BucketItem(SaFluids.OIL.get(), new Properties().craftRemainder(Items.BUCKET).stacksTo(1))
	);
	public static final DeferredItem<BlockItem> STONE_SMITHING_TABLE = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.STONE_SMITHING_TABLE);
	public static final DeferredItem<BlockItem> STONE_TOTEM_DOLL = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.STONE_TOTEM_DOLL);
	public static final DeferredItem<BlockItem> STONE_ESSENCE_ORE = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.STONE_ESSENCE_ORE);
	public static final DeferredItem<BlockItem> DEEPSLATE_STONE_ESSENCE_ORE = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE);
	public static final DeferredItem<BlockItem> ABYSS_ORE = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.ABYSS_ORE);
	public static final DeferredItem<BlockItem> DEEPSLATE_ABYSS_ORE = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.DEEPSLATE_ABYSS_ORE);
	public static final DeferredItem<BlockItem> GLASSROCK_BLOCK = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.GLASSROCK_BLOCK);
	public static final DeferredItem<BlockItem> STONE_SUMMONER = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.STONE_SUMMONER);
	public static final DeferredItem<BlockItem> STONE_SUMMONER_ACTIVATED = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.STONE_SUMMONER_ACTIVATED);
	public static final DeferredItem<BlockItem> STONE_CRAFTING_TABLE = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.STONE_CRAFTING_TABLE);
	public static final DeferredItem<BlockItem> PETRIFIED_HUSK = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_HUSK);
	public static final DeferredItem<BlockItem> PETRIFIED_SPRUCE_LOG = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_SPRUCE_LOG);
	public static final DeferredItem<BlockItem> PETRIFIED_BIRCH_LOG = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_BIRCH_LOG);
	public static final DeferredItem<BlockItem> PETRIFIED_JUNGLE_LOG = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_JUNGLE_LOG);
	public static final DeferredItem<BlockItem> PETRIFIED_ACACIA_LOG = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_ACACIA_LOG);
	public static final DeferredItem<BlockItem> PETRIFIED_DARK_OAK_LOG = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_DARK_OAK_LOG);
	public static final DeferredItem<BlockItem> PETRIFIED_MANGROVE_LOG = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_MANGROVE_LOG);
	public static final DeferredItem<BlockItem> PETRIFIED_CHERRY_LOG = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_CHERRY_LOG);
	public static final DeferredItem<BlockItem> PETRIFIED_SPRUCE_LEAVES = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_SPRUCE_LEAVES);
	public static final DeferredItem<BlockItem> PETRIFIED_BIRCH_LEAVES = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_BIRCH_LEAVES);
	public static final DeferredItem<BlockItem> PETRIFIED_JUNGLE_LEAVES = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_JUNGLE_LEAVES);
	public static final DeferredItem<BlockItem> PETRIFIED_ACACIA_LEAVES = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_ACACIA_LEAVES);
	public static final DeferredItem<BlockItem> PETRIFIED_DARK_OAK_LEAVES = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_DARK_OAK_LEAVES);
	public static final DeferredItem<BlockItem> PETRIFIED_MANGROVE_LEAVES = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_MANGROVE_LEAVES);
	public static final DeferredItem<BlockItem> PETRIFIED_CHERRY_LEAVES = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_CHERRY_LEAVES);
	public static final DeferredItem<BlockItem> VOLCANIC_ROCK = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.VOLCANIC_ROCK);
	public static final DeferredItem<BlockItem> COOLED_VOLCANIC_ROCK = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.COOLED_VOLCANIC_ROCK);
	public static final DeferredItem<BlockItem> MOLTEN_VOLCANIC_ROCK = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.MOLTEN_VOLCANIC_ROCK);
	public static final DeferredItem<BlockItem> PUMICE = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PUMICE);
	public static final DeferredItem<BlockItem> RED_SCORIA = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.RED_SCORIA);
	public static final DeferredItem<BlockItem> VOLCANIC_ASH_BLOCK = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.VOLCANIC_ASH_BLOCK);
	public static final DeferredItem<BlockItem> VOLCANIC_VENT = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.VOLCANIC_VENT);
	public static final DeferredItem<Item> VOLCANIC_ASH = registerItem("volcanic_ash");
	public static final DeferredItem<BlockItem> PETRIFIED_OAK_LOG = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_OAK_LOG);
	public static final DeferredItem<BlockItem> PETRIFIED_OAK_LEAVES = ITEM_REGISTER.registerSimpleBlockItem(SaBlocks.PETRIFIED_OAK_LEAVES);
	//endregion

	//region 材料与消耗品

	public static final DeferredItem<Item> STONE_HEART = ITEM_REGISTER.registerItem(
		"stone_heart",
		StoneHeartItem::new,
		new Properties()
			.food(FoodPropertiesBuilder.foodBuilder().nutrition(10).saturation(12.0F).alwaysEdible().eatSeconds(1.4F).build())
			.rarity(Rarity.RARE)
			.component(DataComponents.LORE, new ItemLore(List.of(Component.translatable("lore.stoneadventure.stone_heart_level", 0))))
	);
	public static final DeferredItem<Item> BLOOD_BOTTLE = ITEM_REGISTER.register(
		"blood_bottle",
		() -> new BloodBottleItem(
			new Properties()
				.stacksTo(1)
				.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
				.food(new Builder().nutrition(1).saturationModifier(0.6F).alwaysEdible().usingConvertsTo(Items.GLASS_BOTTLE).build())
		)
	);
	public static final DeferredItem<Item> ERSATZ_BLOOD_VIAL = ITEM_REGISTER.register(
		"ersatz_blood_vial",
		() -> new ErsatzBloodVialItem(
			new Properties()
				.stacksTo(1)
				.food(new Builder().nutrition(1).saturationModifier(0.6F).alwaysEdible().usingConvertsTo(Items.GLASS_BOTTLE).build())
		)
	);
	public static final DeferredItem<Item> BLOOD_OFFERING_VIAL = registerItem("blood_offering_vial", new Properties().stacksTo(1).fireResistant());
	public static final DeferredItem<Item> STONE_STAR = registerItem("stone_star", new Properties().rarity(Rarity.RARE));
	public static final DeferredItem<Item> MUSIC_DISC_STONE_ADVENTURE = registerItem(
		"music_disc_stone_adventure",
		new Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(SaJukeboxSongs.STONE_ADVENTURE)
	);
	public static final DeferredItem<Item> ABYSS_STONE_STAR = registerItem("abyss_stone_star", new Properties().rarity(Rarity.RARE));
	public static final DeferredItem<Item> ABYSS_EYE = registerItem("abyss_eye");
	public static final DeferredItem<Item> NETHER_STONE_STAR = registerItem("nether_stone_star", new Properties().rarity(Rarity.RARE));
	public static final DeferredItem<Item> END_STONE_STAR = registerItem("end_stone_star", new Properties().rarity(Rarity.RARE));
	public static final DeferredItem<Item> GLASSROCK_SHARD = registerItem("glassrock_shard");
	public static final DeferredItem<Item> ABYSS_GLASSROCK_SHARD = registerItem("abyss_glassrock_shard");
	public static final DeferredItem<Item> BUDDING_STONE = registerItem("budding_stone", BuddingStoneItem::new);
	public static final DeferredItem<Item> VEILED_STONE = registerItem("veiled_stone");
	public static final DeferredItem<Item> SACRIFICIAL_BLADE = registerItem("sacrificial_blade", SacrificialBladeItem::new, new Properties().stacksTo(1));
	public static final DeferredItem<Item> ULTIMATE_COMPRESSED_STONE_SWORD_ACT1 = registerItem(
		"ultimate_compressed_stone_sword_act1",
		properties -> new SwordItem(ScTiers.LV5, properties),
		new Properties().attributes(SwordItem.createAttributes(ScTiers.LV5, 4, -2.4F)));
	public static final DeferredItem<Item> ULTIMATE_COMPRESSED_STONE_SWORD_ACT2 = registerItem(
		"ultimate_compressed_stone_sword_act2",
		properties -> new SwordItem(ScTiers.LV5, properties),
		new Properties().attributes(SwordItem.createAttributes(ScTiers.LV5, 7, -2.4F)));
	public static final DeferredItem<Item> ULTIMATE_COMPRESSED_STONE_SWORD_ACT3 = registerItem(
		"ultimate_compressed_stone_sword_act3",
		properties -> new SwordItem(ScTiers.LV5, properties),
		new Properties().attributes(SwordItem.createAttributes(ScTiers.LV5, 11, -2.4F)));
	public static final DeferredItem<Item> WITHERED_STONE = registerItem("withered_stone");
	public static final DeferredItem<Item> HEAD_DEBRIS = registerItem("head_debris");
	public static final DeferredItem<Item> LAVATIC_REMAINS = registerItem("lavatic_remains");
	public static final DeferredItem<Item> OILY_WITHERED_REMAINS = registerItem("oily_withered_remains");
	public static final DeferredItem<Item> BURSTING_CORE = registerItem("bursting_core", BurstingCoreItem::new, new Properties().stacksTo(16));
	public static final DeferredItem<Item> WITHERED_REMAINS = registerItem("withered_remains");
	public static final DeferredItem<Item> HEAD_SHARD = registerItem("head_shard");
	public static final DeferredItem<Item> STONE_TEAR = registerItem("stone_tear");
	public static final DeferredItem<Item> RAW_STONE_ESSENCE = registerItem("raw_stone_essence");
	public static final DeferredItem<Item> STONE_ESSENCE = registerItem("stone_essence");
	public static final DeferredItem<Item> STONE_ESSENCE_CRYSTAL = registerItem("stone_essence_crystal");
	public static final DeferredItem<Item> TRAIL_COMPASS = registerItem("trail_compass", TrailCompassItem::new, new Properties().stacksTo(1).rarity(Rarity.RARE));
	public static final DeferredItem<Item> STONE_ENCYCLOPEDIA = registerItem(
		"stone_encyclopedia", StoneEncyclopediaItem::new, new Properties().stacksTo(1).rarity(Rarity.RARE)
	);
	public static final DeferredItem<Item> SEPTEM_SEAL_STONE = registerItem(
		"septem_seal_stone", SeptemSealStoneItem::new, new Properties().stacksTo(1).rarity(Rarity.EPIC)
	);
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD = ITEM_REGISTER.registerSimpleItem("inlaid_essence_bead", new Properties().stacksTo(1));
	public static final DeferredItem<Item> EXPANSION_SLAB = ITEM_REGISTER.registerSimpleItem("expansion_slab", new Properties().stacksTo(1));
	public static final DeferredItem<Item> ADVANCED_EXPANSION_SLAB = ITEM_REGISTER.register(
		"advanced_expansion_slab",
		() -> new Item(
			new Properties()
				.stacksTo(1)
				.component(DataComponents.LORE, new ItemLore(List.of(Component.literal("§r§i通用§r"), Component.literal("§r§f扩展 +3 空位，最多使用 1 次§r"))))
		)
	);
	//endregion

	//region 刷怪蛋

	public static final DeferredItem<DeferredSpawnEggItem> ABYSS_EYE_SPAWN_EGG = ITEM_REGISTER.register("abyss_eye_spawn_egg", id -> new AbyssEyeSpawnEggItem());
	public static final DeferredItem<DeferredSpawnEggItem> ABYSS_WORM_SPAWN_EGG = ITEM_REGISTER.register("abyss_worm_spawn_egg", AbyssWormSpawnEggItem::new);
	public static final DeferredItem<DeferredSpawnEggItem> SPIRE_REMNANT_SPAWN_EGG = ITEM_REGISTER.register(
		"spire_remnant_spawn_egg", SpireRemnantSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> STONE_VAGABOND_SPAWN_EGG = ITEM_REGISTER.register(
		"stone_vagabond_spawn_egg", StoneVagabondSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> STONE_GUARD_SPAWN_EGG = ITEM_REGISTER.register("stone_guard_spawn_egg", StoneGuardSpawnEggItem::new);
	public static final DeferredItem<DeferredSpawnEggItem> MOSSY_STONE_GUARD_SPAWN_EGG = ITEM_REGISTER.register(
		"mossy_stone_guard_spawn_egg", MossyStoneGuardSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> MOLTEN_STONE_GUARD_SPAWN_EGG = ITEM_REGISTER.register(
		"molten_stone_guard_spawn_egg", MoltenStoneGuardSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> SANDSTONE_GUARD_SPAWN_EGG = ITEM_REGISTER.register(
		"sandstone_guard_spawn_egg", SandstoneGuardSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> DEEPSLATE_STONE_GUARD_SPAWN_EGG = ITEM_REGISTER.register(
		"deepslate_stone_guard_spawn_egg", DeepslateStoneGuardSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> ELDER_STONE_GUARD_SPAWN_EGG = ITEM_REGISTER.register(
		"elder_stone_guard_spawn_egg", ElderStoneGuardSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG = ITEM_REGISTER.register(
		"molten_elder_stone_guard_spawn_egg", MoltenElderStoneGuardSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> STONE_SHOOTER_SPAWN_EGG = ITEM_REGISTER.register(
		"stone_shooter_spawn_egg", StoneShooterSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> MOSSY_STONE_SHOOTER_SPAWN_EGG = ITEM_REGISTER.register(
		"mossy_stone_shooter_spawn_egg", MossyStoneShooterSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> SANDSTONE_SHOOTER_SPAWN_EGG = ITEM_REGISTER.register(
		"sandstone_shooter_spawn_egg", SandstoneShooterSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> DEEPSLATE_STONE_SHOOTER_SPAWN_EGG = ITEM_REGISTER.register(
		"deepslate_stone_shooter_spawn_egg", DeepslateStoneShooterSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> MOLTEN_STONE_SHOOTER_SPAWN_EGG = ITEM_REGISTER.register(
		"molten_stone_shooter_spawn_egg", MoltenStoneShooterSpawnEggItem::new
	);
	public static final DeferredItem<Item> STONE_PUPPET_SPAWN_EGG = ITEM_REGISTER.register("stone_puppet_spawn_egg", StonePuppetSpawnEggItem::new);
	public static final DeferredItem<Item> MOLTEN_STONE_PUPPET_SPAWN_EGG = ITEM_REGISTER.register(
		"molten_stone_puppet_spawn_egg", MoltenStonePuppetSpawnEggItem::new
	);
	public static final DeferredItem<Item> SOLIDIFIED_SLAB = ITEM_REGISTER.registerSimpleItem("solidified_slab", new Properties().stacksTo(1));
	public static final DeferredItem<DeferredSpawnEggItem> STONE_FISSURING_HUSK_SPAWN_EGG = ITEM_REGISTER.register(
		"stone_fissuring_husk_spawn_egg", StoneFissuringHuskSpawnEggItem::new
	);
	public static final DeferredItem<Item> ANCIENT_STONE_TOTEM_SPAWN_EGG = ITEM_REGISTER.register(
		"ancient_stone_totem_spawn_egg", () -> new AncientStoneTotemSpawnEggItem(new Properties())
	);
	public static final DeferredItem<DeferredSpawnEggItem> SCULK_STATUE_SPAWN_EGG = ITEM_REGISTER.register(
		"sculk_statue_spawn_egg", SculkStatueSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> SNATCHER_SPAWN_EGG = ITEM_REGISTER.register("snatcher_spawn_egg", SnatcherSpawnEggItem::new);
	public static final DeferredItem<DeferredSpawnEggItem> STONE_VENDOR_SPAWN_EGG = ITEM_REGISTER.register(
		"stone_vendor_spawn_egg", StoneVendorSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> STONE_BLOCK_SPAWN_EGG = ITEM_REGISTER.register("stone_block_spawn_egg", StoneBlockSpawnEggItem::new);
	public static final DeferredItem<DeferredSpawnEggItem> WANDERING_COLLECTOR_SPAWN_EGG = ITEM_REGISTER.register(
		"wandering_collector_spawn_egg", WanderingCollectorSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> ABYSS_BEAST_SPAWN_EGG = ITEM_REGISTER.register(
		"abyss_beast_spawn_egg", AbyssBeastSpawnEggItem::new
	);
	public static final DeferredItem<DeferredSpawnEggItem> PALE_MARTYR_SPAWN_EGG = ITEM_REGISTER.register("pale_martyr_spawn_egg", PaleMartyrSpawnEggItem::new);
	//endregion

	//region 药水与镶嵌珠

	private static final String SCOPE_HEAD = "§r§i仅头盔§r";
	private static final String SCOPE_LEGS = "§r§i仅护腿§r";
	private static final String SCOPE_FEET = "§r§i仅靴子§r";
	private static final String SCOPE_SWORD = "§r§i仅剑§r";
	private static final String SCOPE_WEAPON = "§r§i仅武器§r";
	private static final String SCOPE_ARMOR = "§r§i仅护甲§r";
	private static final String SCOPE_HAMMER = "§r§i仅锤子§r";
	private static final String SCOPE_CHEST = "§r§i仅胸甲§r";
	private static final String SCOPE_SWORD_AND_AXE = "§r§i仅剑与斧§r";
	private static final String SCOPE_UNIVERSAL = "§r§i通用§r";
	public static final DeferredItem<Item> POTION_OF_GROWTH = ITEM_REGISTER.register(
		"potion_of_growth",
		() -> new PotionItem(
			new Properties()
				.stacksTo(1)
				.craftRemainder(Items.GLASS_BOTTLE)
				.component(DataComponents.POTION_CONTENTS, new PotionContents(SaPotions.GROWTH))
				.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
		)
	);
	public static final DeferredItem<Item> POTION_OF_CORRUPTION = ITEM_REGISTER.register(
		"potion_of_corruption",
		() -> new PotionOfCorruptionItem(
			new Properties()
				.stacksTo(1)
				.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
				.food(new Builder().nutrition(1).saturationModifier(0.6F).alwaysEdible().usingConvertsTo(Items.GLASS_BOTTLE).build())
		)
	);
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_REGENERATION = registerBead("inlaid_essence_bead_regeneration", "§r§i仅武器§r", "§r§f命中获得§a生命恢复§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_BATTLE_FURY = registerBead("inlaid_essence_bead_battle_fury", "§r§i仅武器§r", "§r§f命中获得§c力量§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_NIGHT_VISION = registerBead("inlaid_essence_bead_night_vision", "§r§i仅头盔§r", "§r§f装备获得§9夜视§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_HEALTH_BOOST = registerBead("inlaid_essence_bead_health_boost", "§r§i仅护甲§r", "§r§f装备获得§a生命提升§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_RESISTANCE = registerBead("inlaid_essence_bead_resistance", "§r§i仅护甲§r", "§r§f装备获得§7抗性提升§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_STUN = registerBead("inlaid_essence_bead_stun", "§r§i仅武器§r", "§r§f命中使敌人§8缓慢§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_CLEANSING = registerBead("inlaid_essence_bead_cleansing", "§r§i仅武器§r", "§r§f命中概率§b清除自身debuff§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_BLINDNESS = registerBead("inlaid_essence_bead_blindness", "§r§i仅武器§r", "§r§f命中使敌人§5失明§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_WITHER = registerBead("inlaid_essence_bead_wither", "§r§i仅武器§r", "§r§f命中使敌人§0凋零§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_BLEEDING = registerBead("inlaid_essence_bead_bleeding", "§r§i仅剑§r", "§r§f命中使敌人§c失血§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_COMBO = registerBead("inlaid_essence_bead_combo", "§r§i仅剑§r", "§r§f连击提高伤害，断连重置§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_ACCUMULATE = registerBead("inlaid_essence_bead_accumulate", "§r§i仅剑§r", "§r§f命中累积伤害，三秒后引爆§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_BULWARK = registerBead("inlaid_essence_bead_bulwark", "§r§i仅护甲§r", "§r§f受击时有概率格挡伤害§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_FIRE_RESISTANCE = registerBead(
		"inlaid_essence_bead_fire_resistance", "§r§i仅护腿§r", "§r§f装备获得§c抗火§r"
	);
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_KEEN = registerBead("inlaid_essence_bead_keen", "§r§i仅剑§r", "§r§f命中时提高暴击率§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_EXECUTE = registerBead("inlaid_essence_bead_execute", "§r§i仅剑§r", "§r§f目标低血量时伤害翻倍§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_SUNDER = registerBead("inlaid_essence_bead_sunder", "§r§i仅剑§r", "§r§f命中时无视护甲造成额外真实伤害§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_SPEED = registerBead("inlaid_essence_bead_speed", "§r§i仅靴子§r", "§r§f装备获得§b迅捷§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_DAZE = registerBead("inlaid_essence_bead_daze", "§r§i仅武器§r", "§r§f命中使敌对生物暂时失去锁敌§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_COAGULATE_ARMOR = registerBead(
		"inlaid_essence_bead_coagulate_armor", "§r§i仅护甲§r", "§r§f装备后每五秒回复自身§b耐久§r"
	);
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_CONCUSS = registerBead("inlaid_essence_bead_concuss", "§r§i仅锤子§r", "§r§f命中使敌人§8反胃§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_DASH = registerBead("inlaid_essence_bead_dash", "§r§i仅武器§r", "§r§f举矛获得§b迅突§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_RETURN_BLADE = registerBead(
		"inlaid_essence_bead_return_blade", "§r§i仅武器§r", "§r§f装备后每五秒回复自身§b耐久§r"
	);
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_SONIC = registerBead("inlaid_essence_bead_sonic", "§r§i仅剑§r", "§r§f蓄能满后右键发射监守者尖啸§r");
	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_VEIL = registerBead("inlaid_essence_bead_veil", "§r§i仅胸甲§r", "§r§f蓄能满后潜行三秒使周围生物陷入黑暗与迟缓§r");

	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_UNPETRIFIED =
		ITEM_REGISTER.register("inlaid_essence_bead_unpetrified", () -> new Item(new Properties().stacksTo(1)));

	public static final DeferredItem<Item> INLAID_ESSENCE_BEAD_PETRIFICATION =
		registerBead("inlaid_essence_bead_petrification", "\u00a7r\u00a7i仅剑\u00a7r", "\u00a7r\u00a7f命中附加石化，等级越高石化越多\u00a7r");

	public static final DeferredItem<Item> TOTEM_OF_PETRIFICATION_WARD = ITEM_REGISTER.register(
		"totem_of_petrification_ward",
		() -> new Item(new Properties()
			.stacksTo(1)
			.durability(900)
			.rarity(Rarity.RARE)
		)
	);

	//endregion

	//region 注册辅助

	private static DeferredItem<Item> registerBead(String name, String scope, String effect) {
		return ITEM_REGISTER.register(
			name,
			() -> new Item(new Properties().stacksTo(1).component(DataComponents.LORE, new ItemLore(List.of(Component.literal(scope), Component.literal(effect)))))
		);
	}

	private static DeferredItem<Item> registerHelmet(String name, Holder<ArmorMaterial> material, int maxDamage) {
		return registerArmor(name, Type.HELMET, material, maxDamage);
	}

	private static DeferredItem<Item> registerArmor(String name, Type type, Holder<ArmorMaterial> material, int maxDamage) {
		return ITEM_REGISTER.register(name, () -> new ArmorItem(material, type, new Properties().durability(maxDamage)));
	}

	private static DeferredItem<Item> registerChestplate(String name, Holder<ArmorMaterial> material, int maxDamage) {
		return registerArmor(name, Type.CHESTPLATE, material, maxDamage);
	}

	private static DeferredItem<Item> registerLeggings(String name, Holder<ArmorMaterial> material, int maxDamage) {
		return registerArmor(name, Type.LEGGINGS, material, maxDamage);
	}

	private static DeferredItem<Item> registerBoots(String name, Holder<ArmorMaterial> material, int maxDamage) {
		return registerArmor(name, Type.BOOTS, material, maxDamage);
	}

	private static DeferredItem<Item> registerItem(String name, Properties props) {
		return ITEM_REGISTER.registerSimpleItem(name, props);
	}

	private static <I extends Item> DeferredItem<I> registerItem(String name, Function<Properties, ? extends I> func) {
		return registerItem(name, func, new Properties());
	}

	private static <I extends Item> DeferredItem<I> registerItem(String name, Function<Properties, ? extends I> func, Properties props) {
		return ITEM_REGISTER.registerItem(name, func, props);
	}

	private static DeferredItem<Item> registerItem(String name) {
		return ITEM_REGISTER.registerSimpleItem(name, new Properties());
	}

	private static DeferredItem<Item> registerFood(String name, FoodProperties foodProperties) {
		return ITEM_REGISTER.registerItem(name, Item::new, new Properties().food(foodProperties));
	}

	@NotNull
	private static <I extends TieredItem> DeferredItem<Item> registerDiggerItem(
		String name, BiFunction<Tier, Properties, I> func, Tier pTier, float attackDamage, float attackSpeed
	) {
		return registerDiggerItem(name, func, new Properties(), pTier, attackDamage, attackSpeed);
	}

	@NotNull
	private static <I extends TieredItem> DeferredItem<Item> registerDiggerItem(
		String name, BiFunction<Tier, Properties, I> func, Properties properties, Tier pTier, float attackDamage, float attackSpeed
	) {
		return registerTieredItem(name, func, properties.attributes(DiggerItem.createAttributes(pTier, attackDamage, attackSpeed)), pTier);
	}

	private static <I extends TieredItem> DeferredItem<Item> registerTieredItem(
		String name, BiFunction<Tier, Properties, ? extends I> func, Properties properties, Tier pTier
	) {
		return ITEM_REGISTER.register(name, () -> (Item)func.apply(pTier, properties));
	}

	@NotNull
	private static <I extends TieredItem> DeferredItem<Item> registerSwordItem(
		String name, BiFunction<Tier, Properties, I> func, Tier pTier, int attackDamage, float attackSpeed
	) {
		return registerSwordItem(name, func, new Properties(), pTier, attackDamage, attackSpeed);
	}

	@NotNull
	private static <I extends TieredItem> DeferredItem<Item> registerSwordItem(
		String name, BiFunction<Tier, Properties, I> func, Properties properties, Tier pTier, int attackDamage, float attackSpeed
	) {
		return registerTieredItem(name, func, properties.attributes(SwordItem.createAttributes(pTier, attackDamage, attackSpeed)), pTier);
	}

	private static <B extends Block> List<DeferredItem<BlockItem>> registerGradeBlockItem(List<DeferredBlock<B>> blocks) {
		if (blocks == null || blocks.isEmpty()) {
			return List.of();
		}

		int size = blocks.size();
		List<DeferredItem<BlockItem>> blockItems = new ArrayList<>(size - 1);

		for (DeferredBlock<B> block : blocks) {
			blockItems.add(registerBlockItem(block));
		}

		return Collections.unmodifiableList(blockItems);
	}

	private static DeferredItem<BlockItem> registerBlockItem(Holder<Block> block) {
		return ITEM_REGISTER.registerSimpleBlockItem(block);
	}

	//endregion
}
