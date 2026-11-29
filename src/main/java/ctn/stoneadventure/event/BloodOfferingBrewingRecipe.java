package ctn.stoneadventure.event;

import ctn.stoneadventure.init.SaItems;
import ctn.stonecraft.init.ScItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.brewing.IBrewingRecipe;

public class BloodOfferingBrewingRecipe implements IBrewingRecipe {
   public boolean isInput(ItemStack input) {
      return input.is((Item)SaItems.ERSATZ_BLOOD_VIAL.get());
   }

   public boolean isIngredient(ItemStack ingredient) {
      return ingredient.is((Item)ScItems.STONE_STAR.get());
   }

   public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
      return this.isInput(input) && this.isIngredient(ingredient) ? new ItemStack((ItemLike)SaItems.BLOOD_OFFERING_VIAL.get()) : ItemStack.EMPTY;
   }
}
