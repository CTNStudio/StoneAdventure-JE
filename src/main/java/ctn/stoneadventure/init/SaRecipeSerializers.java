package ctn.stoneadventure.init;

import ctn.stoneadventure.common.recipe.StoneCraftingRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class SaRecipeSerializers {
	public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, SA_ID);
	public static final DeferredHolder<RecipeSerializer<?>, StoneCraftingRecipeSerializer> STONE_CRAFTING = RECIPE_SERIALIZERS.register(
		"stone_crafting", () -> StoneCraftingRecipeSerializer.INSTANCE
	);
}
