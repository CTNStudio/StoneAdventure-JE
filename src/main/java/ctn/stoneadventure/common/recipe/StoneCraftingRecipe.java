package ctn.stoneadventure.common.recipe;

import ctn.stoneadventure.init.SaRecipeSerializers;
import ctn.stoneadventure.init.SaRecipeTypes;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

public class StoneCraftingRecipe implements CraftingRecipe {
   private final String group;
   private final CraftingBookCategory category;
   private final ShapedRecipePattern pattern;
   private final ItemStack result;

   public StoneCraftingRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result) {
      this.group = group;
      this.category = category;
      this.pattern = pattern;
      this.result = result;
   }

   public boolean matches(CraftingInput input, Level level) {
      return this.pattern.matches(input);
   }

   public ItemStack assemble(CraftingInput input, Provider registries) {
      return this.result.copy();
   }

   public boolean canCraftInDimensions(int width, int height) {
      return width >= this.pattern.width() && height >= this.pattern.height();
   }

   public ItemStack getResultItem(Provider registries) {
      return this.result;
   }

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)SaRecipeSerializers.STONE_CRAFTING.get();
   }

   public RecipeType<?> getType() {
      return (RecipeType<?>)SaRecipeTypes.STONE_CRAFTING.get();
   }

   public String getGroup() {
      return this.group;
   }

   public CraftingBookCategory category() {
      return this.category;
   }

   public ShapedRecipePattern getPattern() {
      return this.pattern;
   }
}
