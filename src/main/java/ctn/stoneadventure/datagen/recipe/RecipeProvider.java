package ctn.stoneadventure.datagen.recipe;

import ctn.stoneadventure.common.recipe.StoneCraftingRecipe;
import ctn.stoneadventure.datagen.SaTags;
import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaItems;
import ctn.stoneadventure.init.SaPotions;
import ctn.stonecraft.datagen.ScTags;
import ctn.stonecraft.init.ScItems;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.advancements.critereon.MinMaxBounds.Ints;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static ctn.stoneadventure.StoneAdventure.SA_ID;
import static ctn.stoneadventure.StoneAdventure.path;

/** 磐石之旅的配方数据生成器。 */
public class RecipeProvider extends net.minecraft.data.recipes.RecipeProvider {
	private final String modId = SA_ID;

	public RecipeProvider(PackOutput output, CompletableFuture<Provider> registries) {
		super(output, registries);
	}

	@NotNull
	public static Criterion<TriggerInstance> has(@NotNull Ints count, @NotNull ItemLike item) {
		return net.minecraft.data.recipes.RecipeProvider.has(count, item);
	}

	@NotNull
	public static Criterion<TriggerInstance> has(@NotNull TagKey<Item> tag) {
		return net.minecraft.data.recipes.RecipeProvider.has(tag);
	}

	@NotNull
	public static Criterion<TriggerInstance> has(@NotNull ItemLike itemLike) {
		return net.minecraft.data.recipes.RecipeProvider.has(itemLike);
	}

