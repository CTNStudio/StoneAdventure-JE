package ctn.stoneadventure.datagen.recipe;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Ingredient.ItemValue;
import net.minecraft.world.item.crafting.Ingredient.TagValue;
import net.minecraft.world.item.crafting.Ingredient.Value;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

public class ShapedBuilder {
   protected final List<String> rows = Lists.newArrayList();
   protected final Map<Character, Ingredient> key = Maps.newLinkedHashMap();
   protected final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();
   @NotNull
   protected ResourceLocation recipesId;
   protected RecipeCategory category = RecipeCategory.MISC;
   protected ItemStack resultStack;
   @Nullable
   protected String group;
   protected boolean showNotification = true;

   public ShapedBuilder(ResourceLocation recipesId, RecipeCategory category, ItemLike result) {
      this(recipesId, category);
      this.resultStack = new ItemStack(result);
   }

   public ShapedBuilder(ResourceLocation recipesId, RecipeCategory category) {
      this.recipesId = recipesId;
      this.category = category;
   }

   public ShapedBuilder(ResourceLocation recipesId, RecipeCategory category, ItemLike result, int count) {
      this(recipesId, category, new ItemStack(result, count));
   }

   public ShapedBuilder(ResourceLocation recipesId, RecipeCategory category, ItemStack resultStack) {
      this(recipesId, category);
      this.resultStack = resultStack;
   }

   public ShapedBuilder(ResourceLocation recipesId, ItemLike result) {
      this(recipesId, new ItemStack(result));
   }

   public ShapedBuilder(ResourceLocation recipesId, ItemStack resultStack) {
      this(recipesId);
      this.resultStack = resultStack;
   }

   public ShapedBuilder(ResourceLocation recipesId) {
      this.recipesId = recipesId;
   }

   public ShapedBuilder(ResourceLocation recipesId, ItemLike result, int count) {
      this(recipesId, new ItemStack(result, count));
   }

   public static ShapedBuilder shaped(ResourceLocation recipesId, RecipeCategory category) {
      return new ShapedBuilder(recipesId, category);
   }

   public static ShapedBuilder shaped(ResourceLocation recipesId, RecipeCategory category, ItemLike result, int count) {
      return new ShapedBuilder(recipesId, category, result, count);
   }

   public static ShapedBuilder shaped(ResourceLocation recipesId, RecipeCategory category, ItemStack resultStack) {
      return new ShapedBuilder(recipesId, category, resultStack);
   }

   public static ShapedBuilder shaped(ResourceLocation recipesId) {
      return new ShapedBuilder(recipesId);
   }

   public static ShapedBuilder shaped(ResourceLocation recipesId, ItemLike result) {
      return new ShapedBuilder(recipesId, result);
   }

   public static ShapedBuilder shaped(ResourceLocation recipesId, ItemLike result, int count) {
      return new ShapedBuilder(recipesId, result, count);
   }

   public static ShapedBuilder shaped(ResourceLocation recipesId, ItemStack resultStack) {
      return new ShapedBuilder(recipesId, resultStack);
   }

   public static void basicBuilder(RecipeOutput output, ItemLike result, RecipeCategory category, Function<ShapedBuilder, ShapedBuilder> additional) {
      basicBuilder(output, result, category, null, additional);
   }

   public static void basicBuilder(
      RecipeOutput output, ItemLike result, RecipeCategory category, String group, Function<ShapedBuilder, ShapedBuilder> additional
   ) {
      ShapedBuilder builder = shaped(getLocation(RecipeProvider.getItemName(result)), category, result);
      additional.apply(builder).basicUnlockedBy().group(group).save(output);
   }

   public static ShapedBuilder shaped(ResourceLocation recipesId, RecipeCategory category, ItemLike result) {
      return new ShapedBuilder(recipesId, category, result);
   }

   private static ResourceLocation getLocation(String name) {
      return ResourceLocation.fromNamespaceAndPath("stoneadventure", name);
   }

   public void save(RecipeOutput recipeOutput) {
      this.builder().save(recipeOutput, this.recipesId);
   }

