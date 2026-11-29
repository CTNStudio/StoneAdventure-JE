package ctn.stoneadventure.datagen.recipe;

import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

public class RecipeTool {
   public static ShapedBuilder swordFramePattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("#").pattern("#").pattern("O");
   }

   public static ShapedBuilder axeFramePattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("##").pattern("#O").pattern(" O");
   }

   public static ShapedBuilder pickaxeFramePattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("###").pattern(" O ").pattern(" O ");
   }

   public static ShapedBuilder shovelFramePattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("#").pattern("O").pattern("O");
   }

   public static ShapedBuilder hoeFramePattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("##").pattern(" O").pattern(" O");
   }

   public static ShapedBuilder helmetPattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("###").pattern("# #");
   }

   public static ShapedBuilder chestplatePattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("# #").pattern("###").pattern("###");
   }

   public static ShapedBuilder leggingsPattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("###").pattern("# #").pattern("# #");
   }

   public static ShapedBuilder bootsPattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("# #").pattern("# #");
   }

   public static ShapedBuilder shieldPattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("#O#").pattern("###").pattern(" # ");
   }

   public static ShapedBuilder coreFramePattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("###").pattern("#O#").pattern("###");
   }

   public static ShapedBuilder circularFramePattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("###").pattern("# #").pattern("###");
   }

   public static ShapedBuilder singlePlatePattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("###");
   }

   public static ShapedBuilder rodPattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("#").pattern("#").pattern("#");
   }

   public static ShapedBuilder stairPattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("#  ").pattern("## ").pattern("###");
   }

   public static ShapedBuilder fencePattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("#O#").pattern("#O#");
   }

   public static ShapedBuilder fenceDoorPattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("O#O").pattern("O#O");
   }

   public static ShapedBuilder trapdoorPattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("###").pattern("###");
   }

   public static ShapedBuilder doorPattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("##").pattern("##").pattern("##");
   }

   public static ShapedBuilder pressurePlatePattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("##");
   }

   public static ShapedBuilder stickPattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("#").pattern("#");
   }

   public static ShapedBuilder torchPattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("#").pattern("O");
   }

   public static ShapedBuilder fullWrapPattern(ShapedBuilder builder) {
      return builder.clearPattern().pattern("###").pattern("###").pattern("###");
   }

   @NotNull
   public static Ingredient getIngredient(ItemLike... item) {
      return Ingredient.of(item);
   }

   @NotNull
   public static Ingredient getIngredient(ItemStack... stacks) {
      return Ingredient.of(stacks);
   }

   @NotNull
   public static Ingredient getIngredient(Stream<ItemStack> stacks) {
      return Ingredient.of(stacks);
   }

   @NotNull
   public static Ingredient getIngredient(TagKey<Item> tag) {
      return Ingredient.of(tag);
   }

   public static void requires(ShapedBuilder builder, Map<Character, Ingredient> requires, String group, RecipeOutput recipeOutput) {
      defineRequires(builder, requires).clearCriteria().basicUnlockedBy().group(group).save(recipeOutput);
   }

   public static ShapedBuilder defineRequires(ShapedBuilder builder, Map<Character, Ingredient> requires) {
      requires.forEach(builder::define);
      return builder;
   }
}