	@Override
	protected void buildRecipes(@NotNull RecipeOutput output) {
		//region 工作台合成配方
		ShapedBuilder.basicBuilder(
			output,
			SaItems.VOLCANIC_ASH_BLOCK,
			RecipeCategory.BUILDING_BLOCKS,
			shapedBuilder -> shapedBuilder.define('A', SaItems.VOLCANIC_ASH).pattern("AA").pattern("AA")
		);

		ShapedBuilder.basicBuilder(
			output,
			SaItems.BUDDING_STONE,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('F', SaTags.ScItems.BUDDING_STONE_FLOWERS)
				.define('S', SaItems.VEILED_STONE)
				.pattern("FFF")
				.pattern("FSF")
				.pattern("FFF")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.WITHERED_STONE,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('F', Items.WITHER_ROSE).define('S', SaItems.VEILED_STONE).pattern("FFF").pattern("FSF").pattern("FFF")
		);
		ShapedBuilder.basicBuilder(
			output, SaItems.WITHERED_REMAINS, RecipeCategory.MISC, shapedBuilder -> shapedBuilder.define('B', Items.BONE_MEAL).pattern("B")
		);
		ShapedBuilder.basicBuilder(
			output, SaItems.HEAD_SHARD, RecipeCategory.MISC, shapedBuilder -> shapedBuilder.define('A', SaItems.HEAD_DEBRIS).pattern("AA").pattern("AA")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.SOLIDIFIED_SLAB,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('A', (ItemLike)((DeferredItem)ScItems.COMPRESSED_COBBLESTONE.get(0)).get())
				.define('B', SaItems.STONE_ESSENCE_CRYSTAL.get())
				.define('C', SaItems.EXPANSION_SLAB.get())
				.define('D', SaItems.INLAID_ESSENCE_BEAD.get())
				.pattern("ADA")
				.pattern("BCB")
				.pattern("AAA")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.STONE_ESSENCE_CRYSTAL,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('A', SaItems.STONE_ESSENCE).pattern("AAA").pattern("AAA").pattern("AAA")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.TRAIL_COMPASS,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('E', Items.ENDER_PEARL)
				.define('B', Items.COBBLESTONE)
				.define('S', SaItems.STONE_ESSENCE_CRYSTAL.get())
				.pattern("EBE")
				.pattern("BSB")
				.pattern("EBE")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaBlocks.STONE_SMITHING_TABLE.get(),
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('A', ItemTags.STONE_CRAFTING_MATERIALS)
				.define('B', Items.SMITHING_TABLE)
				.define('C', SaItems.STONE_STAR.get())
				.pattern("ACA")
				.pattern("ABA")
				.pattern("AAA")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.INLAID_ESSENCE_BEAD,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('G', (ItemLike)((DeferredItem)ScItems.COMPRESSED_STONE.get(4)).get())
				.define('E', SaItems.STONE_ESSENCE_CRYSTAL.get())
				.pattern(" G ")
				.pattern("GEG")
				.pattern(" G ")
		);
		ShapedBuilder.shaped(getLocation("inlaid_essence_bead_night_vision"), RecipeCategory.MISC, SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get())
			.define('A', new PotionIngredient(Potions.NIGHT_VISION).toVanilla())
			.define('B', ScItems.STONE_CARROT.get())
			.define('C', SaItems.INLAID_ESSENCE_BEAD.get())
			.pattern("BAB")
			.pattern("BCB")
			.pattern("BBB")
			.unlockedBy("has_essence_bead", has(SaItems.INLAID_ESSENCE_BEAD))
			.save(output);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.INLAID_ESSENCE_BEAD_RESISTANCE,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('N', Items.NETHERITE_CHESTPLATE)
				.define('S', ScItems.STONE_CHESTPLATE.get())
				.define('O', SaItems.INLAID_ESSENCE_BEAD.get())
				.define('I', Items.IRON_CHESTPLATE)
				.define('D', Items.DIAMOND_CHESTPLATE)
				.pattern(" N ")
				.pattern("SOI")
				.pattern(" D ")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('A', SaItems.BUDDING_STONE.get())
				.define('B', SaItems.INLAID_ESSENCE_BEAD.get())
				.pattern("AAA")
				.pattern("ABA")
				.pattern("AAA")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.EXPANSION_SLAB,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('D', Items.DIAMOND)
				.define('S', (ItemLike)((DeferredItem)ScItems.COMPRESSED_STONE.get(2)).get())
				.define('I', SaItems.INLAID_ESSENCE_BEAD.get())
				.pattern("DSD")
				.pattern("SIS")
				.pattern("DSD")
		);
		ShapelessBuilder.shaped(getLocation("head_shard_to_head_debris"), RecipeCategory.MISC, new ItemStack(SaItems.HEAD_DEBRIS.get(), 4))
			.requires(SaItems.HEAD_SHARD)
			.basicUnlockedBy()
			.save(output);
		ShapelessBuilder.shaped(
				getLocation("inlaid_essence_bead_stun"), RecipeCategory.MISC, new ItemStack(SaItems.INLAID_ESSENCE_BEAD_STUN.get())
			)
			.requires(Items.NETHERITE_INGOT)
			.requires(Items.SLIME_BALL)
			.requires(SaItems.INLAID_ESSENCE_BEAD)
			.basicUnlockedBy()
			.save(output);
		ShapelessBuilder.shaped(
				getLocation("inlaid_essence_bead_cleansing"), RecipeCategory.MISC, new ItemStack(SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get())
			)
			.requires(ScItems.STONE_APPLE.get())
			.requires(SaItems.INLAID_ESSENCE_BEAD)
			.basicUnlockedBy()
			.save(output);
		ShapelessBuilder.shaped(
				getLocation("inlaid_essence_bead_blindness"), RecipeCategory.MISC, new ItemStack(SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get())
			)
			.requires(SaItems.INLAID_ESSENCE_BEAD)
			.requires(new PotionIngredient(SaPotions.BLINDNESS).toVanilla())
			.unlockedBy("has_essence_bead", has(SaItems.INLAID_ESSENCE_BEAD))
			.save(output);
		ShapelessBuilder.shaped(
				getLocation("inlaid_essence_bead_blindness_from_longer"),
				RecipeCategory.MISC,
				new ItemStack(SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get())
			)
			.requires(SaItems.INLAID_ESSENCE_BEAD)
			.requires(new PotionIngredient(SaPotions.LONGER_BLINDNESS).toVanilla())
			.unlockedBy("has_essence_bead", has(SaItems.INLAID_ESSENCE_BEAD))
			.save(output);
		ShapedBuilder.basicBuilder(
			output,
			Items.WITHER_SKELETON_SKULL,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('A', SaItems.HEAD_DEBRIS.get())
				.define('B', Items.SKELETON_SKULL)
				.pattern("AAA")
				.pattern("ABA")
				.pattern("AAA")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.INLAID_ESSENCE_BEAD_COMBO,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('G', Items.GUNPOWDER)
				.define('S', Items.IRON_SWORD)
				.define('O', SaItems.INLAID_ESSENCE_BEAD.get())
				.pattern("GSG")
				.pattern("SOS")
				.pattern("GSG")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.INLAID_ESSENCE_BEAD_BULWARK,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('B', Items.OBSIDIAN)
				.define('C', Items.CRYING_OBSIDIAN)
				.define('O', SaItems.INLAID_ESSENCE_BEAD.get())
				.pattern("BCB")
				.pattern("COC")
				.pattern("BCB")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('M', Items.MAGMA_CREAM)
				.define('O', SaItems.INLAID_ESSENCE_BEAD.get())
				.pattern("MMM")
				.pattern("MOM")
				.pattern("MMM")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.INLAID_ESSENCE_BEAD_SPEED,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('S', Items.SUGAR)
				.define('R', Items.RABBIT)
				.define('O', SaItems.INLAID_ESSENCE_BEAD.get())
				.pattern("SSS")
				.pattern("ROR")
				.pattern("RRR")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.ADVANCED_EXPANSION_SLAB,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('A', Items.NETHERITE_INGOT)
				.define('B', SaItems.EXPANSION_SLAB.get())
				.define('C', (ItemLike)((DeferredItem)ScItems.COMPRESSED_COBBLESTONE.get(4)).get())
				.define('D', (ItemLike)((DeferredItem)ScItems.COMPRESSED_COBBLESTONE.get(2)).get())
				.pattern("ACA")
				.pattern("DBD")
				.pattern("ACA")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.INLAID_ESSENCE_BEAD_KEEN,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('S', Items.DIAMOND)
				.define('O', SaItems.INLAID_ESSENCE_BEAD.get())
				.pattern(" S ")
				.pattern("SOS")
				.pattern(" S ")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.INLAID_ESSENCE_BEAD_DAZE,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('E', Items.ENDER_PEARL)
				.define('O', SaItems.INLAID_ESSENCE_BEAD.get())
				.pattern("EEE")
				.pattern("EOE")
				.pattern("EEE")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.INLAID_ESSENCE_BEAD_EXECUTE,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('B', Items.NETHERITE_INGOT)
				.define('O', SaItems.INLAID_ESSENCE_BEAD.get())
				.pattern("BBB")
				.pattern("BOB")
				.pattern("BBB")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.INLAID_ESSENCE_BEAD_SUNDER,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('B', Items.IRON_BLOCK)
				.define('O', SaItems.INLAID_ESSENCE_BEAD.get())
				.pattern("BBB")
				.pattern("BOB")
				.pattern("BBB")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.STONE_CRAFTING_TABLE,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('A', (ItemLike)((DeferredItem)ScItems.COMPRESSED_COBBLESTONE.get(2)).get())
				.define('B', Items.CRAFTING_TABLE)
				.define('C', SaItems.STONE_STAR.get())
				.pattern("ACA")
				.pattern("ABA")
				.pattern("AAA")
		);

