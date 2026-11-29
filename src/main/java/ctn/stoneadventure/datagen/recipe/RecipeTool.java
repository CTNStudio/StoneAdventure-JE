package ctn.stoneadventure.datagen.recipe;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.stream.Stream;

/** 有序配方图案与材料的公用工具。 */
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

	/**
	 * 按材料映射定义图案字符并写出配方。
	 *
	 * @param builder      配方构建器
	 * @param requires     图案字符到材料的映射
	 * @param group        配方分组
	 * @param recipeOutput 配方输出
	 */
	public static void requires(ShapedBuilder builder, Map<Character, Ingredient> requires, String group, RecipeOutput recipeOutput) {
		defineRequires(builder, requires).clearCriteria().basicUnlockedBy().group(group).save(recipeOutput);
	}

	/**
	 * 批量定义图案字符对应的材料。
	 *
	 * @param builder  配方构建器
	 * @param requires 图案字符到材料的映射
	 * @return 当前构建器
	 */
	public static ShapedBuilder defineRequires(ShapedBuilder builder, Map<Character, Ingredient> requires) {
		requires.forEach(builder::define);
		return builder;
	}
}
