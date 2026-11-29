package ctn.stoneadventure.init;

import ctn.stoneadventure.common.recipe.StoneCraftingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static ctn.stoneadventure.StoneAdventure.SA_ID;
import static ctn.stoneadventure.StoneAdventure.path;

public class SaRecipeTypes {
	public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, SA_ID);
	public static final DeferredHolder<RecipeType<?>, RecipeType<StoneCraftingRecipe>> STONE_CRAFTING = RECIPE_TYPES.register(
		"stone_crafting", () -> RecipeType.simple(path("stone_crafting"))
	);
}
