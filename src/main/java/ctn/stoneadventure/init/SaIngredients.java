package ctn.stoneadventure.init;

import ctn.stoneadventure.datagen.recipe.PotionIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class SaIngredients {
	public static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES = DeferredRegister.create(Keys.INGREDIENT_TYPES, SA_ID);
	public static final DeferredHolder<IngredientType<?>, IngredientType<PotionIngredient>> POTION_INGREDIENT = INGREDIENT_TYPES.register(
		"potion", () -> new IngredientType(PotionIngredient.CODEC, PotionIngredient.STREAM_CODEC)
	);
}
