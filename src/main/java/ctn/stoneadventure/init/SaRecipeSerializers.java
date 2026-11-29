package ctn.stoneadventure.init;

import ctn.stoneadventure.common.recipe.StoneCraftingRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SaRecipeSerializers {
   public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "stoneadventure");
   public static final DeferredHolder<RecipeSerializer<?>, StoneCraftingRecipeSerializer> STONE_CRAFTING = RECIPE_SERIALIZERS.register(
      "stone_crafting", () -> StoneCraftingRecipeSerializer.INSTANCE
   );
}
