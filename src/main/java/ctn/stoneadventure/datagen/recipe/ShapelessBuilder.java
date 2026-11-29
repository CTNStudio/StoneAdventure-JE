package ctn.stoneadventure.datagen.recipe;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Ingredient.ItemValue;
import net.minecraft.world.item.crafting.Ingredient.TagValue;
import net.minecraft.world.item.crafting.Ingredient.Value;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/** 无序配方构建器，链式收集材料、解锁条件后写出。 */
public class ShapelessBuilder {
	//region 字段
	protected final List<Ingredient> ingredients = Lists.newArrayList();
	protected final Map<String, Criterion<?>> criteria = Maps.newLinkedHashMap();
	protected final ResourceLocation recipesId;
	protected RecipeCategory category = RecipeCategory.MISC;
	protected ItemStack resultStack;
	@Nullable
	protected String group;
	//endregion

	//region 构造与静态工厂
	public ShapelessBuilder(ResourceLocation recipesId, RecipeCategory category, ItemLike result) {
		this(recipesId, category);
		this.resultStack = new ItemStack(result);
	}

	public ShapelessBuilder(ResourceLocation recipesId, RecipeCategory category) {
		this.recipesId = recipesId;
		this.category = category;
	}

	public ShapelessBuilder(ResourceLocation recipesId, RecipeCategory category, ItemLike result, int count) {
		this(recipesId, category, new ItemStack(result, count));
	}

	public ShapelessBuilder(ResourceLocation recipesId, RecipeCategory category, ItemStack resultStack) {
		this(recipesId, category);
		this.resultStack = resultStack;
	}

	public ShapelessBuilder(ResourceLocation recipesId, ItemLike result) {
		this(recipesId, new ItemStack(result));
	}

	public ShapelessBuilder(ResourceLocation recipesId, ItemStack resultStack) {
		this(recipesId);
		this.resultStack = resultStack;
	}

	public ShapelessBuilder(ResourceLocation recipesId) {
		this.recipesId = recipesId;
	}

	public ShapelessBuilder(ResourceLocation recipesId, ItemLike result, int count) {
		this(recipesId, new ItemStack(result, count));
	}

	public static ShapelessBuilder shaped(ResourceLocation recipesId, RecipeCategory category, ItemLike result) {
		return new ShapelessBuilder(recipesId, category, result);
	}

	public static ShapelessBuilder shaped(ResourceLocation recipesId, RecipeCategory category) {
		return new ShapelessBuilder(recipesId, category);
	}

	public static ShapelessBuilder shaped(ResourceLocation recipesId, RecipeCategory category, ItemLike result, int count) {
		return new ShapelessBuilder(recipesId, category, result, count);
	}

	public static ShapelessBuilder shaped(ResourceLocation recipesId, RecipeCategory category, ItemStack resultStack) {
		return new ShapelessBuilder(recipesId, category, resultStack);
	}

	public static ShapelessBuilder shaped(ResourceLocation recipesId) {
		return new ShapelessBuilder(recipesId);
	}

	public static ShapelessBuilder shaped(ResourceLocation recipesId, ItemLike result) {
		return new ShapelessBuilder(recipesId, result);
	}

	public static ShapelessBuilder shaped(ResourceLocation recipesId, ItemLike result, int count) {
		return new ShapelessBuilder(recipesId, result, count);
	}

	public static ShapelessBuilder shaped(ResourceLocation recipesId, ItemStack resultStack) {
		return new ShapelessBuilder(recipesId, resultStack);
	}
	//endregion

	//region 构建与判据
	/**
	 * 根据产物与当前材料自动生成解锁条件（获得任一材料即解锁）。
	 *
	 * @return 当前构建器
	 */
	public ShapelessBuilder basicUnlockedBy() {
		unlockedBy(this.resultStack.getDescriptionId(), RecipeProvider.has(this.resultStack.getItem()));

		for (Ingredient ingredient : this.ingredients) {
			Value[] ingredientValues = ingredient.getValues();

			for (Value value : ingredientValues) {
				if (value instanceof TagValue tagValue) {
					TagKey<Item> tagKey = tagValue.tag();
					Criterion<TriggerInstance> criterion = RecipeProvider.has(tagKey);
					unlockedBy(tagKey.location().toString(), criterion);
				} else if (value instanceof ItemValue itemValue) {
					ItemStack stack = itemValue.item();
					String itemId = stack.getDescriptionId();
					Item item = stack.getItem();
					Criterion<TriggerInstance> criterion = RecipeProvider.has(item);
					unlockedBy(itemId, criterion);
				}
			}
		}

		return this;
	}

	public ShapelessBuilder unlockedBy(String name, Criterion<?> criterion) {
		this.criteria.put(name, criterion);
		return this;
	}

	/**
	 * 取材料清单里的第一个物品，材料为空时返回 {@code null}。
	 *
	 * @param ingredient 材料
	 * @return 第一个物品
	 */
	private Item getItemFromIngredient(Ingredient ingredient) {
		ItemStack[] stacks = ingredient.getItems();
		return stacks.length > 0 ? stacks[0].getItem() : null;
	}
	//endregion

	//region 链式配置
	public ShapelessBuilder clearCriteria() {
		this.criteria.clear();
		return this;
	}

	public ShapelessBuilder category(RecipeCategory category) {
		this.category = category;
		return this;
	}

	public ShapelessBuilder group(String groupName) {
		this.group = groupName;
		return this;
	}

	public ShapelessBuilder result(ItemLike item) {
		this.resultStack = new ItemStack(item);
		return this;
	}

	public ShapelessBuilder result(ItemLike item, int count) {
		this.resultStack = new ItemStack(item, count);
		return this;
	}

	public ShapelessBuilder result(ItemStack itemStack) {
		this.resultStack = itemStack;
		return this;
	}

	public ShapelessBuilder resultCount(int count) {
		this.resultStack.setCount(count);
		return this;
	}

	public ShapelessBuilder requires(ItemLike item) {
		return requires(Ingredient.of(item));
	}

	public ShapelessBuilder requires(Ingredient ingredient) {
		return requires(ingredient, 1);
	}

	/**
	 * 重复添加同一材料。
	 *
	 * @param ingredient 材料
	 * @param quantity   数量
	 * @return 当前构建器
	 */
	public ShapelessBuilder requires(Ingredient ingredient, int quantity) {
		for (int i = 0; i < quantity; i++) {
			this.ingredients.add(ingredient);
		}

		return this;
	}

	public ShapelessBuilder requires(ItemLike item, int quantity) {
		for (int i = 0; i < quantity; i++) {
			requires(Ingredient.of(item));
		}

		return this;
	}

	public ShapelessBuilder clearIngredients() {
		this.ingredients.clear();
		return this;
	}
	//endregion

	//region 构建输出
	/**
	 * 用已收集的数据构建原版配方并写出。
	 *
	 * @param recipeOutput 配方输出
	 */
	public void save(RecipeOutput recipeOutput) {
		builder().save(recipeOutput, this.recipesId);
	}

	/**
	 * 生成原版无序配方构建器。
	 *
	 * @return 原版配方构建器
	 */
	public ShapelessRecipeBuilder builder() {
		ShapelessRecipeBuilder builder = ShapelessRecipeBuilder.shapeless(this.category, this.resultStack);

		for (Ingredient ingredient : this.ingredients) {
			builder.requires(ingredient);
		}

		this.criteria.forEach(builder::unlockedBy);
		builder.group(this.group);
		return builder;
	}
	//endregion
}