   public ShapedBuilder group(String groupName) {
      this.group = groupName;
      return this;
   }

   public ShapedBuilder basicUnlockedBy() {
      this.unlockedBy(this.resultStack.getDescriptionId(), RecipeProvider.has(this.resultStack.getItem()));

      for (Entry<Character, Ingredient> entry : this.key.entrySet()) {
         Ingredient ingredient = entry.getValue();
         Value[] ingredientTag = ingredient.getValues();

         for (Value value : ingredientTag) {
            if (value instanceof TagValue tagValue) {
               TagKey<Item> stackName = tagValue.tag();
               Criterion<TriggerInstance> has = RecipeProvider.has(stackName);
               this.unlockedBy(stackName.location().toString(), has);
            } else if (value instanceof ItemValue itemValue) {
               ItemStack stack = itemValue.item();
               String stackName = stack.getDescriptionId();
               Item item = stack.getItem();
               Criterion<TriggerInstance> has = RecipeProvider.has(item);
               this.unlockedBy(stackName, has);
            }
         }
      }

      return this;
   }

   public ShapedRecipeBuilder builder() {
      ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(this.category, this.resultStack);

      for (String row : this.rows) {
         builder.pattern(row);
      }

      this.key.forEach(builder::define);
      this.criteria.forEach(builder::unlockedBy);
      builder.showNotification(this.showNotification);
      builder.group(this.group);
      return builder;
   }

   public ShapedBuilder unlockedBy(String name, Criterion<?> criterion) {
      this.criteria.put(name, criterion);
      return this;
   }

   public ShapedBuilder clearCriteria() {
      this.criteria.clear();
      return this;
   }

   public ShapedBuilder closeShowNotification() {
      this.showNotification = false;
      return this;
   }

   public ShapedBuilder category(RecipeCategory category) {
      this.category = category;
      return this;
   }

   public ShapedBuilder result(ItemLike item) {
      this.resultStack = new ItemStack(item);
      return this;
   }

   public ShapedBuilder result(ItemLike item, int count) {
      this.resultStack = new ItemStack(item, count);
      return this;
   }

   public ShapedBuilder result(ItemStack itemStack) {
      this.resultStack = itemStack;
      return this;
   }

   public ShapedBuilder resultCount(int count) {
      this.resultStack.setCount(count);
      return this;
   }

   public ShapedBuilder define(Character symbol, TagKey<Item> tag) {
      return this.define(symbol, RecipeTool.getIngredient(tag));
   }

   public ShapedBuilder define(Character symbol, Ingredient ingredient) {
      if (this.key.containsKey(symbol)) {
         throw new IllegalArgumentException("Symbol '" + symbol + "' is already defined!");
      } else if (symbol == ' ') {
         throw new IllegalArgumentException("Symbol ' ' (whitespace) is reserved and cannot be defined");
      } else {
         this.key.put(symbol, ingredient);
         return this;
      }
   }

   public ShapedBuilder define(Character symbol, ItemLike item) {
      return this.define(symbol, RecipeTool.getIngredient(item));
   }

   public ShapedBuilder clearDefine() {
      this.key.clear();
      return this;
   }

   public ShapedBuilder pattern(String pattern) {
      if (!this.rows.isEmpty() && pattern.length() != this.rows.getFirst().length()) {
         throw new IllegalArgumentException("Pattern must be the same width on every line!");
      } else {
         this.rows.add(pattern);
         return this;
      }
   }

   public ShapedBuilder removePattern(int index) {
      if (index >= 0 && index < this.rows.size()) {
         this.rows.remove(index);
         return this;
      } else {
         throw new IllegalArgumentException("Pattern index out of bounds!");
      }
   }

   public ShapedBuilder clearPattern() {
      this.rows.clear();
      return this;
   }

   @NotNull
   public ResourceLocation getRecipesId() {
      return this.recipesId;
   }

   public ShapedBuilder setRecipesId(@NotNull ResourceLocation recipesId) {
      this.recipesId = recipesId;
      return this;
   }
}
