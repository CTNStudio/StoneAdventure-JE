package ctn.stoneadventure.event;

import ctn.stoneadventure.init.SaItems;
import ctn.stonecraft.init.ScItems;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.brewing.IBrewingRecipe;

/** 酿造台配方：代用血瓶 + 石之星 = 祭血瓶。 */
public class BloodOfferingBrewingRecipe implements IBrewingRecipe {
	@Override
	public boolean isInput(ItemStack input) {
		return input.is(SaItems.ERSATZ_BLOOD_VIAL.get());
	}

	@Override
	public boolean isIngredient(ItemStack ingredient) {
		return ingredient.is(ScItems.STONE_STAR.get());
	}

	@Override
	public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
		return isInput(input) && isIngredient(ingredient) ? new ItemStack(SaItems.BLOOD_OFFERING_VIAL.get()) : ItemStack.EMPTY;
	}
}