		ShapedBuilder.basicBuilder(
			output,
			SaItems.STONE_STAR,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('*', ScTags.ScItems.COMPRESSED_STONE_MATERIAL_LV5)
				.pattern(" * ")
				.pattern("***")
				.pattern(" * ")
		);
		ShapelessBuilder.shaped(
				getLocation("abyss_glassrock_shard"),
				RecipeCategory.MISC,
				new ItemStack(SaItems.ABYSS_GLASSROCK_SHARD.get())
			)
			.requires(SaItems.GLASSROCK_SHARD)
			.requires(Items.ECHO_SHARD)
			.basicUnlockedBy()
			.save(output);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT1,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('*', SaItems.STONE_STAR.get())
				.define('A', ScItems.COMPRESSED_STONE_SWORD_LV5.get())
				.pattern(" * ")
				.pattern("*A*")
				.pattern(" * ")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT2,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('*', SaItems.STONE_STAR.get())
				.define('A', SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT1.get())
				.pattern(" * ")
				.pattern("*A*")
				.pattern(" * ")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT3,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('*', SaItems.STONE_STAR.get())
				.define('A', SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT2.get())
				.pattern(" * ")
				.pattern("*A*")
				.pattern(" * ")
		);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('G', Items.GUNPOWDER)
				.define('D', Items.DRAGON_BREATH)
				.define('O', SaItems.INLAID_ESSENCE_BEAD.get())
				.pattern("GDG")
				.pattern("DOD")
				.pattern("GDG")
		);
		ShapelessBuilder.shaped(
				getLocation("inlaid_essence_bead_wither"), RecipeCategory.MISC, new ItemStack(SaItems.INLAID_ESSENCE_BEAD_WITHER.get())
			)
			.requires(Items.WITHER_ROSE)
			.requires(Items.WITHER_SKELETON_SKULL)
			.requires(SaItems.INLAID_ESSENCE_BEAD)
			.basicUnlockedBy()
			.save(output);
		ShapelessBuilder.shaped(getLocation("ersatz_blood_vial"), RecipeCategory.MISC, new ItemStack(SaItems.ERSATZ_BLOOD_VIAL.get()))
			.requires(SaItems.BUDDING_STONE)
			.requires(SaItems.WITHERED_STONE)
			.requires(SaItems.OILY_WITHERED_REMAINS)
			.requires(SaItems.BURSTING_CORE)
			.requires(SaItems.HEAD_SHARD)
			.requires(SaItems.LAVATIC_REMAINS)
			.requires(SaItems.STONE_TEAR)
			.requires(SaItems.BLOOD_BOTTLE)
			.basicUnlockedBy()
			.save(output);
		SimpleCookingRecipeBuilder.smelting(
				Ingredient.of(SaItems.RAW_STONE_ESSENCE.get()), RecipeCategory.MISC, SaItems.STONE_ESSENCE.get(), 0.1F, 200
			)
			.unlockedBy("has_raw_stone_essence", has(SaItems.RAW_STONE_ESSENCE.get()))
			.save(output, path("stone_essence_from_smelting"));
		SimpleCookingRecipeBuilder.blasting(
				Ingredient.of(SaItems.RAW_STONE_ESSENCE.get()), RecipeCategory.MISC, SaItems.STONE_ESSENCE.get(), 0.1F, 100
			)
			.unlockedBy("has_raw_stone_essence", has(SaItems.RAW_STONE_ESSENCE.get()))
			.save(output, path("stone_essence_from_blasting"));
		ShapelessBuilder.shaped(
				getLocation("inlaid_essence_bead_regeneration"), RecipeCategory.MISC, new ItemStack(SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get())
			)
			.requires(SaItems.INLAID_ESSENCE_BEAD)
			.requires(new PotionIngredient(Potions.REGENERATION).toVanilla())
			.unlockedBy("has_essence_bead", has(SaItems.INLAID_ESSENCE_BEAD))
			.save(output);
		ShapelessBuilder.shaped(
				getLocation("inlaid_essence_bead_battle_fury"), RecipeCategory.MISC, new ItemStack(SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get())
			)
			.requires(SaItems.INLAID_ESSENCE_BEAD)
			.requires(ScItems.COMPRESSED_STONE_SWORD_LV3.get())
			.basicUnlockedBy()
			.save(output);
		SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.POPPY), RecipeCategory.MISC, Items.WITHER_ROSE, 0.1F, 200)
			.unlockedBy("has_poppy", has(Items.POPPY))
			.save(output, path("wither_rose_from_smelting"));
		ShapedBuilder.basicBuilder(
			output,
			SaItems.INLAID_ESSENCE_BEAD_BLEEDING,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('A', SaItems.WITHERED_STONE.get())
				.define('B', Items.IRON_SWORD)
				.define('C', SaItems.INLAID_ESSENCE_BEAD.get())
				.define('D', SaItems.STONE_TOTEM_DOLL.get())
				.define('E', Items.OXIDIZED_COPPER)
				.pattern("ABA")
				.pattern("ECE")
				.pattern("EDE")
		);
		// 不石珠：普通珠子 + 不石图腾
		ShapelessBuilder.shaped(getLocation("inlaid_essence_bead_unpetrified"), RecipeCategory.MISC,
				new ItemStack(SaItems.INLAID_ESSENCE_BEAD_UNPETRIFIED.get()))
			.requires(SaItems.INLAID_ESSENCE_BEAD.get())
			.requires(SaItems.TOTEM_OF_PETRIFICATION_WARD.get())
			.basicUnlockedBy()
			.save(output);
		// 石化珠：石油桶 + 普通珠子
		ShapelessBuilder.shaped(getLocation("inlaid_essence_bead_petrification"), RecipeCategory.MISC,
				new ItemStack(SaItems.INLAID_ESSENCE_BEAD_PETRIFICATION.get()))
			.requires(SaItems.OIL_BUCKET.get())
			.requires(SaItems.INLAID_ESSENCE_BEAD.get())
			.basicUnlockedBy()
			.save(output);
		ShapedBuilder.basicBuilder(
			output,
			SaItems.TOTEM_OF_PETRIFICATION_WARD,
			RecipeCategory.MISC,
			shapedBuilder -> shapedBuilder.define('A', SaItems.STONE_ESSENCE_CRYSTAL.get())
				.define('B', Items.WITHER_ROSE)
				.define('C', SaItems.STONE_TOTEM_DOLL.get())
				.define('D', SaItems.STONE_ESSENCE.get())
				.pattern("ABA")
				.pattern("DCD")
				.pattern("ABA")
		);
		//endregion

		//region 转化台配方
		stoneCraftingRecipe(
			output,
			"stone_crafting_example",
			List.of("AAA", "ABA", "AAA"),
			Map.of(
				'A',
				Ingredient.of(new ItemLike[]{(ItemLike)((DeferredItem)ScItems.COMPRESSED_COBBLESTONE.get(0)).get()}),
				'B',
				Ingredient.of(SaItems.STONE_ESSENCE.get())
			),
			new ItemStack(SaItems.BUDDING_STONE.get())
		);
		//endregion
	}

	//region 切石机与转化台
	/**
	 * 生成转化台（石头合成台）配方。
	 *
	 * @param output  配方输出
	 * @param name    配方名
	 * @param pattern 图案
	 * @param keys    图案字符到材料的映射
	 * @param result  产物
	 */
	private void stoneCraftingRecipe(RecipeOutput output, String name, List<String> pattern, Map<Character, Ingredient> keys, ItemStack result) {
		ShapedRecipePattern shapedPattern = ShapedRecipePattern.of(keys, pattern);
		output.accept(
			ResourceLocation.fromNamespaceAndPath(this.modId, name), new StoneCraftingRecipe("", CraftingBookCategory.MISC, shapedPattern, result), null
		);
	}

	public void stonecutting(RecipeOutput output, Ingredient ingredient, RecipeCategory category, ItemLike result, int count, String id) {
		StringBuilder prefix = new StringBuilder();

		for (ItemStack itemStack : ingredient.getItems()) {
			prefix.append(getItemName(itemStack.getItem())).append("_");
		}

		String itemName = getItemName(result);
		SingleItemRecipeBuilder.stonecutting(ingredient, category, result, count)
			.unlockedBy(itemName, has(result))
			.save(output, this.modId + ":" + prefix + "via_" + itemName + id);
	}

	public void stonecutting(RecipeOutput output, Ingredient ingredient, RecipeCategory category, ItemLike result, int count) {
		stonecutting(output, ingredient, category, result, count, "");
	}

	public void stonecutting(RecipeOutput output, TagKey<Item> tag, RecipeCategory category, ItemLike result, int count, String id) {
		String itemName = getItemName(result);
		SingleItemRecipeBuilder.stonecutting(RecipeTool.getIngredient(tag), category, result, count)
			.unlockedBy(itemName, has(result))
			.save(output, this.modId + ":tag_" + tag.location().getNamespace() + "_via_" + itemName + id);
	}

	public void stonecutting(RecipeOutput output, TagKey<Item> tag, RecipeCategory category, ItemLike result, int count) {
		stonecutting(output, tag, category, result, count, "");
	}
	//endregion

	//region 配方入口
	/**
	 * 生成弹弓配方。
	 *
	 * @param output   配方输出
	 * @param manager  主要材料
	 * @param manager2 手柄材料
	 * @param result   产物
	 */
	public void slingshot(RecipeOutput output, Ingredient manager, Ingredient manager2, ItemLike result) {
		ShapedBuilder.basicBuilder(
			output,
			result,
			RecipeCategory.COMBAT,
			"slingshot",
			shapedBuilder -> shapedBuilder.pattern("#G#").pattern(" # ").pattern(" # ").define('#', manager).define('G', manager2)
		);
	}

	@NotNull
	public ShapedBuilder buildingRecipeBuilder(ItemLike result) {
		return buildingRecipeBuilder(result, 1);
	}

	protected void helmetRecipe(RecipeOutput recipeOutput, ItemLike result, ItemLike manager, Ingredient material) {
		RecipeCategory category = RecipeCategory.TOOLS;
		String group = "helmet";
		helmetRecipe(recipeOutput, result, material, "helmet");
		if (manager != null) {
			packedRecipes(recipeOutput, category, result, manager, "helmet");
		}
	}

	protected void chestplateRecipe(RecipeOutput recipeOutput, ItemLike result, ItemLike manager, Ingredient material) {
		RecipeCategory category = RecipeCategory.TOOLS;
		String group = "chestplate";
		chestplateRecipe(recipeOutput, result, material, "chestplate");
		if (manager != null) {
			packedRecipes(recipeOutput, category, result, manager, "chestplate");
		}
	}

	protected void leggingsRecipe(RecipeOutput recipeOutput, ItemLike result, ItemLike manager, Ingredient material) {
		RecipeCategory category = RecipeCategory.TOOLS;
		String group = "leggings";
		leggingsRecipe(recipeOutput, result, material, "leggings");
		if (manager != null) {
			packedRecipes(recipeOutput, category, result, manager, "leggings");
		}
	}

	protected void bootsRecipe(RecipeOutput recipeOutput, ItemLike result, ItemLike manager, Ingredient material) {
		RecipeCategory category = RecipeCategory.TOOLS;
		String group = "boots";
		bootsRecipe(recipeOutput, result, material, "boots");
		if (manager != null) {
			packedRecipes(recipeOutput, category, result, manager, "boots");
		}
	}

	protected void versatileTool(RecipeOutput output, ItemLike upOneLevel, ItemLike result, ItemLike axe, ItemLike pickaxe, ItemLike shovel, ItemLike hoe) {
		String groupName = "versatileTool";
		ShapedBuilder.basicBuilder(
			output,
			result,
			RecipeCategory.TOOLS,
			"versatileTool",
			shapedBuilder -> shapedBuilder.define('A', axe)
				.define('P', pickaxe)
				.define('S', shovel)
				.define('I', Items.STICK)
				.define('H', hoe)
				.pattern("APH")
				.pattern(" I ")
				.pattern(" S ")
		);
		if (upOneLevel != null) {
			packedRecipes(output, RecipeCategory.TOOLS, result, upOneLevel, "versatileTool");
		}
	}
	//endregion

	//region 压缩与解压配方
	/**
	 * 为一组材料生成相邻两级的压缩/解压配方。
	 *
	 * @param output   配方输出
	 * @param packed   压缩产物
	 * @param unpacked 解压产物
	 * @param <I>      材料类型
	 */
	protected <I extends ItemLike> void unpackedPackedRecipes(RecipeOutput output, ItemLike packed, List<I> unpacked) {
		ItemLike unpackedItem = unpacked.getFirst();
		RecipeCategory category = RecipeCategory.BUILDING_BLOCKS;
		unpackedPackedRecipes(output, category, unpackedItem, null, category, packed, null);
		unpackedPackedRecipes(output, unpacked);
	}

	protected void unpackedPackedRecipes(
		RecipeOutput recipeOutput,
		RecipeCategory unpackedCategory,
		ItemLike unpacked,
		String unpackedGroup,
		RecipeCategory packedCategory,
		ItemLike packed,
		String packedGroup
	) {
		packedRecipes(recipeOutput, packedCategory, unpacked, packed, packedGroup);
		unpackedRecipes(recipeOutput, unpackedCategory, packed, unpacked, unpackedGroup);
	}

	/**
	 * 生成解压配方（压缩材料 → 9 个下级产物）。
	 *
	 * @param recipeOutput 配方输出
	 * @param category     配方分类
	 * @param result       产物
	 * @param requires     所需材料
	 * @param recipeGroup  配方分组
	 */
	private void unpackedRecipes(RecipeOutput recipeOutput, RecipeCategory category, ItemLike result, ItemLike requires, String recipeGroup) {
		ResourceLocation location = getLocation(getItemName(requires) + "_unpacked");
		ShapelessBuilder builder = ShapelessBuilder.shaped(location, category, result, 9);
		builder.requires(requires).basicUnlockedBy().group(recipeGroup).save(recipeOutput);
	}

	/**
	 * 为材料列表逐级生成压缩/解压配方。
	 *
	 * @param output   配方输出
	 * @param material 材料列表（由低到高）
	 * @param <I>      材料类型
	 */
	protected <I extends ItemLike> void unpackedPackedRecipes(RecipeOutput output, List<I> material) {
		RecipeCategory category = RecipeCategory.BUILDING_BLOCKS;
		int packedIndex = 0;

		for (int lastIndex = material.size() - 1; packedIndex < lastIndex; packedIndex++) {
			I packed = material.get(packedIndex);
			I unpacked = material.get(packedIndex + 1);
			unpackedPackedRecipes(output, category, unpacked, null, category, packed, null);
		}
	}

	/**
	 * 生成压缩配方（9 个下级材料 → 压缩产物）。
	 *
	 * @param recipeOutput 配方输出
	 * @param category     配方分类
	 * @param result       产物
	 * @param requires     所需材料
	 * @param recipeGroup  配方分组
	 */
	protected void packedRecipes(RecipeOutput recipeOutput, RecipeCategory category, ItemLike result, ItemLike requires, String recipeGroup) {
		ResourceLocation location = getLocation(getItemName(requires) + "_packed");
		ShapedBuilder builder = ShapedBuilder.shaped(location, category, result);
		RecipeTool.fullWrapPattern(builder);
		RecipeTool.defineRequires(builder, Map.of('#', RecipeTool.getIngredient(requires)))
			.clearCriteria()
			.basicUnlockedBy()
			.group(recipeGroup)
			.save(recipeOutput);
	}
	//endregion

	//region 工具与盔甲配方
	protected void swordRecipe(RecipeOutput recipeOutput, ItemLike result, ItemLike manager, Ingredient material) {
		RecipeCategory category = RecipeCategory.TOOLS;
		String group = "sword";
		swordRecipe(recipeOutput, result, material, RecipeTool.getIngredient(Items.STICK), "sword");
		if (manager != null) {
			packedRecipes(recipeOutput, category, result, manager, "sword");
		}
	}

	protected void swordRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, Ingredient secondaryRequires, String group) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapedBuilder builder = ShapedBuilder.shaped(location, RecipeCategory.COMBAT, result);
		RecipeTool.swordFramePattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires, 'O', secondaryRequires), group, recipeOutput);
	}

	protected void axeRecipe(RecipeOutput recipeOutput, ItemLike result, ItemLike manager, Ingredient material) {
		RecipeCategory category = RecipeCategory.TOOLS;
		String group = "axe";
		axeRecipe(recipeOutput, result, material, RecipeTool.getIngredient(Items.STICK), "axe");
		if (manager != null) {
			packedRecipes(recipeOutput, category, result, manager, "axe");
		}
	}

	protected void axeRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, Ingredient secondaryRequires, String group) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapedBuilder builder = ShapedBuilder.shaped(location, RecipeCategory.TOOLS, result);
		RecipeTool.axeFramePattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires, 'O', secondaryRequires), group, recipeOutput);
	}

	protected void pickaxeRecipe(RecipeOutput recipeOutput, ItemLike result, ItemLike manager, Ingredient material) {
		RecipeCategory category = RecipeCategory.TOOLS;
		String group = "pickaxe";
		pickaxeRecipe(recipeOutput, result, material, RecipeTool.getIngredient(Items.STICK), "pickaxe");
		if (manager != null) {
			packedRecipes(recipeOutput, category, result, manager, "pickaxe");
		}
	}

	protected void pickaxeRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, Ingredient secondaryRequires, String group) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapedBuilder builder = ShapedBuilder.shaped(location, RecipeCategory.TOOLS, result);
		RecipeTool.pickaxeFramePattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires, 'O', secondaryRequires), group, recipeOutput);
	}

	protected void shovelRecipe(RecipeOutput recipeOutput, ItemLike result, ItemLike manager, Ingredient material) {
		RecipeCategory category = RecipeCategory.TOOLS;
		String group = "shove";
		shovelRecipe(recipeOutput, result, material, RecipeTool.getIngredient(Items.STICK), "shove");
		if (manager != null) {
			packedRecipes(recipeOutput, category, result, manager, "shove");
		}
	}

	protected void shovelRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, Ingredient secondaryRequires, String group) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapedBuilder builder = ShapedBuilder.shaped(location, RecipeCategory.TOOLS, result);
		RecipeTool.shovelFramePattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires, 'O', secondaryRequires), group, recipeOutput);
	}

	protected void hoeRecipe(RecipeOutput recipeOutput, ItemLike result, ItemLike manager, Ingredient material) {
		RecipeCategory category = RecipeCategory.TOOLS;
		String group = "hoe";
		hoeRecipe(recipeOutput, result, material, RecipeTool.getIngredient(Items.STICK), "hoe");
		if (manager != null) {
			packedRecipes(recipeOutput, category, result, manager, "hoe");
		}
	}

	protected void hoeRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, Ingredient secondaryRequires, String group) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapedBuilder builder = ShapedBuilder.shaped(location, RecipeCategory.TOOLS, result);
		RecipeTool.hoeFramePattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires, 'O', secondaryRequires), group, recipeOutput);
	}

	protected void armorRecipe(RecipeOutput output, ItemLike helmet, ItemLike chestplate, ItemLike leggings, ItemLike boots, Ingredient requires) {
		if (helmet != null) {
			helmetRecipe(output, helmet, requires, "helmet");
		}

		if (chestplate != null) {
			chestplateRecipe(output, chestplate, requires, "chestplate");
		}

		if (leggings != null) {
			leggingsRecipe(output, leggings, requires, "leggings");
		}

		if (boots != null) {
			bootsRecipe(output, boots, requires, "boots");
		}
	}

	protected void helmetRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, String group) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapedBuilder builder = ShapedBuilder.shaped(location, RecipeCategory.COMBAT, result);
		RecipeTool.helmetPattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires), group, recipeOutput);
	}

	protected void chestplateRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, String group) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapedBuilder builder = ShapedBuilder.shaped(location, RecipeCategory.COMBAT, result);
		RecipeTool.chestplatePattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires), group, recipeOutput);
	}

	protected void leggingsRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, String group) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapedBuilder builder = ShapedBuilder.shaped(location, RecipeCategory.COMBAT, result);
		RecipeTool.leggingsPattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires), group, recipeOutput);
	}

	protected void bootsRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, String group) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapedBuilder builder = ShapedBuilder.shaped(location, RecipeCategory.COMBAT, result);
		RecipeTool.bootsPattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires), group, recipeOutput);
	}
	//endregion

	//region 命名辅助
	@NotNull
	private ResourceLocation getLocation(String unpackedName) {
		return ResourceLocation.fromNamespaceAndPath(this.modId, unpackedName);
	}

	@NotNull
	public static String getItemName(ItemLike itemLike) {
		return net.minecraft.data.recipes.RecipeProvider.getItemName(itemLike);
	}
	//endregion

	//region 盾牌与框架配方
	protected void shieldRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, Ingredient secondaryRequires, String group) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapedBuilder builder = ShapedBuilder.shaped(location, RecipeCategory.COMBAT, result);
		RecipeTool.shieldPattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires, 'O', secondaryRequires), group, recipeOutput);
	}

	protected void coreFrameRecipe(
		RecipeOutput recipeOutput, RecipeCategory category, ItemLike result, Ingredient requires, Ingredient secondaryRequires, String group
	) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapedBuilder builder = ShapedBuilder.shaped(location, category, result);
		RecipeTool.coreFramePattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires, 'O', secondaryRequires), group, recipeOutput);
	}

	protected void circularFrameRecipe(RecipeOutput recipeOutput, RecipeCategory category, ItemLike result, Ingredient requires, String group) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapedBuilder builder = ShapedBuilder.shaped(location, category, result);
		RecipeTool.circularFramePattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires), group, recipeOutput);
	}
	//endregion

	//region 压缩配方（材料版）
	/**
	 * 生成解压配方（压缩材料 → 9 个下级产物）。
	 *
	 * @param recipeOutput 配方输出
	 * @param category     配方分类
	 * @param result       产物
	 * @param requires     所需材料
	 * @param requiresName 材料名，用于配方命名
	 * @param recipeGroup  配方分组
	 */
	private void unpackedRecipes(
		RecipeOutput recipeOutput, RecipeCategory category, ItemLike result, Ingredient requires, String requiresName, String recipeGroup
	) {
		ResourceLocation location = getLocation(requiresName + "_unpacked");
		ShapelessBuilder builder = ShapelessBuilder.shaped(location, category, result, 9);
		builder.requires(requires).basicUnlockedBy().group(recipeGroup).save(recipeOutput);
	}

	/**
	 * 生成压缩配方（9 个下级材料 → 压缩产物）。
	 *
	 * @param recipeOutput 配方输出
	 * @param category     配方分类
	 * @param result       产物
	 * @param requires     所需材料
	 * @param requiresName 材料名，用于配方命名
	 * @param recipeGroup  配方分组
	 */
	protected void packedRecipes(
		RecipeOutput recipeOutput, RecipeCategory category, ItemLike result, Ingredient requires, String requiresName, String recipeGroup
	) {
		ResourceLocation location = getLocation(requiresName + "_packed");
		ShapedBuilder builder = ShapedBuilder.shaped(location, category, result);
		RecipeTool.fullWrapPattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires), recipeGroup, recipeOutput);
	}

	/**
	 * 生成满格包裹配方（3×3 全为该材料）。
	 *
	 * @param recipeOutput 配方输出
	 * @param category     配方分类
	 * @param result       产物
	 * @param requires     所需材料
	 * @param group        配方分组
	 */
	protected void fullWrapRecipe(RecipeOutput recipeOutput, RecipeCategory category, ItemLike result, Ingredient requires, String group) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapedBuilder builder = ShapedBuilder.shaped(location, category, result);
		RecipeTool.fullWrapPattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires), group, recipeOutput);
	}

	/**
	 * 生成只有单一材料的无序配方。
	 *
	 * @param recipeOutput 配方输出
	 * @param category     配方分类
	 * @param result       产物
	 * @param count        产物数量
	 * @param requires     所需材料
	 * @param group        配方分组
	 */
	protected void singleRecipe(RecipeOutput recipeOutput, RecipeCategory category, ItemLike result, int count, Ingredient requires, String group) {
		ResourceLocation location = getLocation(getItemName(result));
		ShapelessBuilder builder = ShapelessBuilder.shaped(location, category, result, count);
		builder.requires(requires).basicUnlockedBy().group(group).save(recipeOutput);
	}
	//endregion

	//region 建筑方块配方
	/**
	 * 一次性生成整套建筑方块（台阶、楼梯、栅栏、门等）的配方，参数为 {@code null} 的形状跳过。
	 *
	 * @param recipeOutput        配方输出
	 * @param singlePlate         台阶
	 * @param stair               楼梯
	 * @param fence               栅栏
	 * @param fenceDoor           栅栏门
	 * @param trapdoor            活板门
	 * @param door                门
	 * @param pressurePlate       压力板
	 * @param button              按钮
	 * @param requires            主要材料
	 * @param secondaryRequires   次要材料
	 */
	private void buildingBlockRecipe(
		RecipeOutput recipeOutput,
		ItemLike singlePlate,
		ItemLike stair,
		ItemLike fence,
		ItemLike fenceDoor,
		ItemLike trapdoor,
		ItemLike door,
		ItemLike pressurePlate,
		ItemLike button,
		Ingredient requires,
		Ingredient secondaryRequires
	) {
		if (singlePlate != null) {
			stairRecipe(recipeOutput, singlePlate, requires, "single_plate");
		}

		if (stair != null) {
			stairRecipe(recipeOutput, stair, requires, "stair");
		}

		if (fence != null) {
			fenceRecipe(recipeOutput, fence, requires, secondaryRequires, "fence");
		}

		if (fenceDoor != null) {
			fenceDoorRecipe(recipeOutput, fenceDoor, requires, secondaryRequires, "fence_door");
		}

		if (trapdoor != null) {
			trapdoorRecipe(recipeOutput, trapdoor, requires, "trapdoor");
		}

		if (door != null) {
			doorRecipe(recipeOutput, door, requires, "door");
		}

		if (pressurePlate != null) {
			pressurePlateRecipe(recipeOutput, pressurePlate, requires, "pressure_plate");
		}

		if (button != null) {
			singleRecipe(recipeOutput, RecipeCategory.BUILDING_BLOCKS, button, 1, requires, "button");
		}
	}

	protected void stairRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, String group) {
		ShapedBuilder builder = buildingRecipeBuilder(result, 4);
		RecipeTool.stairPattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires), group, recipeOutput);
	}

	protected void fenceRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, Ingredient secondaryRequires, String group) {
		ShapedBuilder builder = buildingRecipeBuilder(result, 3);
		RecipeTool.fencePattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires, 'O', secondaryRequires), group, recipeOutput);
	}

	protected void fenceDoorRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, Ingredient secondaryRequires, String group) {
		ShapedBuilder builder = buildingRecipeBuilder(result);
		RecipeTool.fenceDoorPattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires, 'O', secondaryRequires), group, recipeOutput);
	}

	protected void trapdoorRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, String group) {
		ShapedBuilder builder = buildingRecipeBuilder(result, 2);
		RecipeTool.trapdoorPattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires), group, recipeOutput);
	}

	protected void singlePlateRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, String group) {
		ShapedBuilder builder = buildingRecipeBuilder(result, 6);
		RecipeTool.singlePlatePattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires), group, recipeOutput);
	}

	@NotNull
	public ShapedBuilder buildingRecipeBuilder(ItemLike result, int count) {
		ResourceLocation location = getLocation(getItemName(result));
		return ShapedBuilder.shaped(location, RecipeCategory.BUILDING_BLOCKS, result, count);
	}

	protected void doorRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, String group) {
		ShapedBuilder builder = buildingRecipeBuilder(result, 3);
		RecipeTool.singlePlatePattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires), group, recipeOutput);
	}

	protected void pressurePlateRecipe(RecipeOutput recipeOutput, ItemLike result, Ingredient requires, String group) {
		ShapedBuilder builder = buildingRecipeBuilder(result);
		RecipeTool.singlePlatePattern(builder);
		RecipeTool.requires(builder, Map.of('#', requires), group, recipeOutput);
	}
	//endregion
}
